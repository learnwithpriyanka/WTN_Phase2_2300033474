package io.evently.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

// Runs the real Spring Cloud Gateway and Spring Security filters over HTTP.
// Downstream stubs deliberately isolate gateway behavior; no database/Kafka claims are made here.
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GatewayHttpTest {
    private static final String SECRET="evently-gateway-http-test-secret-at-least-32-bytes";
    private static final HttpServer DOWNSTREAM=downstream();
    @Autowired WebTestClient web;

    private static HttpServer downstream() {
        try {
            var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            server.createContext("/",exchange->{
                var result=new LinkedHashMap<String,Object>();
                result.put("path",exchange.getRequestURI().getPath());
                result.put("authorization",Objects.toString(exchange.getRequestHeaders().getFirst("Authorization"),""));
                result.put("serviceKey",Objects.toString(exchange.getRequestHeaders().getFirst("X-Service-Key"),""));
                result.put("userId",Objects.toString(exchange.getRequestHeaders().getFirst("X-User-Id"),""));
                byte[] body=new ObjectMapper().writeValueAsBytes(result);
                exchange.getResponseHeaders().set("Content-Type","application/json");
                exchange.sendResponseHeaders(200,body.length);
                try(var output=exchange.getResponseBody()) { output.write(body); }
            });
            server.start();return server;
        } catch(IOException error) { throw new ExceptionInInitializerError(error); }
    }
    @DynamicPropertySource static void properties(DynamicPropertyRegistry properties) {
        properties.add("app.jwt-secret",()->SECRET);
        for(String name:List.of("auth","event","organizer","ticket","payment","checkin","notification")) properties.add("app.services."+name,()->"http://127.0.0.1:"+DOWNSTREAM.getAddress().getPort());
    }
    @AfterAll static void stop() { DOWNSTREAM.stop(0); }
    private String token(boolean expired) {
        var encoder=new NimbusJwtEncoder(new ImmutableSecret<>(SECRET.getBytes(StandardCharsets.UTF_8)));
        var claims=JwtClaimsSet.builder().issuer("evently").subject("test-student").claim("role","attendee")
                .issuedAt(Instant.now().minusSeconds(expired?7200:30)).expiresAt(Instant.now().plusSeconds(expired?-3600:600)).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
    }
    @Test void protectsBookingsButRoutesPublicDiscovery() {
        web.get().uri("/api/bookings").exchange().expectStatus().isUnauthorized().expectBody().jsonPath("$.error").isEqualTo("Please sign in to continue.");
        web.get().uri("/api/events?q=conference").exchange().expectStatus().isOk().expectBody().jsonPath("$.path").isEqualTo("/api/events");
        web.get().uri("/api/events/managed").exchange().expectStatus().isUnauthorized();
    }
    @Test void validatesCookieJwtRelaysBearerAndRemovesUntrustedInternalHeaders() {
        String jwt=token(false);
        web.get().uri("/api/bookings").cookie("evently_session",jwt).header("X-Service-Key","client-supplied").header("X-User-Id","another-user")
                .exchange().expectStatus().isOk().expectBody().jsonPath("$.authorization").isEqualTo("Bearer "+jwt).jsonPath("$.serviceKey").isEqualTo("").jsonPath("$.userId").isEqualTo("");
    }
    @Test void acceptsStandardBearerClients() {
        String jwt=token(false);
        web.get().uri("/api/bookings").headers(headers->headers.setBearerAuth(jwt)).exchange().expectStatus().isOk().expectBody().jsonPath("$.authorization").isEqualTo("Bearer "+jwt);
    }
    @Test void clearedSessionCookiesAreUnauthenticatedInsteadOfServerErrors() {
        web.get().uri("/api/auth/me").cookie("evently_session","").exchange().expectStatus().isUnauthorized().expectBody().jsonPath("$.error").isEqualTo("Please sign in to continue.");
        web.get().uri("/api/events").cookie("evently_session","").exchange().expectStatus().isOk().expectBody().jsonPath("$.authorization").isEqualTo("");
    }
    @Test void expiredSessionsCannotAccessProtectedApisButCanSignInAgain() {
        String jwt=token(true);
        web.get().uri("/api/bookings").cookie("evently_session",jwt).exchange().expectStatus().isUnauthorized();
        web.post().uri("/api/auth/login").cookie("evently_session",jwt).contentType(MediaType.APPLICATION_JSON).bodyValue("{}").exchange().expectStatus().isOk().expectBody().jsonPath("$.authorization").isEqualTo("");
    }
    @Test void internalEndpointsCannotBeRouted() {
        web.get().uri("/internal/bookings/secret").headers(headers->headers.setBearerAuth(token(false))).exchange().expectStatus().isForbidden();
    }
    @Test void rejectsCrossOriginMutationsAndOversizeBodies() {
        web.post().uri("/api/auth/logout").header(HttpHeaders.ORIGIN,"https://untrusted.example").exchange().expectStatus().isForbidden();
        web.post().uri("/api/auth/login").contentType(MediaType.APPLICATION_JSON).bodyValue("x".repeat(100001)).exchange().expectStatus().isEqualTo(413);
    }
    @Test void allowsConfiguredFrontendOrigin() {
        web.post().uri("/api/auth/login").header(HttpHeaders.ORIGIN,"http://localhost:5173").contentType(MediaType.APPLICATION_JSON).bodyValue("{}").exchange().expectStatus().isOk();
    }
    @Test void healthAggregatesAllSevenServices() {
        web.get().uri("/api/health").exchange().expectStatus().isOk().expectBody().jsonPath("$.status").isEqualTo("ok").jsonPath("$.services.length()").isEqualTo(7);
    }
}

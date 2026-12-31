package io.evently.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Configuration
@EnableWebFluxSecurity
public class GatewaySecurity {
    static boolean publicAuth(String path) { return Set.of("/api/auth/login","/api/auth/register","/api/auth/logout","/api/auth/session","/api/auth/config").contains(path); }
    @Bean ReactiveJwtDecoder jwtDecoder(@Value("${app.jwt-secret}") String secret) {
        if(secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalStateException("JWT_SECRET needs at least 32 bytes.");
        var decoder=NimbusReactiveJwtDecoder.withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256")).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("evently"));return decoder;
    }
    @Bean SecurityWebFilterChain security(ServerHttpSecurity http) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable).httpBasic(ServerHttpSecurity.HttpBasicSpec::disable).formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(a->a.pathMatchers("/internal/**").denyAll()
                    .pathMatchers("/api/auth/login","/api/auth/register","/api/auth/logout","/api/auth/session","/api/auth/config","/api/health","/actuator/health").permitAll()
                    .pathMatchers(HttpMethod.GET,"/api/events/managed").authenticated()
                    .pathMatchers(HttpMethod.GET,"/api/events","/api/events/**","/api/categories").permitAll()
                    .pathMatchers("/api/**").authenticated().anyExchange().permitAll())
                .oauth2ResourceServer(o->o.bearerTokenConverter(exchange->{
                    if(publicAuth(exchange.getRequest().getPath().value())) return Mono.empty();
                    String token=bearer(exchange);return token==null?Mono.empty():Mono.just(new BearerTokenAuthenticationToken(token));
                }).jwt(Customizer.withDefaults()).authenticationEntryPoint((exchange,error)->json(exchange,401,"Please sign in to continue.")))
                .exceptionHandling(e->e.authenticationEntryPoint((exchange,error)->json(exchange,401,"Please sign in to continue.")).accessDeniedHandler((exchange,error)->json(exchange,403,"This action is not allowed.")))
                .build();
    }
    static String bearer(ServerWebExchange exchange) {
        String header=exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        var cookie=exchange.getRequest().getCookies().getFirst("evently_session");
        String token=header!=null && header.startsWith("Bearer ")?header.substring(7):cookie==null?null:cookie.getValue();
        return token==null || token.isBlank()?null:token;
    }
    static Mono<Void> json(ServerWebExchange exchange,int status,String message) {
        exchange.getResponse().setStatusCode(HttpStatusCode.valueOf(status));exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(("{\"error\":\""+message+"\"}").getBytes(StandardCharsets.UTF_8))));
    }
}

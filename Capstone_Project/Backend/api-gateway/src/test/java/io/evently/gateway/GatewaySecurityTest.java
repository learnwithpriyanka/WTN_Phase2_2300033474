package io.evently.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpCookie;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import static org.junit.jupiter.api.Assertions.*;

class GatewaySecurityTest {
    @Test void acceptsJwtFromHttpOnlyCookie() { var exchange=MockServerWebExchange.from(MockServerHttpRequest.get("/api/bookings").cookie(new HttpCookie("evently_session","jwt-cookie-token")));assertEquals("jwt-cookie-token",GatewaySecurity.bearer(exchange)); }
    @Test void explicitBearerHeaderTakesPrecedence() { var exchange=MockServerWebExchange.from(MockServerHttpRequest.get("/api/bookings").header("Authorization","Bearer api-token").cookie(new HttpCookie("evently_session","cookie-token")));assertEquals("api-token",GatewaySecurity.bearer(exchange)); }
    @Test void publicLoginDoesNotRequireAnUnexpiredSession() { assertTrue(GatewaySecurity.publicAuth("/api/auth/login"));assertTrue(GatewaySecurity.publicAuth("/api/auth/session"));assertFalse(GatewaySecurity.publicAuth("/api/auth/me")); }
    @Test void rejectsShortJwtSigningSecret() { assertThrows(IllegalStateException.class,()->new GatewaySecurity().jwtDecoder("short")); }
}

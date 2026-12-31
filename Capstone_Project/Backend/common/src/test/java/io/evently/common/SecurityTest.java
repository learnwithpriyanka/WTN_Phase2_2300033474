package io.evently.common;

import org.junit.jupiter.api.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class SecurityTest {
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }
    private void user(String role) {
        var jwt=Jwt.withTokenValue("unit-test-token").header("alg","HS256").subject("user-1").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(600)).claim("name","Test User").claim("email","test@example.com").claim("role",role).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
    @Test void rejectsMissingAuthentication() { var error=assertThrows(ApiException.class,CurrentUser::require);assertEquals(401,error.status()); }
    @Test void attendeesCannotAccessOrganizerFunctions() { user("attendee");assertEquals(403,assertThrows(ApiException.class,CurrentUser::organizer).status()); }
    @Test void organizersCanOnlyManageTheirOwnEvents() { user("organizer");assertDoesNotThrow(()->CurrentUser.organizer().owns("user-1"));assertEquals(403,assertThrows(ApiException.class,()->CurrentUser.organizer().owns("other-user")).status()); }
    @Test void administratorsCanManageEvents() { user("admin");assertDoesNotThrow(()->CurrentUser.organizer().owns("other-user")); }
    @Test void signingSecretRequiresAtLeast32Bytes() { assertThrows(IllegalStateException.class,()->new SecurityConfig().jwtDecoder("short")); }
}

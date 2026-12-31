package com.wtn.capstone.student.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
@Component
public class JwtUtil {
    private final SecretKey key; private final long expiryMs;
    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiry-ms:86400000}") long expiryMs) {
        this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiryMs=expiryMs;
    }
    public String generateToken(String username,String role) {
        Date now=new Date();
        return Jwts.builder().subject(username).claim("role",role)
            .issuedAt(now).expiration(new Date(now.getTime()+expiryMs))
            .signWith(key).compact();
    }
    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload().getSubject();
    }
    public String extractRole(String token) {
        return Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload().get("role",String.class);
    }
    public boolean isValid(String token) {
        try { extractUsername(token); return true; } catch (Exception ex) { return false; }
    }
}

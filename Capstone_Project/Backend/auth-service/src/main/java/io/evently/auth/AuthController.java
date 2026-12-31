package io.evently.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import io.evently.common.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class AuthController implements ApplicationRunner {
    private final Db db; private final Outbox outbox; private final JwtEncoder encoder; private final JwtDecoder decoder;
    private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder(12);
    private final boolean demo,secure;
    private final String dummyHash=passwords.encode("an-unknown-account-timing-placeholder");
    public AuthController(Db db,Outbox outbox,JwtDecoder decoder,@Value("${app.jwt-secret}") String secret,@Value("${app.seed-demo}") boolean demo,@Value("${app.cookie-secure}") boolean secure) {
        this.db=db; this.outbox=outbox; this.decoder=decoder; this.demo=demo; this.secure=secure;
        encoder=new NimbusJwtEncoder(new ImmutableSecret<>(secret.getBytes(StandardCharsets.UTF_8)));
    }
    public record Register(@NotBlank @Size(min=2,max=100) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password,@NotBlank @Pattern(regexp="attendee|organizer") String role) {}
    public record Login(@NotBlank @Email String email,@NotBlank @Size(max=72) String password) {}
    public record Profile(@NotBlank @Size(min=2,max=100) String name) {}
    @PostMapping("/api/auth/register") @Transactional
    public ResponseEntity<?> register(@Valid @RequestBody Register input) {
        checkPasswordLength(input.password()); String email=input.email().trim().toLowerCase(Locale.ROOT);
        if(db.count("SELECT COUNT(*) FROM app_users WHERE email=?",email)>0) throw new ApiException(409,"An account with this email already exists.");
        String id=id(); String created=now();
        db.jdbc.update("INSERT INTO app_users (id,name,email,passwordHash,role,createdAt) VALUES (?,?,?,?,?,?)",id,input.name().trim(),email,passwords.encode(input.password()),input.role(),created);
        var user=publicUser(id); outbox.add(Infrastructure.REGISTERED,id,id,map("name",input.name())); return signedIn(user,201);
    }
    @PostMapping("/api/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody Login input) {
        checkPasswordLength(input.password());
        var stored=db.optional("SELECT * FROM app_users WHERE email=?",input.email().trim().toLowerCase(Locale.ROOT));
        boolean valid=passwords.matches(input.password(),stored==null ? dummyHash : text(stored,"passwordHash"));
        if(stored==null || !valid) throw new ApiException(401,"Email or password is incorrect.");
        return signedIn(publicUser(text(stored,"id")),200);
    }
    @GetMapping("/api/auth/me") public Map<String,Object> me() { return map("user",publicUser(CurrentUser.require().id())); }
    @PatchMapping("/api/auth/me") public ResponseEntity<?> update(@Valid @RequestBody Profile input) {
        var user=CurrentUser.require(); db.jdbc.update("UPDATE app_users SET name=? WHERE id=?",input.name().trim(),user.id()); return signedIn(publicUser(user.id()),200);
    }
    @GetMapping("/api/auth/session") public ResponseEntity<?> session(HttpServletRequest request) {
        String token=null;
        if(request.getCookies()!=null) for(var cookie:request.getCookies()) if(cookie.getName().equals("evently_session")) token=cookie.getValue();
        if(token==null) return ResponseEntity.ok(map("user",null));
        try { var jwt=decoder.decode(token); return ResponseEntity.ok(map("user",publicUser(jwt.getSubject()))); }
        catch(Exception error) { return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie("",0)).body(map("user",null)); }
    }
    @PostMapping("/api/auth/logout") public ResponseEntity<?> logout() { return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie("",0)).body(map("ok",true)); }
    @GetMapping("/api/auth/config") public Map<String,Object> config() { return map("demoEnabled",demo,"paymentMode","sandbox"); }
    private ResponseEntity<?> signedIn(Map<String,Object> user,int status) {
        Instant now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("evently").subject(text(user,"id")).issuedAt(now).expiresAt(now.plus(Duration.ofHours(2))).id(id())
                .claim("name",user.get("name")).claim("email",user.get("email")).claim("role",user.get("role")).build();
        String token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return ResponseEntity.status(status).header(HttpHeaders.SET_COOKIE,cookie(token,7200)).body(map("user",user));
    }
    private String cookie(String value,int seconds) { return ResponseCookie.from("evently_session",value).httpOnly(true).secure(secure).sameSite("Lax").path("/").maxAge(seconds).build().toString(); }
    private Map<String,Object> publicUser(String id) { return db.one("SELECT id,name,email,role,createdAt FROM app_users WHERE id=?",id); }
    private void checkPasswordLength(String password) { if(password.getBytes(StandardCharsets.UTF_8).length>72) throw new ApiException(400,"Password must fit within 72 UTF-8 bytes."); }
    @Override public void run(ApplicationArguments args) {
        if(!demo) return;
        String hash=passwords.encode("Demo123!");
        for(var row:List.of(List.of("user_student","Alex Morgan","alex@evently.local","attendee"),List.of("user_organizer","Maya Sharma","maya@evently.local","organizer"),List.of("user_admin","Evently Admin","admin@evently.local","admin"))) {
            db.jdbc.update("INSERT IGNORE INTO app_users (id,name,email,passwordHash,role,createdAt) VALUES (?,?,?,?,?,?)",row.get(0),row.get(1),row.get(2),hash,row.get(3),now());
        }
    }
}

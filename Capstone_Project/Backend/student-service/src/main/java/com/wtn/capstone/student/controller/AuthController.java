package com.wtn.capstone.student.controller;
import com.wtn.capstone.student.dto.AuthDtos.*;
import com.wtn.capstone.student.model.AppUser; import com.wtn.capstone.student.repository.AppUserRepository;
import com.wtn.capstone.student.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") @Tag(name="Authentication")
public class AuthController {
    private final AppUserRepository users; private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    public AuthController(AppUserRepository users,PasswordEncoder encoder,JwtUtil jwtUtil){
        this.users=users;this.encoder=encoder;this.jwtUtil=jwtUtil;}
    @Operation(summary="Register a user (role: ADMIN, FACULTY or STUDENT)")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req){
        if (users.existsByUsername(req.username()))
            throw new IllegalArgumentException("Username already taken: "+req.username());
        AppUser.Role role=req.role()==null?AppUser.Role.STUDENT:req.role();
        AppUser saved=users.save(new AppUser(req.username(),encoder.encode(req.password()),role));
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(
            jwtUtil.generateToken(saved.getUsername(),saved.getRole().name()),
            saved.getUsername(),saved.getRole().name()));
    }
    @Operation(summary="Login and get a JWT token")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req){
        AppUser user=users.findByUsername(req.username())
            .filter(u->encoder.matches(req.password(),u.getPassword()))
            .orElseThrow(()->new IllegalArgumentException("Invalid username or password"));
        return new AuthResponse(jwtUtil.generateToken(user.getUsername(),user.getRole().name()),
            user.getUsername(),user.getRole().name());
    }
}

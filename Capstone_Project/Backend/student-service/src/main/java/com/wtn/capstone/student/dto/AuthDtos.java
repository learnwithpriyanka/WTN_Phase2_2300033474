package com.wtn.capstone.student.dto;
import com.wtn.capstone.student.model.AppUser;
import jakarta.validation.constraints.NotBlank;
public class AuthDtos {
    public record RegisterRequest(@NotBlank String username,@NotBlank String password,AppUser.Role role) {}
    public record LoginRequest(@NotBlank String username,@NotBlank String password) {}
    public record AuthResponse(String token,String username,String role) {}
}

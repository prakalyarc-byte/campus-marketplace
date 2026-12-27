package com.campusmarketplace.controller;

import com.campusmarketplace.dto.request.AuthLoginRequest;
import com.campusmarketplace.dto.request.AuthRegisterRequest;
import com.campusmarketplace.dto.response.AuthResponse;
import com.campusmarketplace.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;
  private final com.campusmarketplace.service.EmailVerificationService verification;

  public record VerifyRequest(
      @jakarta.validation.constraints.NotBlank
          @jakarta.validation.constraints.Pattern(regexp = "[a-f0-9]{64}")
          String token) {}

  public record ResendRequest(
      @jakarta.validation.constraints.NotBlank
          @jakarta.validation.constraints.Email
          @jakarta.validation.constraints.Size(max = 180)
          String email) {}

  @PostMapping("/verify-email")
  public java.util.Map<String, String> verify(@Valid @RequestBody VerifyRequest request) {
    verification.verify(request.token());
    return java.util.Map.of("message", "Email verified. You can now sign in.");
  }

  @PostMapping("/resend-verification")
  public java.util.Map<String, String> resend(@Valid @RequestBody ResendRequest request) {
    verification.resend(request.email());
    return java.util.Map.of(
        "message",
        "If this account needs verification, an email will be sent. Please wait a minute before requesting another.");
  }

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRegisterRequest request) {
    return ResponseEntity.ok(authService.register(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthLoginRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }
}

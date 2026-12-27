package com.campusmarketplace.service;

import com.campusmarketplace.dto.request.AuthLoginRequest;
import com.campusmarketplace.dto.request.AuthRegisterRequest;
import com.campusmarketplace.dto.response.AuthResponse;
import com.campusmarketplace.dto.response.UserResponse;
import com.campusmarketplace.entity.User;
import com.campusmarketplace.exception.BadRequestException;
import com.campusmarketplace.repository.UserRepository;
import com.campusmarketplace.security.JwtService;
import com.campusmarketplace.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  @org.springframework.beans.factory.annotation.Value("${app.campus.domain:}")
  private String campusDomain;

  @org.springframework.beans.factory.annotation.Value("${app.admin.email:}")
  private String adminEmail;

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final EmailVerificationService verification;

  @Transactional
  public AuthResponse register(AuthRegisterRequest request) {
    if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new BadRequestException("Password exceeds 72 UTF-8 bytes");
    String email = request.email().strip().toLowerCase(java.util.Locale.ROOT);
    if (!adminEmail.isBlank() && email.equalsIgnoreCase(adminEmail))
      throw new BadRequestException("This address is reserved");
    if (!campusDomain.isBlank()
        && !email.endsWith("@" + campusDomain.toLowerCase(java.util.Locale.ROOT)))
      throw new BadRequestException("Use your campus email address");
    if (userRepository.existsByEmail(email)) {
      throw new BadRequestException("Email is already registered");
    }

    User user =
        User.builder()
            .name(request.name())
            .email(email)
            .password(passwordEncoder.encode(request.password()))
            .phone(request.phone())
            .college(request.college())
            .build();

    User savedUser = userRepository.save(user);
    if (verification.isRequired()) {
      verification.issue(savedUser);
      return new AuthResponse(null, null, true);
    }
    String token = jwtService.generateToken(UserPrincipal.from(savedUser));
    return new AuthResponse(token, UserResponse.from(savedUser));
  }

  public AuthResponse login(AuthLoginRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.email().strip().toLowerCase(java.util.Locale.ROOT), request.password()));

    User user =
        userRepository
            .findByEmail(request.email().strip().toLowerCase(java.util.Locale.ROOT))
            .orElseThrow(() -> new BadRequestException("Invalid credentials"));

    String token = jwtService.generateToken(UserPrincipal.from(user));
    return new AuthResponse(token, UserResponse.from(user));
  }
}

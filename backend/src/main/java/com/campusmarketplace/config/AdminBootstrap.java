package com.campusmarketplace.config;

import com.campusmarketplace.entity.User;
import com.campusmarketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {
  @Bean
  CommandLineRunner administrator(
      UserRepository users,
      PasswordEncoder encoder,
      @Value("${app.admin.email:}") String email,
      @Value("${app.admin.password:}") String password) {
    return args -> {
      if (email.isBlank()) return;
      String address = email.strip().toLowerCase(java.util.Locale.ROOT);
      var existing = users.findByEmail(address);
      if (existing.isPresent()) {
        if (!existing.get().isAdmin())
          throw new IllegalStateException(
              "Admin email already belongs to a regular account; provision a separate administrator address");
        return;
      }
      if (password.length() < 12
          || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
        throw new IllegalStateException(
            "ADMIN_PASSWORD must be between 12 and 72 bytes for initial provisioning");
      users.save(
          User.builder()
              .name("Marketplace Administrator")
              .email(address)
              .password(encoder.encode(password))
              .phone("")
              .college("Campus Administration")
              .admin(true)
              .build());
    };
  }
}

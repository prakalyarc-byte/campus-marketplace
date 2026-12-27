package com.campusmarketplace.service;

import com.campusmarketplace.entity.*;
import com.campusmarketplace.exception.BadRequestException;
import com.campusmarketplace.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {
  private final EmailVerificationRepository tokens;
  private final UserRepository users;
  private final JavaMailSender mail;
  private final SecureRandom random = new SecureRandom();

  @Value("${app.verification.required:true}")
  private boolean required;

  @Value("${app.public-url}")
  private String publicUrl;

  @Value("${app.mail.from}")
  private String from;

  public boolean isRequired() {
    return required;
  }

  public static String digest(String token) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException(ex);
    }
  }

  public void issue(User user) {
    var entry = tokens.findByUserId(user.getId()).orElseGet(EmailVerification::new);
    Instant now = Instant.now();
    if (entry.getIssuedAt() != null && entry.getIssuedAt().plusSeconds(60).isAfter(now)) return;
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String token = HexFormat.of().formatHex(bytes);
    entry.setUser(user);
    entry.setTokenHash(digest(token));
    entry.setIssuedAt(now);
    entry.setExpiresAt(now.plusSeconds(1800));
    tokens.save(entry);
    var message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(user.getEmail());
    message.setSubject("Verify your Campus Marketplace email");
    message.setText(
        "Confirm your email address to use Campus Marketplace. This link expires in 30 minutes and can be used once.\n\n"
            + publicUrl.replaceAll("/+$", "")
            + "/verify-email#token="
            + token
            + "\n\nIf you did not request this, ignore this message.");
    mail.send(message);
  }

  @Transactional
  public void resend(String email) {
    if (!required) return;
    users
        .findLockedByEmail(email.strip().toLowerCase(java.util.Locale.ROOT))
        .filter(user -> !user.isEmailVerified() && !user.isAdmin())
        .ifPresent(this::issue);
  }

  @Transactional
  public void verify(String token) {
    var entry =
        tokens
            .findByTokenHash(digest(token))
            .orElseThrow(
                () -> new BadRequestException("This verification link is invalid or already used"));
    if (!entry.getExpiresAt().isAfter(Instant.now()))
      throw new BadRequestException("This verification link has expired. Request another email.");
    entry.getUser().setEmailVerified(true);
    users.save(entry.getUser());
    tokens.delete(entry);
  }
}

package com.campusmarketplace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.campusmarketplace.entity.*;
import com.campusmarketplace.repository.*;
import com.campusmarketplace.security.*;
import com.fasterxml.jackson.databind.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.*;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:verification;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.flyway.enabled=false",
      "app.jwt.secret=dGVzdC1vbmx5LXNpZ25pbmcta2V5LTEyMzQ1Njc4OTAxMjM0NTY3ODkw",
      "app.verification.required=true",
    "management.health.mail.enabled=false",
      "app.admin.email=",
      "app.public-url=https://market.example.test",
      "app.mail.from=market@example.test"
    })
@AutoConfigureMockMvc
class EmailVerificationIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired UserRepository users;
  @Autowired EmailVerificationRepository tokens;
  @Autowired JwtService jwt;
  @MockBean JavaMailSender mail;

  @BeforeEach
  void resetMail() {
    reset(mail);
  }

  String email() {
    return "student-" + UUID.randomUUID() + "@example.test";
  }

  String body(Object value) throws Exception {
    return json.writeValueAsString(value);
  }

  void register(String email) throws Exception {
    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(
                    body(
                        Map.of(
                            "email",
                            email,
                            "name",
                            "Student",
                            "phone",
                            "0000000000",
                            "college",
                            "Test Campus",
                            "password",
                            "StudentPass123!"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.verificationRequired").value(true))
        .andExpect(jsonPath("$.token").isEmpty())
        .andExpect(jsonPath("$.user").isEmpty());
  }

  String mailedToken() {
    var capture = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mail, atLeastOnce()).send(capture.capture());
    String text = capture.getAllValues().getLast().getText();
    assertTrue(text.contains("https://market.example.test/verify-email#token="));
    return text.split("#token=")[1].split("\\s")[0];
  }

  ResultActions confirm(String token) throws Exception {
    return mvc.perform(
        post("/api/auth/verify-email")
            .contentType("application/json")
            .content(body(Map.of("token", token))));
  }

  ResultActions login(String email) throws Exception {
    return mvc.perform(
        post("/api/auth/login")
            .contentType("application/json")
            .content(body(Map.of("email", email, "password", "StudentPass123!"))));
  }

  void resend(String email) throws Exception {
    mvc.perform(
            post("/api/auth/resend-verification")
                .contentType("application/json")
                .content(body(Map.of("email", email))))
        .andExpect(status().isOk());
  }

  @Test
  void verifyBeforeLoginAndRejectReplay() throws Exception {
    String email = email();
    register(email);
    login(email).andExpect(status().isForbidden());
    String token = mailedToken();
    assertEquals(64, token.length());
    var saved = tokens.findByUserId(users.findByEmail(email).orElseThrow().getId()).orElseThrow();
    assertNotEquals(token, saved.getTokenHash());
    confirm(token).andExpect(status().isOk());
    confirm(token).andExpect(status().isBadRequest());
    login(email).andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
    assertTrue(users.findByEmail(email).orElseThrow().isEmailVerified());
  }

  @Test
  void expirationRotationCooldownAndGenericResend() throws Exception {
    String email = email();
    register(email);
    String first = mailedToken();
    resend(email);
    verify(mail, times(1)).send(any(SimpleMailMessage.class));
    var entry = tokens.findByUserId(users.findByEmail(email).orElseThrow().getId()).orElseThrow();
    entry.setExpiresAt(Instant.now().minusSeconds(1));
    entry.setIssuedAt(Instant.now().minusSeconds(61));
    tokens.save(entry);
    confirm(first).andExpect(status().isBadRequest());
    resend(email);
    String second = mailedToken();
    assertNotEquals(first, second);
    confirm(first).andExpect(status().isBadRequest());
    confirm(second).andExpect(status().isOk());
    resend(email);
    resend("unknown@example.test");
    verify(mail, times(2)).send(any(SimpleMailMessage.class));
  }

  @Test
  void smtpFailureRollsBackRegistration() throws Exception {
    String email = email();
    doThrow(new MailSendException("SMTP unavailable"))
        .when(mail)
        .send(any(SimpleMailMessage.class));
    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(
                    body(
                        Map.of(
                            "email",
                            email,
                            "name",
                            "Student",
                            "phone",
                            "0000000000",
                            "college",
                            "Test Campus",
                            "password",
                            "StudentPass123!"))))
        .andExpect(status().isServiceUnavailable());
    assertFalse(users.existsByEmail(email));
  }

  @Test
  void unverifiedLegacyTokenCannotAccessAccount() throws Exception {
    String email = email();
    register(email);
    String token = jwt.generateToken(UserPrincipal.from(users.findByEmail(email).orElseThrow()));
    mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void invalidTokensAndUnknownAccounts() throws Exception {
    confirm("invalid").andExpect(status().isBadRequest());
    confirm("f".repeat(64)).andExpect(status().isBadRequest());
    resend("unknown@example.test");
    verifyNoInteractions(mail);
  }
}

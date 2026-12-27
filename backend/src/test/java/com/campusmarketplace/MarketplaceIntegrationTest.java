package com.campusmarketplace;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.*;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:market;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.flyway.enabled=false",
      "app.jwt.secret=dGVzdC1vbmx5LXNpZ25pbmcta2V5LTEyMzQ1Njc4OTAxMjM0NTY3ODkw",
      "app.verification.required=false",
      "app.admin.email=",
      "app.campus.domain=campus.edu",
      "app.upload-dir=target/test-uploads"
    })
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MarketplaceIntegrationTest {
  @Autowired com.campusmarketplace.repository.UserRepository users;
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  static String seller, buyer, admin;
  static long item, category;

  String body(Object o) throws Exception {
    return json.writeValueAsString(o);
  }

  JsonNode data(MvcResult r) throws Exception {
    return json.readTree(r.getResponse().getContentAsString());
  }

  String register(String email) throws Exception {
    return data(mvc.perform(
                post("/api/auth/register")
                    .contentType("application/json")
                    .content(
                        body(
                            Map.of(
                                "name",
                                "Test Student",
                                "email",
                                email,
                                "password",
                                "StrongPass123!",
                                "phone",
                                "0000000000",
                                "college",
                                "Test Campus"))))
            .andExpect(status().isOk())
            .andReturn())
        .get("token")
        .asText();
  }

  Map<String, Object> listing() {
    return Map.of(
        "title",
        "Algorithms textbook",
        "description",
        "Clean textbook for the next semester",
        "price",
        399,
        "condition",
        "GOOD",
        "categoryId",
        category,
        "imageUrls",
        List.of());
  }

  @Test
  @Order(1)
  void registrationAndLogin() throws Exception {
    seller = register("seller@campus.edu");
    buyer = register("buyer@campus.edu");
    admin = register("admin@campus.edu");
    var administrator = users.findByEmail("admin@campus.edu").orElseThrow();
    administrator.setAdmin(true);
    users.save(administrator);
    mvc.perform(
            post("/api/auth/login")
                .contentType("application/json")
                .content(
                    body(Map.of("email", " SELLER@CAMPUS.EDU ", "password", "StrongPass123!"))))
        .andExpect(status().isBadRequest());
    mvc.perform(
            post("/api/auth/login")
                .contentType("application/json")
                .content(body(Map.of("email", "SELLER@CAMPUS.EDU", "password", "StrongPass123!"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isString());
    mvc.perform(
            post("/api/auth/login")
                .contentType("application/json")
                .content(body(Map.of("email", "seller@campus.edu", "password", "wrong"))))
        .andExpect(status().isUnauthorized());
    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(
                    body(
                        Map.of(
                            "name",
                            "Student",
                            "email",
                            "SELLER@campus.edu",
                            "password",
                            "StrongPass123!",
                            "phone",
                            "0000000000",
                            "college",
                            "Test Campus"))))
        .andExpect(status().isBadRequest());
    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(
                    body(
                        Map.of(
                            "name",
                            "Student",
                            "email",
                            "student@outside.edu",
                            "password",
                            "StrongPass123!",
                            "phone",
                            "0000000000",
                            "college",
                            "Test Campus"))))
        .andExpect(status().isBadRequest());
  }

  @Test
  @Order(2)
  void authenticationBoundaries() throws Exception {
    mvc.perform(get("/api/items/me")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/users/me").header("Authorization", "Bearer malformed"))
        .andExpect(status().isUnauthorized());
    mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + seller))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.password").doesNotExist());
    mvc.perform(get("/api/items").param("size", "100000")).andExpect(status().isBadRequest());
    mvc.perform(get("/api/items").param("minPrice", "100").param("maxPrice", "10"))
        .andExpect(status().isBadRequest());
    mvc.perform(
            options("/api/items")
                .header("Origin", "https://evil.example")
                .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isForbidden());
  }

  @Test
  @Order(3)
  void sellerCreatesAndBuyerBrowses() throws Exception {
    category =
        data(mvc.perform(get("/api/categories")).andExpect(status().isOk()).andReturn())
            .get(0)
            .get("id")
            .asLong();
    item =
        data(mvc.perform(
                    post("/api/items")
                        .header("Authorization", "Bearer " + seller)
                        .contentType("application/json")
                        .content(body(listing())))
                .andExpect(status().isCreated())
                .andReturn())
            .get("id")
            .asLong();
    mvc.perform(get("/api/items").param("keyword", "textbook").param("sort", "price_asc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(1));
    mvc.perform(get("/api/items/" + item))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Algorithms textbook"));
    mvc.perform(get("/api/items/me").header("Authorization", "Bearer " + seller))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(1));
    mvc.perform(
            put("/api/items/" + item)
                .header("Authorization", "Bearer " + seller)
                .contentType("application/json")
                .content(body(listing())))
        .andExpect(status().isOk());
  }

  @Test
  @Order(4)
  void ownershipValidationAndContact() throws Exception {
    mvc.perform(delete("/api/items/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isForbidden());
    mvc.perform(
            put("/api/items/" + item)
                .header("Authorization", "Bearer " + buyer)
                .contentType("application/json")
                .content(body(listing())))
        .andExpect(status().isForbidden());
    var invalid = new HashMap<>(listing());
    invalid.put("condition", "BROKEN");
    mvc.perform(
            post("/api/items")
                .header("Authorization", "Bearer " + seller)
                .contentType("application/json")
                .content(body(invalid)))
        .andExpect(status().isBadRequest());
    invalid.put("condition", "GOOD");
    invalid.put("imageUrls", List.of("javascript:alert(1)"));
    mvc.perform(
            post("/api/items")
                .header("Authorization", "Bearer " + seller)
                .contentType("application/json")
                .content(body(invalid)))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/contact/" + item)).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/contact/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("seller@campus.edu"));
  }

  @Test
  @Order(5)
  void wishlistAndProfile() throws Exception {
    for (int i = 0; i < 2; i++)
      mvc.perform(post("/api/wishlist/" + item).header("Authorization", "Bearer " + buyer))
          .andExpect(status().isCreated());
    mvc.perform(get("/api/wishlist").header("Authorization", "Bearer " + buyer))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
    mvc.perform(delete("/api/wishlist/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isNoContent());
    mvc.perform(
            put("/api/users/me")
                .header("Authorization", "Bearer " + buyer)
                .contentType("application/json")
                .content(
                    body(
                        Map.of(
                            "name",
                            "Updated Student",
                            "phone",
                            "0000000000",
                            "college",
                            "Test Campus"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Student"));
  }

  @Test
  @Order(6)
  void images() throws Exception {
    var image = new java.awt.image.BufferedImage(4, 4, java.awt.image.BufferedImage.TYPE_INT_RGB);
    var bytes = new java.io.ByteArrayOutputStream();
    javax.imageio.ImageIO.write(image, "png", bytes);
    var file = new MockMultipartFile("file", "../../image.png", "image/png", bytes.toByteArray());
    mvc.perform(multipart("/api/images").file(file)).andExpect(status().isUnauthorized());
    String url =
        data(mvc.perform(
                    multipart("/api/images").file(file).header("Authorization", "Bearer " + seller))
                .andExpect(status().isOk())
                .andReturn())
            .get("url")
            .asText();
    mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"));
    mvc.perform(
            multipart("/api/images")
                .file(
                    new MockMultipartFile(
                        "file", "bad.png", "image/png", "not an image".getBytes()))
                .header("Authorization", "Bearer " + seller))
        .andExpect(status().isBadRequest());
  }

  @Test
  @Order(7)
  void soldAndModeration() throws Exception {
    mvc.perform(patch("/api/items/" + item + "/sold").header("Authorization", "Bearer " + buyer))
        .andExpect(status().isForbidden());
    mvc.perform(patch("/api/items/" + item + "/sold").header("Authorization", "Bearer " + seller))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SOLD"));
    mvc.perform(get("/api/contact/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/admin/items").header("Authorization", "Bearer " + buyer))
        .andExpect(status().isForbidden());
    mvc.perform(get("/api/admin/items").header("Authorization", "Bearer " + admin))
        .andExpect(status().isOk());
    mvc.perform(delete("/api/admin/items/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isForbidden());
    mvc.perform(post("/api/wishlist/" + item).header("Authorization", "Bearer " + buyer))
        .andExpect(status().isCreated());
    mvc.perform(delete("/api/admin/items/" + item).header("Authorization", "Bearer " + admin))
        .andExpect(status().isNoContent());
    mvc.perform(get("/api/items/" + item)).andExpect(status().isNotFound());
    mvc.perform(get("/api/wishlist").header("Authorization", "Bearer " + buyer))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }
}

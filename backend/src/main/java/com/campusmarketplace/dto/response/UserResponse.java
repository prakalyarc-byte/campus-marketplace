package com.campusmarketplace.dto.response;

import com.campusmarketplace.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String name,
    String email,
    String phone,
    String college,
    LocalDateTime createdAt,
    boolean admin) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getName(),
        user.getEmail(),
        user.getPhone(),
        user.getCollege(),
        user.getCreatedAt(),
        user.isAdmin());
  }
}

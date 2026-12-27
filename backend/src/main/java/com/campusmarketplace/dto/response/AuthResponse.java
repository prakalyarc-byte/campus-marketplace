package com.campusmarketplace.dto.response;

public record AuthResponse(String token, UserResponse user, boolean verificationRequired) {
  public AuthResponse(String token, UserResponse user) {
    this(token, user, false);
  }
}

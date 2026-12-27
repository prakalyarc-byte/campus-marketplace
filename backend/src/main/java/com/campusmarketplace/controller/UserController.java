package com.campusmarketplace.controller;

import com.campusmarketplace.dto.request.UpdateProfileRequest;
import com.campusmarketplace.dto.response.UserResponse;
import com.campusmarketplace.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  @GetMapping("/me")
  public ResponseEntity<UserResponse> getProfile() {
    return ResponseEntity.ok(userService.getProfile());
  }

  @PutMapping("/me")
  public ResponseEntity<UserResponse> updateProfile(
      @Valid @RequestBody UpdateProfileRequest request) {
    return ResponseEntity.ok(userService.updateProfile(request));
  }
}

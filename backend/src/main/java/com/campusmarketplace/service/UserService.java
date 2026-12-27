package com.campusmarketplace.service;

import com.campusmarketplace.dto.request.UpdateProfileRequest;
import com.campusmarketplace.dto.response.UserResponse;
import com.campusmarketplace.entity.User;
import com.campusmarketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.repository.UserRepository;
import com.campusmarketplace.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public UserResponse getProfile() {
    return UserResponse.from(currentUser());
  }

  @Transactional
  public UserResponse updateProfile(UpdateProfileRequest request) {
    User user = currentUser();
    user.setName(request.name());
    user.setPhone(request.phone());
    user.setCollege(request.college());
    return UserResponse.from(userRepository.save(user));
  }

  public User currentUser() {
    Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (!(principal instanceof UserPrincipal userPrincipal)) {
      throw new ResourceNotFoundException("Authenticated user not found");
    }

    return userRepository
        .findById(userPrincipal.getId())
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
  }
}

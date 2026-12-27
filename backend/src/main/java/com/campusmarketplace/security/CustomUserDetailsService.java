package com.campusmarketplace.security;

import com.campusmarketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @org.springframework.beans.factory.annotation.Value("${app.verification.required:true}")
  private boolean verificationRequired;

  @Override
  public UserDetails loadUserByUsername(String username) {
    return userRepository
        .findByEmail(username)
        .map(
            user ->
                new UserPrincipal(
                    user.getId(),
                    user.getEmail(),
                    user.getPassword(),
                    !verificationRequired || user.isEmailVerified() || user.isAdmin()))
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}

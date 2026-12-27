package com.campusmarketplace.repository;

import com.campusmarketplace.entity.EmailVerification;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<EmailVerification> findByTokenHash(String hash);

  Optional<EmailVerification> findByUserId(Long id);
}

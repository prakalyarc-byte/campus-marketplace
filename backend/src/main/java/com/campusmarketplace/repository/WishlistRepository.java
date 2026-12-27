package com.campusmarketplace.repository;

import com.campusmarketplace.entity.Wishlist;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
  List<Wishlist> findByUserId(Long userId);

  Optional<Wishlist> findByUserIdAndItemId(Long userId, Long itemId);

  boolean existsByUserIdAndItemId(Long userId, Long itemId);

  void deleteByUserIdAndItemId(Long userId, Long itemId);
}

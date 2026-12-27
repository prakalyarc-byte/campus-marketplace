package com.campusmarketplace.controller;

import com.campusmarketplace.dto.response.WishlistResponse;
import com.campusmarketplace.service.WishlistService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wishlist")
public class WishlistController {

  private final WishlistService wishlistService;

  @PostMapping("/{itemId}")
  public ResponseEntity<WishlistResponse> add(@PathVariable Long itemId) {
    return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.add(itemId));
  }

  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> remove(@PathVariable Long itemId) {
    wishlistService.remove(itemId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<List<WishlistResponse>> getMyWishlist() {
    return ResponseEntity.ok(wishlistService.myWishlist());
  }
}

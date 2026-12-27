package com.campusmarketplace.dto.response;

import com.campusmarketplace.entity.Wishlist;
import java.time.LocalDateTime;

public record WishlistResponse(Long id, LocalDateTime createdAt, ItemResponse item) {

  public static WishlistResponse from(Wishlist wishlist) {
    return new WishlistResponse(
        wishlist.getId(), wishlist.getCreatedAt(), ItemResponse.from(wishlist.getItem()));
  }
}

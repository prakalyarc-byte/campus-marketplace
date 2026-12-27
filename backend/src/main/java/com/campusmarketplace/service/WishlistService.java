package com.campusmarketplace.service;

import com.campusmarketplace.dto.response.WishlistResponse;
import com.campusmarketplace.entity.Item;
import com.campusmarketplace.entity.User;
import com.campusmarketplace.entity.Wishlist;
import com.campusmarketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.repository.ItemRepository;
import com.campusmarketplace.repository.WishlistRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistService {

  private final WishlistRepository wishlistRepository;
  private final ItemRepository itemRepository;
  private final UserService userService;

  @Transactional
  public WishlistResponse add(Long itemId) {
    User user = userService.currentUser();
    Item item =
        itemRepository
            .findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

    if (wishlistRepository.existsByUserIdAndItemId(user.getId(), itemId)) {
      return WishlistResponse.from(
          wishlistRepository.findByUserIdAndItemId(user.getId(), itemId).orElseThrow());
    }

    Wishlist wishlist = Wishlist.builder().user(user).item(item).build();
    return WishlistResponse.from(wishlistRepository.save(wishlist));
  }

  @Transactional
  public void remove(Long itemId) {
    User user = userService.currentUser();
    if (!wishlistRepository.existsByUserIdAndItemId(user.getId(), itemId)) {
      throw new ResourceNotFoundException("Wishlist entry not found");
    }
    wishlistRepository.deleteByUserIdAndItemId(user.getId(), itemId);
  }

  @Transactional(readOnly = true)
  public List<WishlistResponse> myWishlist() {
    User user = userService.currentUser();
    return wishlistRepository.findByUserId(user.getId()).stream()
        .map(WishlistResponse::from)
        .toList();
  }
}

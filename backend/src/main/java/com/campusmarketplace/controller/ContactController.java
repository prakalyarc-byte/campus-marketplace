package com.campusmarketplace.controller;

import com.campusmarketplace.exception.*;
import com.campusmarketplace.repository.ItemRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
  private final ItemRepository items;

  public ContactController(ItemRepository items) {
    this.items = items;
  }

  @GetMapping("/{id}")
  @org.springframework.transaction.annotation.Transactional(readOnly = true)
  public java.util.Map<String, String> contact(@PathVariable Long id) {
    var item =
        items.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item not found"));
    if (item.getStatus() != com.campusmarketplace.entity.enums.ItemStatus.AVAILABLE)
      throw new BadRequestException("This item has been sold");
    return java.util.Map.of(
        "email", item.getSeller().getEmail(), "phone", item.getSeller().getPhone());
  }
}

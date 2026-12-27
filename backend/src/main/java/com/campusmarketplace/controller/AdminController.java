package com.campusmarketplace.controller;

import com.campusmarketplace.dto.response.*;
import com.campusmarketplace.repository.ItemRepository;
import com.campusmarketplace.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final UserService users;
  private final ItemRepository items;
  private final String email;

  public AdminController(
      UserService users, ItemRepository items, @Value("${app.admin.email:}") String email) {
    this.users = users;
    this.items = items;
    this.email = email;
  }

  private void authorize() {
    if (!users.currentUser().isAdmin())
      throw new org.springframework.security.access.AccessDeniedException("Admin required");
  }

  @GetMapping("/items")
  @Transactional(readOnly = true)
  public PageResponse<ItemResponse> list(@RequestParam(defaultValue = "0") int page) {
    authorize();
    if (page < 0) throw new com.campusmarketplace.exception.BadRequestException("Invalid page");
    var result =
        items.findAll(
            org.springframework.data.domain.PageRequest.of(
                page, 20, org.springframework.data.domain.Sort.by("createdAt").descending()));
    return new PageResponse<>(
        result.map(ItemResponse::from).getContent(),
        page,
        20,
        result.getTotalElements(),
        result.getTotalPages(),
        result.isLast());
  }

  @DeleteMapping("/items/{id}")
  @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  @Transactional
  public void remove(@PathVariable Long id) {
    authorize();
    var item =
        items
            .findById(id)
            .orElseThrow(
                () ->
                    new com.campusmarketplace.exception.ResourceNotFoundException(
                        "Item not found"));
    items.delete(item);
  }
}

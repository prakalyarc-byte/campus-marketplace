package com.campusmarketplace.controller;

import com.campusmarketplace.dto.request.ItemCreateRequest;
import com.campusmarketplace.dto.request.ItemUpdateRequest;
import com.campusmarketplace.dto.response.ItemResponse;
import com.campusmarketplace.dto.response.PageResponse;
import com.campusmarketplace.service.ItemService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/items")
public class ItemController {

  private final ItemService itemService;

  @PostMapping
  public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ItemResponse> update(
      @PathVariable Long id, @Valid @RequestBody ItemUpdateRequest request) {
    return ResponseEntity.ok(itemService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    itemService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{id}/sold")
  public ResponseEntity<ItemResponse> markSold(@PathVariable Long id) {
    return ResponseEntity.ok(itemService.markSold(id));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ItemResponse> getById(@PathVariable Long id) {
    return ResponseEntity.ok(itemService.getById(id));
  }

  @GetMapping
  public ResponseEntity<PageResponse<ItemResponse>> search(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice,
      @RequestParam(defaultValue = "newest") String sort,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "12") int size) {
    return ResponseEntity.ok(
        itemService.search(title, keyword, categoryId, minPrice, maxPrice, sort, page, size));
  }

  @GetMapping("/me")
  public ResponseEntity<PageResponse<ItemResponse>> myListings(
      @RequestParam(defaultValue = "newest") String sort,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "12") int size) {
    return ResponseEntity.ok(itemService.myListings(sort, page, size));
  }
}

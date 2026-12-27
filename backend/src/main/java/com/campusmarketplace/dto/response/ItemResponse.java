package com.campusmarketplace.dto.response;

import com.campusmarketplace.entity.Item;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ItemResponse(
    Long id,
    String title,
    String description,
    BigDecimal price,
    String condition,
    String status,
    LocalDateTime createdAt,
    Long sellerId,
    String sellerName,
    String sellerCollege,
    Long categoryId,
    String categoryName,
    List<String> imageUrls) {

  public static ItemResponse from(Item item) {
    return new ItemResponse(
        item.getId(),
        item.getTitle(),
        item.getDescription(),
        item.getPrice(),
        item.getCondition().name(),
        item.getStatus().name(),
        item.getCreatedAt(),
        item.getSeller().getId(),
        item.getSeller().getName(),
        item.getSeller().getCollege(),
        item.getCategory().getId(),
        item.getCategory().getName(),
        item.getImages().stream().map(image -> image.getImageUrl()).toList());
  }
}

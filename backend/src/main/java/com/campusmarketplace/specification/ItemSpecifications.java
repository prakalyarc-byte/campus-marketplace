package com.campusmarketplace.specification;

import com.campusmarketplace.entity.Item;
import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;

public final class ItemSpecifications {

  private ItemSpecifications() {}

  public static Specification<Item> titleContains(String title) {
    return (root, query, cb) ->
        title == null || title.isBlank()
            ? null
            : cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
  }

  public static Specification<Item> keywordContains(String keyword) {
    return (root, query, cb) ->
        keyword == null || keyword.isBlank()
            ? null
            : cb.or(
                cb.like(cb.lower(root.get("title")), "%" + keyword.toLowerCase() + "%"),
                cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%"));
  }

  public static Specification<Item> categoryEquals(Long categoryId) {
    return (root, query, cb) ->
        categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
  }

  public static Specification<Item> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
    return (root, query, cb) -> {
      if (minPrice != null && maxPrice != null) {
        return cb.between(root.get("price"), minPrice, maxPrice);
      }
      if (minPrice != null) {
        return cb.greaterThanOrEqualTo(root.get("price"), minPrice);
      }
      if (maxPrice != null) {
        return cb.lessThanOrEqualTo(root.get("price"), maxPrice);
      }
      return null;
    };
  }
}

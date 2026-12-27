package com.campusmarketplace.service;

import com.campusmarketplace.dto.request.ItemCreateRequest;
import com.campusmarketplace.dto.request.ItemUpdateRequest;
import com.campusmarketplace.dto.response.ItemResponse;
import com.campusmarketplace.dto.response.PageResponse;
import com.campusmarketplace.entity.Category;
import com.campusmarketplace.entity.Item;
import com.campusmarketplace.entity.ItemImage;
import com.campusmarketplace.entity.User;
import com.campusmarketplace.entity.enums.ItemCondition;
import com.campusmarketplace.entity.enums.ItemStatus;
import com.campusmarketplace.exception.BadRequestException;
import com.campusmarketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.repository.CategoryRepository;
import com.campusmarketplace.repository.ItemRepository;
import com.campusmarketplace.specification.ItemSpecifications;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

  private final ItemRepository itemRepository;
  private final CategoryRepository categoryRepository;
  private final UserService userService;

  @Transactional
  public ItemResponse create(ItemCreateRequest request) {
    User seller = userService.currentUser();
    Category category = getCategory(request.categoryId());

    Item item =
        Item.builder()
            .title(request.title())
            .description(request.description())
            .price(request.price())
            .condition(ItemCondition.valueOf(request.condition().toUpperCase()))
            .status(ItemStatus.AVAILABLE)
            .seller(seller)
            .category(category)
            .build();
    attachImages(item, request.imageUrls());
    return ItemResponse.from(itemRepository.save(item));
  }

  @Transactional
  public ItemResponse update(Long id, ItemUpdateRequest request) {
    Item item = getOwnedItem(id);
    Category category = getCategory(request.categoryId());

    item.setTitle(request.title());
    item.setDescription(request.description());
    item.setPrice(request.price());
    item.setCondition(ItemCondition.valueOf(request.condition().toUpperCase()));
    item.setCategory(category);
    item.getImages().clear();
    attachImages(item, request.imageUrls());
    return ItemResponse.from(itemRepository.save(item));
  }

  @Transactional
  public void delete(Long id) {
    itemRepository.delete(getOwnedItem(id));
  }

  @Transactional(readOnly = true)
  public ItemResponse getById(Long id) {
    return ItemResponse.from(getItem(id));
  }

  @Transactional(readOnly = true)
  public PageResponse<ItemResponse> search(
      String title,
      String keyword,
      Long categoryId,
      BigDecimal minPrice,
      BigDecimal maxPrice,
      String sort,
      int page,
      int size) {
    validatePage(page, size);
    Sort sortOrder =
        switch (sort == null ? "newest" : sort.toLowerCase()) {
          case "price_asc" -> Sort.by("price").ascending();
          case "price_desc" -> Sort.by("price").descending();
          default -> Sort.by("createdAt").descending();
        };
    if ((minPrice != null && minPrice.signum() < 0)
        || (maxPrice != null && maxPrice.signum() < 0)
        || (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0))
      throw new BadRequestException("Invalid price range");
    Pageable pageable = PageRequest.of(page, size, sortOrder);
    Specification<Item> specification =
        Specification.where(ItemSpecifications.titleContains(title))
            .and(ItemSpecifications.keywordContains(keyword))
            .and(ItemSpecifications.categoryEquals(categoryId))
            .and(ItemSpecifications.priceBetween(minPrice, maxPrice));
    Page<Item> result = itemRepository.findAll(specification, pageable);
    return new PageResponse<>(
        result.map(ItemResponse::from).getContent(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.isLast());
  }

  @Transactional(readOnly = true)
  public PageResponse<ItemResponse> myListings(String sort, int page, int size) {
    User currentUser = userService.currentUser();
    validatePage(page, size);
    Sort sortOrder =
        switch (sort == null ? "newest" : sort.toLowerCase()) {
          case "price_asc" -> Sort.by("price").ascending();
          case "price_desc" -> Sort.by("price").descending();
          default -> Sort.by("createdAt").descending();
        };
    Pageable pageable = PageRequest.of(page, size, sortOrder);
    Page<Item> result = itemRepository.findBySellerId(currentUser.getId(), pageable);
    return new PageResponse<>(
        result.map(ItemResponse::from).getContent(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.isLast());
  }

  @Transactional
  public ItemResponse markSold(Long id) {
    Item item = getOwnedItem(id);
    item.setStatus(ItemStatus.SOLD);
    return ItemResponse.from(itemRepository.save(item));
  }

  private void validatePage(int page, int size) {
    if (page < 0 || size < 1 || size > 100)
      throw new BadRequestException("Page must be nonnegative and size between 1 and 100");
  }

  private Item getOwnedItem(Long id) {
    Item item = getItem(id);
    Long currentUserId = userService.currentUser().getId();
    if (!item.getSeller().getId().equals(currentUserId)) {
      throw new org.springframework.security.access.AccessDeniedException(
          "You can only modify your own listings");
    }
    return item;
  }

  private Item getItem(Long id) {
    return itemRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
  }

  private Category getCategory(Long id) {
    return categoryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
  }

  private void attachImages(Item item, List<String> imageUrls) {
    if (imageUrls == null || imageUrls.isEmpty()) {
      return;
    }
    if (item.getImages() == null) {
      item.setImages(new ArrayList<>());
    }
    for (String imageUrl : imageUrls) {
      item.getImages().add(ItemImage.builder().imageUrl(imageUrl).item(item).build());
    }
  }
}

package com.campusmarketplace.repository;

import com.campusmarketplace.entity.Item;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

  @EntityGraph(attributePaths = {"images", "seller", "category"})
  Page<Item> findBySellerId(Long sellerId, Pageable pageable);

  @EntityGraph(attributePaths = {"images", "seller", "category"})
  Page<Item> findAll(Pageable pageable);

  @EntityGraph(attributePaths = {"images", "seller", "category"})
  List<Item> findByCategoryId(Long categoryId);
}

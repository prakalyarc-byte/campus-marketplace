package com.campusmarketplace.config;

import com.campusmarketplace.entity.Category;
import com.campusmarketplace.entity.Item;
import com.campusmarketplace.entity.ItemImage;
import com.campusmarketplace.entity.User;
import com.campusmarketplace.entity.Wishlist;
import com.campusmarketplace.entity.enums.ItemCondition;
import com.campusmarketplace.entity.enums.ItemStatus;
import com.campusmarketplace.repository.CategoryRepository;
import com.campusmarketplace.repository.ItemRepository;
import com.campusmarketplace.repository.UserRepository;
import com.campusmarketplace.repository.WishlistRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "app.demo.enabled",
    havingValue = "true")
@RequiredArgsConstructor
public class DataSeeder {

  @Bean
  @org.springframework.core.annotation.Order(0)
  CommandLineRunner seedData(
      CategoryRepository categoryRepository,
      UserRepository userRepository,
      ItemRepository itemRepository,
      WishlistRepository wishlistRepository,
      PasswordEncoder passwordEncoder) {
    return args -> {
      if (categoryRepository.count() > 0) {
        return;
      }

      List<Category> categories =
          List.of(
                  "Books",
                  "Electronics",
                  "Furniture",
                  "Cycles",
                  "Hostel Essentials",
                  "Lab Equipment",
                  "Notes",
                  "Others")
              .stream()
              .map(name -> categoryRepository.save(Category.builder().name(name).build()))
              .toList();

      User sellerOne =
          userRepository.save(
              User.builder()
                  .name("Aarav Patel")
                  .email("aarav@example.com")
                  .password(passwordEncoder.encode("Password123!"))
                  .phone("9876543210")
                  .college("Campus University")
                  .build());

      User sellerTwo =
          userRepository.save(
              User.builder()
                  .name("Meera Singh")
                  .email("meera@example.com")
                  .password(passwordEncoder.encode("Password123!"))
                  .phone("9876501234")
                  .college("Campus University")
                  .build());

      Item itemOne =
          itemRepository.save(
              Item.builder()
                  .title("Data Structures and Algorithms Book")
                  .description("Well maintained textbook with highlighted notes.")
                  .price(new BigDecimal("399.00"))
                  .condition(ItemCondition.GOOD)
                  .status(ItemStatus.AVAILABLE)
                  .seller(sellerOne)
                  .category(categories.getFirst())
                  .build());
      itemOne
          .getImages()
          .add(
              ItemImage.builder()
                  .imageUrl("https://images.unsplash.com/photo-1532012197267-da84d127e765")
                  .item(itemOne)
                  .build());
      itemRepository.save(itemOne);

      Item itemTwo =
          itemRepository.save(
              Item.builder()
                  .title("Wireless Keyboard and Mouse")
                  .description("USB combo, barely used, perfect for hostel rooms.")
                  .price(new BigDecimal("1299.00"))
                  .condition(ItemCondition.LIKE_NEW)
                  .status(ItemStatus.AVAILABLE)
                  .seller(sellerTwo)
                  .category(categories.get(1))
                  .build());
      itemTwo
          .getImages()
          .add(
              ItemImage.builder()
                  .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8")
                  .item(itemTwo)
                  .build());
      itemRepository.save(itemTwo);

      itemRepository.save(
          Item.builder()
              .title("Study Table")
              .description("Compact wooden study desk with drawer.")
              .price(new BigDecimal("2499.00"))
              .condition(ItemCondition.GOOD)
              .status(ItemStatus.AVAILABLE)
              .seller(sellerOne)
              .category(categories.get(2))
              .build());

      wishlistRepository.save(Wishlist.builder().user(sellerOne).item(itemTwo).build());
    };
  }
}

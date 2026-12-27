package com.campusmarketplace.config;

import com.campusmarketplace.entity.Category;
import com.campusmarketplace.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
@org.springframework.core.annotation.Order(100)
public class CategorySeeder {
  @Bean
  @org.springframework.core.annotation.Order(100)
  CommandLineRunner categories(CategoryRepository repository) {
    return args -> {
      if (repository.count() == 0)
        for (String name :
            java.util.List.of(
                "Books",
                "Electronics",
                "Furniture",
                "Cycles",
                "Hostel Essentials",
                "Lab Equipment",
                "Notes",
                "Others")) repository.save(Category.builder().name(name).build());
    };
  }
}

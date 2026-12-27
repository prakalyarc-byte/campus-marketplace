package com.campusmarketplace.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record ItemUpdateRequest(
    @NotBlank @Size(max = 180) String title,
    @NotBlank @Size(max = 10000) String description,
    @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        @jakarta.validation.constraints.DecimalMax("9999999999.99")
        @jakarta.validation.constraints.Digits(integer = 10, fraction = 2)
        BigDecimal price,
    @NotBlank @jakarta.validation.constraints.Pattern(regexp = "NEW|LIKE_NEW|GOOD|FAIR|POOR")
        String condition,
    @NotNull Long categoryId,
    @NotNull @Size(max = 8)
        List<
                @NotBlank @Size(max = 500)
                @jakarta.validation.constraints.Pattern(
                    regexp = "https://[^\\s]+|/api/images/[a-f0-9\\-]+\\.jpg")
                String>
            imageUrls) {}

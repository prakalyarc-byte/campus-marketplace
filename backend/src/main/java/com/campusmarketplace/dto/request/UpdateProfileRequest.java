package com.campusmarketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 30) String phone,
    @NotBlank @Size(max = 180) String college) {}

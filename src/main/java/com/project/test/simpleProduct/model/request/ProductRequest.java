package com.project.test.simpleProduct.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(
        Integer id,
        @NotBlank
        String productName,
        String description,
        @NotNull
        BigDecimal price
) {
}

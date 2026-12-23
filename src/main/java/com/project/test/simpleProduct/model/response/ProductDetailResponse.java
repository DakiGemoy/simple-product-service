package com.project.test.simpleProduct.model.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record ProductDetailResponse(
        Integer productId,
        String productName,
        String description,
        BigDecimal price,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
}

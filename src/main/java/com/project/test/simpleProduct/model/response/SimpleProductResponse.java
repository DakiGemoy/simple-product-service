package com.project.test.simpleProduct.model.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record SimpleProductResponse(
        Integer productId,
        String productName,
        BigDecimal price,
        LocalDateTime createdAt
) {
}

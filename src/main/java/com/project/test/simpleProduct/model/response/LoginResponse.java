package com.project.test.simpleProduct.model.response;

import lombok.Builder;

@Builder
public record LoginResponse(
        String accessToken
) {
}

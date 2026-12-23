package com.project.test.simpleProduct.model.request;

import jakarta.validation.constraints.NotNull;

public record OnlyIdRequest(
        @NotNull
        Long id
) {
}

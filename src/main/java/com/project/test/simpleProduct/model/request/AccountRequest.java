package com.project.test.simpleProduct.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AccountRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_]{8,50}$",message = "Character, number and underscore only. Min 8 ~ Max 50")
        String username,
        @NotBlank
        @Pattern(regexp = "^(?=.*[!@#$])[A-Za-z0-9!@#$]{8,50}$",message = "Character, number and special character. Min 8 ~ Max 50. Min 1 special character (!@#$)")
        String password
) {
}

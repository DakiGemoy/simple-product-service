package com.project.test.simpleProduct.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BasePaginationRequest {
    private Integer page = 1;

    @NotNull
    @Min(5)
    @Max(100)
    private Long size;

    private String search;
}

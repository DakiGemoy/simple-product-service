package com.project.test.simpleProduct.model.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductPaginationRequest extends BasePaginationRequest{
    private BigDecimal priceFrom;
    private BigDecimal priceTo;
}

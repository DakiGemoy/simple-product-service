package com.project.test.simpleProduct.model.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@JsonPropertyOrder({"code","message","data"})
public class BaseResponse<D> {
    private String code;
    private String message;
    private D data;
}

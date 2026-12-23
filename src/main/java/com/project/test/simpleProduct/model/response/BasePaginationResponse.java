package com.project.test.simpleProduct.model.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@JsonPropertyOrder({"code", "message","totalData","totalPage","currentPage","data"})
public class BasePaginationResponse<D> extends BaseResponse<D>{
    private Integer currentPage;
    private Integer totalPage;
    private Long totalData;
}

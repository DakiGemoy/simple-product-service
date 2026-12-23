package com.project.test.simpleProduct.controller;

import com.project.test.simpleProduct.model.request.OnlyIdRequest;
import com.project.test.simpleProduct.model.request.ProductPaginationRequest;
import com.project.test.simpleProduct.model.request.ProductRequest;
import com.project.test.simpleProduct.model.response.BasePaginationResponse;
import com.project.test.simpleProduct.model.response.BaseResponse;
import com.project.test.simpleProduct.model.response.ProductDetailResponse;
import com.project.test.simpleProduct.model.response.SimpleProductResponse;
import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import com.project.test.simpleProduct.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("product")
public class ProductController {

    private final ProductService productService;

    @PostMapping("/upsert")
    public BaseResponse<Void> upsertProduct(@Valid @RequestBody ProductRequest request){
        productService.upsertProduct(request);
        return BaseResponse.<Void>builder()
                .code("00")
                .message("Success update / insert product")
                .build();
    }

    @PostMapping("/pagination")
    public BasePaginationResponse<List<SimpleProductResponse>> paginationProduk(@Valid @RequestBody ProductPaginationRequest request){
        Page<ProductEntity> productPage = productService.getPaginationProduct(request);

        return BasePaginationResponse.<List<SimpleProductResponse>>builder()
                .code("00")
                .message("Success get pagination product")
                .currentPage(request.getPage())
                .totalData(productPage.getTotalElements())
                .totalPage(productPage.getTotalPages())
                .data(
                        productPage.stream()
                                .map(p->SimpleProductResponse.builder()
                                        .productId(p.getId())
                                        .productName(p.getName())
                                        .price(p.getPrice())
                                        .createdAt(p.getCreatedAt())
                                        .build()
                                ).toList()
                ).build();
    }

    @PostMapping("/detail")
    public BaseResponse<ProductDetailResponse> getDetailProduct(@Valid @RequestBody OnlyIdRequest request){
        return BaseResponse.<ProductDetailResponse>builder()
                .code("00")
                .message("Success get detail product")
                .data(productService.getDetailProduct(request)).build();
    }

    @DeleteMapping("/delete")
    public BaseResponse<Void> deleteProduct(@Valid @RequestBody OnlyIdRequest request){
        productService.deleteProduct(request);
        return BaseResponse.<Void>builder()
                .code("00")
                .message("Success delete product")
                .build();
    }
}

package com.project.test.simpleProduct.service;

import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.model.request.OnlyIdRequest;
import com.project.test.simpleProduct.model.request.ProductPaginationRequest;
import com.project.test.simpleProduct.model.request.ProductRequest;
import com.project.test.simpleProduct.model.response.ProductDetailResponse;
import com.project.test.simpleProduct.persistence.ProductSpecification;
import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import com.project.test.simpleProduct.persistence.repository.ProductRepository;
import com.project.test.simpleProduct.util.CommonUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Log4j2
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final TransactionalService transactionalService;

    //method for insert / update record
    public void upsertProduct(ProductRequest payload){
        ProductEntity product;
        if (CommonUtil.checkIsNotBlank(payload.id())){ //if id is present, then it will process update
            product = productRepository.findById(payload.id())
                    .orElseThrow(()->new ProcessException(HttpStatus.NOT_FOUND,"Product not found"));

            if (productRepository.existsByNameAndIdNot(payload.productName(),payload.id()))
                throw new ProcessException(HttpStatus.BAD_REQUEST,"Product name must be identical");

            product.setUpdatedAt(LocalDateTime.now());
            product.setUpdatedBy(CommonUtil.getCurrentUsername());
        } else { //otherwise, create a new record
            if (productRepository.existsByName(payload.productName()))
                throw new ProcessException(HttpStatus.BAD_REQUEST,"Product name must be identical");

            product = new ProductEntity();
            product.setCreatedAt(LocalDateTime.now());
            product.setCreatedBy(CommonUtil.getCurrentUsername());
        }

        if (payload.price().compareTo(BigDecimal.ZERO) <= 0)
            throw new ProcessException(HttpStatus.BAD_REQUEST,"Price cannot equals or lower 0");
        product.setName(payload.productName());
        product.setDescription(payload.description());
        product.setPrice(payload.price());
        productRepository.save(product);
    }

    public ProductDetailResponse getDetailProduct(OnlyIdRequest request){
        ProductEntity product = productRepository.findById(request.id().intValue())
                .orElseThrow(()->new ProcessException(HttpStatus.NOT_FOUND,"Product not found"));

        return ProductDetailResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .price(product.getPrice())
                .description(product.getDescription())
                .createdAt(product.getCreatedAt())
                .createdBy(product.getCreatedBy())
                .updatedAt(product.getUpdatedAt())
                .updatedBy(product.getUpdatedBy())
                .build();
    }

    public Page<ProductEntity> getPaginationProduct(ProductPaginationRequest request){
        Pageable page = PageRequest.of(request.getPage()-1,
                request.getSize().intValue(),
                Sort.by("createdAt"));
        Specification<ProductEntity> filter = ProductSpecification.filter(request.getSearch(), request.getPriceFrom(), request.getPriceTo());

        return productRepository.findAll(filter,page);
    }

    @Transactional
    public void deleteProduct(OnlyIdRequest request){
        if (!productRepository.existsById(request.id().intValue()))
            throw new ProcessException(HttpStatus.NOT_FOUND,"Product not found");

        transactionalService.deleteProduct(request.id().intValue());
    }
}

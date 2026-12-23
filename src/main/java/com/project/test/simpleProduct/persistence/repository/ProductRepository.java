package com.project.test.simpleProduct.persistence.repository;

import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface ProductRepository extends JpaRepository<ProductEntity, Integer>, JpaSpecificationExecutor<ProductEntity> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Integer id);
}

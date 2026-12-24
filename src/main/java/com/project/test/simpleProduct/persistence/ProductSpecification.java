package com.project.test.simpleProduct.persistence;


import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import com.project.test.simpleProduct.util.CommonUtil;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {
    private ProductSpecification(){}

    public static Specification<ProductEntity> filter(String search,
                                                      BigDecimal from,
                                                      BigDecimal to){
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (CommonUtil.checkIsNotBlank(search)){
                String pattern = "%" + search + "%";

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name"))
                                ,pattern)
                );
            }

            if (needToSearch(from,to)){
                Predicate start = criteriaBuilder.greaterThanOrEqualTo(root.get("price"),from);
                Predicate end = criteriaBuilder.lessThanOrEqualTo(root.get("price"),to);
                predicates.add(criteriaBuilder.and(start,end));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean needToSearch(BigDecimal from, BigDecimal to){
        if ((from!=null && to==null) || (from==null && to!=null))
            throw new ProcessException(HttpStatus.BAD_REQUEST,"Price range is not valid");

        if (from != null){
            if (from.compareTo(to) >= 0)
                throw new ProcessException(HttpStatus.BAD_REQUEST,"Price range is not valid");

            return true; //if all validation passed, then return true
        }

        return false; //if all decision is not checked, then return false
    }
}

package com.project.test.simpleProduct.service;

import com.project.test.simpleProduct.persistence.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionalService {

    //special service for some transactional database process

    private final ProductRepository productRepository;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void deleteProduct(Integer productId){
        productRepository.deleteById(productId);
    }

}

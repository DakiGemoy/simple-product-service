package com.project.test.simpleProduct.persistence.repository;

import com.project.test.simpleProduct.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity,Long> {
    boolean existsByUsername(String username);
    Optional<AccountEntity> findByUsername(String username);
}

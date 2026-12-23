package com.project.test.simpleProduct.persistence.repository;

import com.project.test.simpleProduct.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity,Long> {
}

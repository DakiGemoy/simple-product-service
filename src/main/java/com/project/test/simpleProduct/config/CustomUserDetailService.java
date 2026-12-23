package com.project.test.simpleProduct.config;

import com.project.test.simpleProduct.persistence.entity.AccountEntity;
import com.project.test.simpleProduct.persistence.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final AccountRepository accountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AccountEntity account = accountRepository.findByUsername(username)
                .orElseThrow(()->new UsernameNotFoundException("Username not found"));

        return new User(account.getUsername(),
                account.getPassBlock(),
                Collections.emptyList());
    }
}

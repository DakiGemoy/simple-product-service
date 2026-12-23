package com.project.test.simpleProduct.service;

import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.model.request.AccountRequest;
import com.project.test.simpleProduct.model.request.LoginRequest;
import com.project.test.simpleProduct.model.response.LoginResponse;
import com.project.test.simpleProduct.persistence.entity.AccountEntity;
import com.project.test.simpleProduct.persistence.repository.AccountRepository;
import com.project.test.simpleProduct.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Log4j2
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;

    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public void registerAccount(AccountRequest request){
        if (accountRepository.existsByUsername(request.username()))
            throw new ProcessException(HttpStatus.BAD_REQUEST,"Username already registered");

        AccountEntity account = new AccountEntity();
        account.setUsername(request.username());
        account.setPassBlock(passwordEncoder.encode(request.password()));
        account.setCreatedAt(LocalDateTime.now());

        accountRepository.save(account);
    }

    public LoginResponse login(LoginRequest request){
        String username = request.username();
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username,request.password()));
            SecurityContextHolder.getContext().setAuthentication(auth);
            return LoginResponse.builder()
                    .accessToken(jwtUtil.generateToken(username))
                    .build();
        } catch (ProcessException pe){
            throw pe;
        } catch (BadCredentialsException pe){
            log.error("Username {} password mismatch / Username not found",username);
            throw new ProcessException(HttpStatus.BAD_REQUEST,"Invalid username / password");
        } catch (Exception e){
            log.error("Unhandled error",e);
            throw new ProcessException(HttpStatus.INTERNAL_SERVER_ERROR,"Unhandled error");
        }
    }

}

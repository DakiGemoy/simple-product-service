package com.project.test.simpleProduct;

import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.model.request.AccountRequest;
import com.project.test.simpleProduct.model.request.LoginRequest;
import com.project.test.simpleProduct.model.request.OnlyIdRequest;
import com.project.test.simpleProduct.model.request.ProductPaginationRequest;
import com.project.test.simpleProduct.model.request.ProductRequest;
import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import com.project.test.simpleProduct.persistence.repository.AccountRepository;
import com.project.test.simpleProduct.persistence.repository.ProductRepository;
import com.project.test.simpleProduct.service.AuthService;
import com.project.test.simpleProduct.service.ProductService;
import com.project.test.simpleProduct.service.TransactionalService;
import com.project.test.simpleProduct.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ServiceTests {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registersAccountAndRejectsDuplicateUsername() {
        AccountRepository repository = mock(AccountRepository.class);
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(), mock(JwtUtil.class),
                mock(AuthenticationManager.class));
        when(repository.existsByUsername("user_name")).thenReturn(false);

        service.registerAccount(new AccountRequest("user_name", "password#1"));

        verify(repository).save(argThat(account ->
                account.getUsername().equals("user_name")
                        && new BCryptPasswordEncoder().matches("password#1", account.getPassBlock())
                        && account.getCreatedAt() != null));
        when(repository.existsByUsername("user_name")).thenReturn(true);
        ProcessException error = assertThrows(ProcessException.class,
                () -> service.registerAccount(new AccountRequest("user_name", "password#1")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    void logsInAndMapsAuthenticationFailures() {
        AccountRepository repository = mock(AccountRepository.class);
        JwtUtil jwtUtil = mock(JwtUtil.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        AuthService service = new AuthService(repository, new BCryptPasswordEncoder(), jwtUtil, manager);
        Authentication authentication = mock(Authentication.class);
        when(manager.authenticate(any())).thenReturn(authentication);
        when(jwtUtil.generateToken("user")).thenReturn("signed-token");

        assertEquals("signed-token", service.login(new LoginRequest("user", "password")).accessToken());
        assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());

        doThrow(new BadCredentialsException("bad credentials")).when(manager).authenticate(any());
        ProcessException badCredentials = assertThrows(ProcessException.class,
                () -> service.login(new LoginRequest("user", "wrong")));
        assertEquals(HttpStatus.BAD_REQUEST, badCredentials.getStatus());

        doThrow(new IllegalStateException("unexpected")).when(manager).authenticate(any());
        ProcessException unexpected = assertThrows(ProcessException.class,
                () -> service.login(new LoginRequest("user", "wrong")));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, unexpected.getStatus());

        ProcessException expected = new ProcessException(HttpStatus.FORBIDDEN, "denied");
        doThrow(expected).when(manager).authenticate(any());
        assertSame(expected, assertThrows(ProcessException.class,
                () -> service.login(new LoginRequest("user", "password"))));
    }

    @Test
    void createsUpdatesReadsPagesAndDeletesProducts() {
        ProductRepository repository = mock(ProductRepository.class);
        TransactionalService transactionalService = mock(TransactionalService.class);
        ProductService service = new ProductService(repository, transactionalService);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("tester", "n/a"));

        ProductRequest create = new ProductRequest(null, "Coffee", "Ground coffee", new BigDecimal("10.50"));
        when(repository.existsByName("Coffee")).thenReturn(false);
        service.upsertProduct(create);
        verify(repository).save(argThat(product ->
                product.getName().equals("Coffee")
                        && product.getCreatedBy().equals("tester")
                        && product.getCreatedAt() != null));

        ProductEntity existing = new ProductEntity();
        existing.setId(7);
        existing.setName("Coffee");
        when(repository.findById(7)).thenReturn(Optional.of(existing));
        when(repository.existsByNameAndIdNot("Tea", 7)).thenReturn(false);
        service.upsertProduct(new ProductRequest(7, "Tea", "Loose leaf", new BigDecimal("4.00")));
        verify(repository).save(argThat(product ->
                product.getName().equals("Tea")
                        && product.getUpdatedBy().equals("tester")
                        && product.getUpdatedAt() != null));

        ProcessException missingForUpdate = assertThrows(ProcessException.class,
                () -> service.upsertProduct(new ProductRequest(8, "Milk", "", BigDecimal.ONE)));
        assertEquals(HttpStatus.NOT_FOUND, missingForUpdate.getStatus());

        when(repository.existsByNameAndIdNot("Coffee", 7)).thenReturn(true);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ProcessException.class,
                () -> service.upsertProduct(new ProductRequest(7, "Coffee", "", BigDecimal.ONE))).getStatus());
        when(repository.existsByName("Coffee")).thenReturn(true);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ProcessException.class,
                () -> service.upsertProduct(new ProductRequest(null, "Coffee", "", BigDecimal.ONE))).getStatus());
        when(repository.existsByName("Zero")).thenReturn(false);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ProcessException.class,
                () -> service.upsertProduct(new ProductRequest(null, "Zero", "", BigDecimal.ZERO))).getStatus());

        existing.setPrice(new BigDecimal("4.00"));
        existing.setDescription("Loose leaf");
        when(repository.findById(7)).thenReturn(Optional.of(existing));
        assertEquals("Tea", service.getDetailProduct(new OnlyIdRequest(7L)).productName());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ProcessException.class,
                () -> service.getDetailProduct(new OnlyIdRequest(99L))).getStatus());

        ProductPaginationRequest pagination = new ProductPaginationRequest();
        pagination.setPage(1);
        pagination.setSize(5L);
        when(repository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(existing), PageRequest.of(0, 5), 1));
        assertEquals(1, service.getPaginationProduct(pagination).getTotalElements());

        when(repository.existsById(7)).thenReturn(true);
        service.deleteProduct(new OnlyIdRequest(7L));
        verify(transactionalService).deleteProduct(7);
        when(repository.existsById(99)).thenReturn(false);
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ProcessException.class,
                () -> service.deleteProduct(new OnlyIdRequest(99L))).getStatus());
    }
}

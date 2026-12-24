package com.project.test.simpleProduct;

import com.project.test.simpleProduct.config.CustomAccessDeniedHandler;
import com.project.test.simpleProduct.config.CustomEntryPoint;
import com.project.test.simpleProduct.config.CustomUserDetailService;
import com.project.test.simpleProduct.config.GlobalExceptionHandler;
import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.controller.AuthController;
import com.project.test.simpleProduct.controller.ProductController;
import com.project.test.simpleProduct.model.request.AccountRequest;
import com.project.test.simpleProduct.model.request.LoginRequest;
import com.project.test.simpleProduct.model.request.OnlyIdRequest;
import com.project.test.simpleProduct.model.request.ProductPaginationRequest;
import com.project.test.simpleProduct.model.request.ProductRequest;
import com.project.test.simpleProduct.model.response.LoginResponse;
import com.project.test.simpleProduct.persistence.entity.AccountEntity;
import com.project.test.simpleProduct.persistence.entity.ProductEntity;
import com.project.test.simpleProduct.persistence.repository.AccountRepository;
import com.project.test.simpleProduct.service.AuthService;
import com.project.test.simpleProduct.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WebTests {

    @Test
    void authControllerReturnsSuccessfulResponses() {
        AuthService service = mock(AuthService.class);
        AuthController controller = new AuthController(service);
        AccountRequest account = new AccountRequest("username", "password#1");
        LoginRequest login = new LoginRequest("username", "password#1");
        when(service.login(login)).thenReturn(LoginResponse.builder().accessToken("token").build());

        assertEquals("00", controller.registerAccount(account).getCode());
        assertEquals("00", controller.login(login).getCode());
        assertEquals("token", controller.login(login).getData().accessToken());
        verify(service).registerAccount(account);
    }

    @Test
    void productControllerMapsServiceResults() {
        ProductService service = mock(ProductService.class);
        ProductController controller = new ProductController(service);
        ProductEntity product = new ProductEntity();
        product.setId(2);
        product.setName("Coffee");
        product.setPrice(new BigDecimal("3.50"));
        ProductPaginationRequest pagination = new ProductPaginationRequest();
        pagination.setPage(1);
        pagination.setSize(5L);
        when(service.getPaginationProduct(pagination))
                .thenReturn(new PageImpl<>(List.of(product), PageRequest.of(0, 5), 1));

        var response = controller.paginationProduk(pagination);
        assertEquals("Coffee", response.getData().get(0).productName());
        assertEquals(1L, response.getTotalData());
        assertEquals("00", controller.upsertProduct(new ProductRequest(null, "Coffee", "", BigDecimal.ONE)).getCode());

        when(service.getDetailProduct(new OnlyIdRequest(2L))).thenReturn(
                com.project.test.simpleProduct.model.response.ProductDetailResponse.builder()
                        .productId(2).productName("Coffee").price(BigDecimal.ONE).build());
        assertEquals(2, controller.getDetailProduct(new OnlyIdRequest(2L)).getData().productId());
        assertEquals("00", controller.deleteProduct(new OnlyIdRequest(2L)).getCode());
        verify(service).deleteProduct(new OnlyIdRequest(2L));
    }

    @Test
    void userDetailsAreLoadedOrRejected() {
        AccountRepository repository = mock(AccountRepository.class);
        CustomUserDetailService service = new CustomUserDetailService(repository);
        AccountEntity account = new AccountEntity();
        account.setUsername("username");
        account.setPassBlock("encoded");
        when(repository.findByUsername("username")).thenReturn(Optional.of(account));

        var user = service.loadUserByUsername("username");
        assertEquals("username", user.getUsername());
        assertEquals("encoded", user.getPassword());
        assertTrue(user.getAuthorities().isEmpty());

        when(repository.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
    }

    @Test
    void exceptionHandlersReturnExpectedStatusAndBodies() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleIllegalArgument(new IllegalArgumentException("bad")).getStatusCode());
        assertEquals("Request body required",
                handler.reqBodyRequired(new HttpMessageNotReadableException("invalid", null)).getBody().getMessage());
        assertEquals("Method PATCH not allowed",
                handler.methodNotAllowed(new HttpRequestMethodNotSupportedException("PATCH")).getBody().getMessage());

        BindException binding = new BindException(new Object(), "request");
        binding.addError(new FieldError("request", "name", "must not be blank"));
        var validationResponse = handler.handleCustomException(binding);
        assertEquals("must not be blank", validationResponse.getBody().getData().get("name"));

        ProcessException processException = new ProcessException(HttpStatus.CONFLICT, "CUSTOM", "conflict");
        var processResponse = handler.handleCustomException(processException);
        assertEquals(HttpStatus.CONFLICT, processResponse.getStatusCode());
        assertEquals("CUSTOM", processResponse.getBody().getCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, handler.handleBaseException(new RuntimeException()).getStatusCode());
        assertEquals("Hasil pencarian data tidak sesuai",
                handler.handlerNotUniqueData(new IncorrectResultSizeDataAccessException(1, 2)).getBody().getMessage());
    }

    @Test
    void securityHandlersWriteJsonResponses() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse unauthorized = new MockHttpServletResponse();
        new CustomEntryPoint().commence(request, unauthorized, new BadCredentialsException("Authentication required"));
        assertEquals(401, unauthorized.getStatus());
        assertTrue(unauthorized.getContentAsString().contains("Authentication required"));

        MockHttpServletResponse forbidden = new MockHttpServletResponse();
        new CustomAccessDeniedHandler().handle(request, forbidden, new AccessDeniedException("denied"));
        assertEquals(403, forbidden.getStatus());
        assertTrue(forbidden.getContentAsString().contains("Access denied"));
    }
}

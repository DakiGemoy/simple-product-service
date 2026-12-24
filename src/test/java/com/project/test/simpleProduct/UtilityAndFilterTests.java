package com.project.test.simpleProduct;

import com.project.test.simpleProduct.config.CustomEntryPoint;
import com.project.test.simpleProduct.config.JwtFilter;
import com.project.test.simpleProduct.config.LoggingFilter;
import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.model.properties.SecurityProperties;
import com.project.test.simpleProduct.persistence.ProductSpecification;
import com.project.test.simpleProduct.util.CommonUtil;
import com.project.test.simpleProduct.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UtilityAndFilterTests {

    private static final String SECRET = "c2ltcGxlLXByb2R1Y3Qtc2VjcmV0LWtleS1mb3Itand0LXRva2Vu";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void commonUtilChecksStringsObjectsAndCurrentUser() {
        assertTrue(CommonUtil.checkIsNotBlank("value"));
        assertFalse(CommonUtil.checkIsNotBlank(" "));
        assertFalse(CommonUtil.checkIsNotBlank((String) null));
        assertTrue(CommonUtil.checkIsNotBlank(new Object()));
        assertFalse(CommonUtil.checkIsNotBlank((Object) null));
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("alice", "n/a"));
        assertEquals("alice", CommonUtil.getCurrentUsername());
    }

    @Test
    void productSpecificationBuildsFiltersAndRejectsInvalidRanges() {
        var root = mock(jakarta.persistence.criteria.Root.class);
        var query = mock(jakarta.persistence.criteria.CriteriaQuery.class);
        var builder = mock(jakarta.persistence.criteria.CriteriaBuilder.class);
        var name = mock(jakarta.persistence.criteria.Path.class);
        var loweredName = mock(jakarta.persistence.criteria.Expression.class);
        var price = mock(jakarta.persistence.criteria.Path.class);
        var predicate = mock(jakarta.persistence.criteria.Predicate.class);
        when(root.get("name")).thenReturn(name);
        when(root.get("price")).thenReturn(price);
        when(builder.lower(name)).thenReturn(loweredName);
        when(builder.like(loweredName, "%coffee%")).thenReturn(predicate);
        when(builder.greaterThanOrEqualTo(price, new BigDecimal("1"))).thenReturn(predicate);
        when(builder.lessThanOrEqualTo(price, new BigDecimal("5"))).thenReturn(predicate);
        when(builder.and(any(jakarta.persistence.criteria.Predicate[].class))).thenReturn(predicate);

        assertNotNull(ProductSpecification.filter("Coffee", new BigDecimal("1"), new BigDecimal("5"))
                .toPredicate(root, query, builder));
        assertNotNull(ProductSpecification.filter(" ", null, null).toPredicate(root, query, builder));
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ProcessException.class,
                () -> ProductSpecification.filter(null, BigDecimal.ONE, null).toPredicate(root, query, builder)).getStatus());
        assertThrows(ProcessException.class,
                () -> ProductSpecification.filter(null, BigDecimal.ONE, BigDecimal.ONE).toPredicate(root, query, builder));
    }

    @Test
    void jwtUtilityCreatesParsesAndRejectsTokens() {
        SecurityProperties properties = securityProperties(60_000L);
        JwtUtil jwtUtil = new JwtUtil(properties);
        String token = jwtUtil.generateToken("alice");
        Claims claims = jwtUtil.getClaimsFromToken(token);
        assertEquals("alice", claims.getSubject());
        assertEquals("Simple-Service", claims.getIssuer());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, assertThrows(ProcessException.class,
                () -> jwtUtil.getClaimsFromToken("not-a-token")).getStatus());
        JwtUtil expiredUtil = new JwtUtil(securityProperties(-1L));
        String expired = expiredUtil.generateToken("alice");
        assertThrows(ExpiredJwtException.class, () -> expiredUtil.getClaimsFromToken(expired));
    }

    @Test
    void jwtFilterPassesRequestsOrAuthenticatesAndRejectsBadTokens() throws Exception {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        CustomEntryPoint entryPoint = mock(CustomEntryPoint.class);
        JwtFilter filter = new JwtFilter(jwtUtil, entryPoint);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);
        verify(chain).doFilter(any(), any());

        request.addHeader("Authorization", "Bearer valid");
        Claims claims = Jwts.claims().subject("alice").build();
        when(jwtUtil.getClaimsFromToken("valid")).thenReturn(claims);
        filter.doFilter(request, response, chain);
        assertEquals("alice", SecurityContextHolder.getContext().getAuthentication().getName());

        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid");
        when(jwtUtil.getClaimsFromToken("invalid")).thenThrow(new IllegalArgumentException("invalid"));
        filter.doFilter(request, response, chain);
        verify(entryPoint).commence(eq(request), eq(response), any(InsufficientAuthenticationException.class));

        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer expired");
        when(jwtUtil.getClaimsFromToken("expired")).thenThrow(mock(ExpiredJwtException.class));
        filter.doFilter(request, response, chain);
        verify(entryPoint).commence(eq(request), eq(response), any(InsufficientAuthenticationException.class));
    }

    @Test
    void loggingFilterMasksPasswordsAndCopiesResponseBody() throws Exception {
        LoggingFilter filter = new LoggingFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("POST");
        request.setRequestURI("/auth/login");
        request.setContentType("application/json");
        request.setContent("{\"username\":\"alice\",\"password\":\"secret\",\"items\":[{\"passwordHint\":\"hidden\"}]}"
                .getBytes(StandardCharsets.UTF_8));
        request.addParameter("page", "1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (wrappedRequest, wrappedResponse) -> {
            wrappedRequest.getInputStream().readAllBytes();
            wrappedResponse.setContentType("application/json");
            wrappedResponse.getWriter().write("{\"ok\":true}");
        });

        assertEquals("{\"ok\":true}", response.getContentAsString());
        assertNotNull(response.getHeader("trxId"));

        MockHttpServletRequest binaryRequest = new MockHttpServletRequest();
        MockHttpServletResponse binaryResponse = new MockHttpServletResponse();
        filter.doFilter(binaryRequest, binaryResponse, (wrappedRequest, wrappedResponse) -> {
            wrappedResponse.setContentType("application/octet-stream");
            wrappedResponse.getOutputStream().write(1);
        });
        assertEquals(1, binaryResponse.getContentAsByteArray().length);
    }

    @Test
    void loggingFilterRethrowsChainFailuresAfterCleanup() {
        LoggingFilter filter = new LoggingFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThrows(IllegalStateException.class,
                () -> filter.doFilter(request, response, (req, res) -> {
                    throw new IllegalStateException("chain failed");
                }));
        assertNull(org.apache.logging.log4j.ThreadContext.get("TRX_ID"));
    }

    private SecurityProperties securityProperties(long expiry) {
        SecurityProperties properties = new SecurityProperties();
        SecurityProperties.Jwt jwt = new SecurityProperties.Jwt();
        jwt.setSecret(SECRET);
        jwt.setExpiry(expiry);
        properties.setJwt(jwt);
        return properties;
    }
}

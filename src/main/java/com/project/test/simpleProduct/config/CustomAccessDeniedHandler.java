package com.project.test.simpleProduct.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.test.simpleProduct.model.response.BaseResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpStatus.FORBIDDEN.value());

        BaseResponse<Void> resp = BaseResponse.<Void>builder()
                .code("01")
                .message("Access denied")
                .build();
        response.getWriter().write((new ObjectMapper().writeValueAsString(resp)));
    }
}

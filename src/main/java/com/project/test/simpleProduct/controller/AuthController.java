package com.project.test.simpleProduct.controller;

import com.project.test.simpleProduct.model.request.AccountRequest;
import com.project.test.simpleProduct.model.request.LoginRequest;
import com.project.test.simpleProduct.model.response.BaseResponse;
import com.project.test.simpleProduct.model.response.LoginResponse;
import com.project.test.simpleProduct.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public BaseResponse<Void> registerAccount(@Valid @RequestBody AccountRequest request){
        authService.registerAccount(request);
        return BaseResponse.<Void>builder()
                .code("00")
                .message("Success register user")
                .build();
    }

    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        return BaseResponse.<LoginResponse>builder()
                .code("00")
                .message("Success login")
                .data(authService.login(request))
                .build();
    }

}

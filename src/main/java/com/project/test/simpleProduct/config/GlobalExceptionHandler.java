package com.project.test.simpleProduct.config;

import com.project.test.simpleProduct.model.response.BaseResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<BaseResponse<String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(
                        BaseResponse.<String>builder()
                                .code("05")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse<String>> reqBodyRequired(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(
                        BaseResponse.<String>builder()
                                .code("05")
                                .message("Request body required")
                                .build()
                );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<BaseResponse<String>> methodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.badRequest()
                .body(
                        BaseResponse.<String>builder()
                                .code("05")
                                .message("Method "+ex.getMethod()+" not allowed")
                                .build()
                );
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<BaseResponse<Map<String,String>>> handleCustomException(Exception ex) {
        Map<String, String> errors = new HashMap<>();

        if (ex instanceof MethodArgumentNotValidException mex){
            mex.getBindingResult().getFieldErrors()
                    .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        } else {
            ((BindException) ex).getBindingResult().getFieldErrors()
                    .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        }

        return ResponseEntity.badRequest()
                .body(
                        BaseResponse.<Map<String,String>>builder()
                                .message("Bad Request")
                                .code(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                                .data(errors)
                                .build()
                );
    }

    @ExceptionHandler(ProcessException.class)
    public ResponseEntity<BaseResponse<Void>> handleCustomException(ProcessException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(
                        BaseResponse.<Void>builder()
                                .code(
                                        ex.getCode()!=null ? ex.getCode() : String.valueOf(ex.getStatus().value())
                                )
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler({
            Exception.class,
            RuntimeException.class})
    public ResponseEntity<BaseResponse<Void>> handleBaseException(Exception ex) {
        log.error("Internal error {}",ex.getMessage(),ex);
        return ResponseEntity.status(500)
                .body(
                        BaseResponse.<Void>builder()
                                .code(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                                .message("Internal server error")
                                .build()
                );
    }

    @ExceptionHandler(IncorrectResultSizeDataAccessException.class)
    public ResponseEntity<BaseResponse<Void>> handlerNotUniqueData(IncorrectResultSizeDataAccessException ex) {
        return ResponseEntity.status(500)
                .body(
                        BaseResponse.<Void>builder()
                                .code(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                                .message("Hasil pencarian data tidak sesuai")
                                .build()
                );
    }
}

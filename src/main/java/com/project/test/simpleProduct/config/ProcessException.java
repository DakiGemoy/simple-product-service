package com.project.test.simpleProduct.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProcessException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public ProcessException(HttpStatus status,String message) {
        super(message);
        this.status = status;
        this.code = String.valueOf(status.value());
    }

    public ProcessException(HttpStatus status,String code,String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}

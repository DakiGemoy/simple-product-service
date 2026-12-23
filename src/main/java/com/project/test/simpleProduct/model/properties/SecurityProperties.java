package com.project.test.simpleProduct.model.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties("security")
public class SecurityProperties {

    private Jwt jwt;
    private Api api;

    @Data
    public static class Jwt{
        private String secret;
        private Long expiry;
    }

    @Data
    public static class Api{
        private List<String> permitAll;
    }
}

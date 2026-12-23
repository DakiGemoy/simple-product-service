package com.project.test.simpleProduct.util;

import com.project.test.simpleProduct.config.ProcessException;
import com.project.test.simpleProduct.model.properties.SecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Date;

@Log4j2
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final SecurityProperties securityProperties;

    public String generateToken(String username){
        return Jwts.builder()
                .subject(username)
                .issuer("Simple-Service")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + securityProperties.getJwt().getExpiry()))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(securityProperties.getJwt().getSecret())))
                .compact();
    }

    public Claims getClaimsFromToken(String token){
        try {
            return Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(securityProperties.getJwt().getSecret())))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ej){
            throw ej;
        } catch (Exception e){
            log.error("Error parsing key-token",e);
            throw new ProcessException(HttpStatus.INTERNAL_SERVER_ERROR,"Error parsing token");
        }
    }
}

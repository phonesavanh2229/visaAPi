package com.example.VisaAndContractEmployee.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.stereotype.Component;
import  java.util.*;
import java.util.Date;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
@Component
public class JwtTokenProvider {

    private final String secretKey;

    public JwtTokenProvider() {
        ResourceBundle bundle = ResourceBundle.getBundle("application");
        this.secretKey = bundle.getString("jwt.secret");
    }


    public String createToken(String username, List<String> roles) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + 10 * 60 * 1000))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    // Deprecated: use createToken(username, roles) instead
    @Deprecated
    public String createToken(String username) {
        return createToken(username, List.of());
    }

    public String createRefreshToken(String username) {
        Date now = new Date();
        long refreshTokenValidityInMilliseconds = 7 * 24 * 60 * 60 * 1000L;
        Date validity = new Date(now.getTime() + refreshTokenValidityInMilliseconds);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {

            System.err.println("JWT token is expired");
            throw new RuntimeException("JWT token is expired", e);
        } catch (UnsupportedJwtException e) {

            System.err.println("JWT token is unsupported");
            throw new RuntimeException("JWT token is unsupported", e);
        } catch (MalformedJwtException e) {
            System.err.println("JWT token is malformed");
            throw new RuntimeException("JWT token is malformed", e);
        } catch (Exception e) {
            System.err.println("Invalid JWT token");
            throw new RuntimeException("Invalid JWT token", e);
        }
    }
    public List<String> getRolesFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
        Object roles = claims.get("roles");
        if (roles instanceof List<?>) {
            return ((List<?>) roles).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
}

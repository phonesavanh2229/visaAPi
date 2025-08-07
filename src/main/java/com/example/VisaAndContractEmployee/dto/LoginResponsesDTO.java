package com.example.VisaAndContractEmployee.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor

public class LoginResponsesDTO {

    private String token;
    
    @JsonIgnore
    private String refreshToken;
    
    private String type;
    private int expiresIn;
    private long issuedAt;
    private String timezone;
    private UserDTO user;
    private List<String> roles;

    @Data
    @Builder
    @AllArgsConstructor
    public static class UserDTO {

        private Long id;
        private String username;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

}

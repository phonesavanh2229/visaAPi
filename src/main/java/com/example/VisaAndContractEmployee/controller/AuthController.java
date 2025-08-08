package com.example.VisaAndContractEmployee.controller;

import com.example.VisaAndContractEmployee.dto.ApiResponse;
import com.example.VisaAndContractEmployee.dto.LoginRequest;
import com.example.VisaAndContractEmployee.dto.LoginResponsesDTO;
import com.example.VisaAndContractEmployee.exception.InvalidCredentialsException;
import com.example.VisaAndContractEmployee.model.UserEntity;
import com.example.VisaAndContractEmployee.ratelimiter.IpRateLimiter;
import com.example.VisaAndContractEmployee.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author stl_sdd_phonesavanh
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {

    @Autowired
    AuthService authService;
    private final IpRateLimiter rateLimiter = new IpRateLimiter(5, 60_000);


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(HttpServletRequest request, @RequestBody UserEntity user) {
        if (!rateLimiter.isAllowed(request.getRemoteAddr())) {
            ApiResponse<String> response = ApiResponse.<String>builder()
                    .success(false)
                    .status(429)
                    .message("Too many registration attempts. Please try again later.")
                    .data(null)
                    .timestamp(LocalDateTime.now())
                    .build();

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
        }

        try {
            authService.register(user);

            ApiResponse<String> response = ApiResponse.<String>builder()
                    .success(true)
                    .status(201)
                    .message("User registered successfully")
                    .data(null)
                    .timestamp(LocalDateTime.now())
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            ApiResponse<String> response = ApiResponse.<String>builder()
                    .success(false)
                    .status(400)
                    .message(e.getMessage())
                    .data(null)
                    .timestamp(LocalDateTime.now())
                    .build();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(HttpServletRequest request, HttpServletResponse response, @RequestBody LoginRequest loginRequest) {
        if (!rateLimiter.isAllowed(request.getRemoteAddr())) {
            ApiResponse<LoginResponsesDTO> errorResponse = ApiResponse.<LoginResponsesDTO>builder()
                    .success(false)
                    .message("Too many login attempts. Please try again later.")
                    .status(HttpStatus.TOO_MANY_REQUESTS.value())
                    .timestamp(LocalDateTime.now())
                    .build();
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(errorResponse);
        }
        try {
            LoginResponsesDTO loginResponse = authService.login(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
            );
            String cookieValue = String.format(
                    "refreshToken=%s; HttpOnly; Secure; Path=/; Max-Age=%d; SameSite=Lax; Domain=localhost",
                    loginResponse.getRefreshToken(),
                    7 * 24 * 60 * 60
            );
            response.addHeader("Set-Cookie", cookieValue);
            ApiResponse<LoginResponsesDTO> successResponse = ApiResponse.<LoginResponsesDTO>builder()
                    .success(true)
                    .message("Login successful.")
                    .status(HttpStatus.OK.value())
                    .data(loginResponse)
                    .timestamp(LocalDateTime.now())
                    .build();
            return ResponseEntity.ok(successResponse);

        } catch (InvalidCredentialsException e) {
            ApiResponse<LoginResponsesDTO> errorResponse = ApiResponse.<LoginResponsesDTO>builder()
                    .success(false)
                    .message(e.getMessage())
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .timestamp(LocalDateTime.now())
                    .data(null)
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
}

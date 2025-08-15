package com.example.VisaAndContractEmployee.service;

import com.example.VisaAndContractEmployee.dto.LoginResponsesDTO;
import com.example.VisaAndContractEmployee.exception.InvalidCredentialsException;
import com.example.VisaAndContractEmployee.model.UserEntity;
import com.example.VisaAndContractEmployee.model.enums.Role;
import com.example.VisaAndContractEmployee.respository.UserRepository;
import com.example.VisaAndContractEmployee.security.JwtTokenProvider;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.stream.Collectors;
import com.example.VisaAndContractEmployee.dto.ApiResponse;
import com.example.VisaAndContractEmployee.dto.RegisterRequest;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;


/**
 *
 * @author stl_sdd_phonesavanh
 */
@Service
public class AuthService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ApiResponse registerMember(RegisterRequest request) {
        LocalDateTime now = LocalDateTime.now();
        String username = Optional.ofNullable(request.getUsername()).orElse("").trim();
        String password = Optional.ofNullable(request.getPassword()).orElse("").trim();
        Set<String> rolesFromInput = request.getRoles();

        try {
            if (username.isBlank()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("Username is required")
                        .status(HttpStatus.BAD_REQUEST.value())
                        .timestamp(now)
                        .build();
            }

            if (password.isBlank() || password.length() < 6) {
                return ApiResponse.builder()
                        .success(false)
                        .message("Password must be at least 6 characters long and not blank")
                        .status(HttpStatus.BAD_REQUEST.value())
                        .timestamp(now)
                        .build();
            }


            if (rolesFromInput == null || rolesFromInput.isEmpty()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("At least one role is required")
                        .status(HttpStatus.BAD_REQUEST.value())
                        .timestamp(now)
                        .build();
            }

            if (!username.matches("^[a-zA-Z0-9_-]{3,20}$")) {
                return ApiResponse.builder()
                        .success(false)
                        .message("Username must be 3-20 characters long and can only contain letters, numbers, underscore, and hyphen")
                        .status(HttpStatus.BAD_REQUEST.value())
                        .timestamp(now)
                        .build();
            }

            if (userRepository.findByUsername(username).isPresent()) {
                return ApiResponse.builder()
                        .success(false)
                        .message("Username already exists")
                        .status(HttpStatus.CONFLICT.value())
                        .timestamp(now)
                        .build();
            }

            // Prepare UserEntity
            UserEntity user = new UserEntity();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));

            // Check current authenticated user roles for admin privilege
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            boolean isAdmin = auth != null && auth.getAuthorities().stream()
                    .anyMatch(ga -> ga.getAuthority().equals("ROLE_ADMIN"));

            Set<Role> normalizedRoles;

            try {
                normalizedRoles = rolesFromInput.stream()
                        .map(roleStr -> {
                            String roleName = roleStr.toUpperCase();
                            if (!roleName.startsWith("ROLE_")) {
                                roleName = "ROLE_" + roleName;
                            }
                            return Role.valueOf(roleName);
                        })
                        .collect(Collectors.toSet());
            } catch (IllegalArgumentException e) {
                return ApiResponse.builder()
                        .success(false)
                        .message("Invalid role specified: " + e.getMessage())
                        .status(HttpStatus.BAD_REQUEST.value())
                        .timestamp(now)
                        .build();
            }

            if (!isAdmin) {
                normalizedRoles = Set.of(Role.ROLE_USER);
            }

            user.setRoles(normalizedRoles);

            UserEntity savedUser = userRepository.save(user);

            return ApiResponse.builder()
                    .success(true)
                    .message("User registered successfully")
                    .status(HttpStatus.CREATED.value())
                    .timestamp(now)
                    .data(Map.of(
                            "username", savedUser.getUsername(),
                            "roles", savedUser.getRoles().stream()
                                    .map(role -> role.name().replace("ROLE_", ""))
                                    .collect(Collectors.toList())
                    ))
                    .build();

        } catch (Exception e) {
            return ApiResponse.builder()
                    .success(false)
                    .message("Registration failed: " + e.getMessage())
                    .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .timestamp(now)
                    .build();
        }
    }


    public LoginResponsesDTO login(String username, String password) {
        Optional<UserEntity> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            UserEntity user = userOptional.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                List<String> roles = user.getRoles().stream()
                        .map(role -> role.name().replace("ROLE_", ""))
                        .collect(Collectors.toList());

                String token = jwtTokenProvider.createToken(username, roles);
                String refreshToken = jwtTokenProvider.createRefreshToken(username);

                long issuedAt = Instant.now().toEpochMilli();
                String timezone = ZoneId.systemDefault().toString();

                LoginResponsesDTO.UserDTO userDTO = new LoginResponsesDTO.UserDTO(
                        user.getId(),
                        user.getUsername()
                );

                return new LoginResponsesDTO(
                        token,
                        refreshToken,
                        "Bearer",
                        1800,
                        issuedAt,
                        timezone,
                        userDTO,
                        roles
                );
            }
        }
        throw new InvalidCredentialsException("invalid username or password");
    }

}

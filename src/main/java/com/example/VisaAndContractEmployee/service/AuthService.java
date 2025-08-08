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
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.stream.Collectors;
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

    public void register(UserEntity user) {
        Optional<UserEntity> existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Username already exists!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(Set.of(Role.ROLE_USER));
        } else {
            Set<Role> normalizedRoles = user.getRoles().stream()
                    .map(role -> {
                        String name = role.name().toUpperCase();
                        if (!name.startsWith("ROLE_")) {
                            name = "ROLE_" + name;
                        }
                        return Role.valueOf(name);
                    })
                    .collect(Collectors.toSet());
            user.setRoles(normalizedRoles);
        }

        userRepository.save(user);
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

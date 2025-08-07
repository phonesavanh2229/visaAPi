package com.example.VisaAndContractEmployee.security;

import com.example.VisaAndContractEmployee.model.UserEntity;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
public class CustomUserDetails implements UserDetails  {

    private final UserEntity user;

    public CustomUserDetails(UserEntity user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .map(Enum::name) // convert Role enum to its String name
                .map(String::toUpperCase)
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;  // you can customize this if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;  // you can customize this if needed
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;  // you can customize this if needed
    }

    @Override
    public boolean isEnabled() {
        return true;  // you can customize this if needed
    }
}

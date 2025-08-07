package com.example.VisaAndContractEmployee.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;

/**
 *
 * @author stl_sdd_phonesavanh
 */
@Data
@Entity
@Table(name="user_roles")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String Staff_code;
    private String username;
    private String password;
    private String role;
    private String department;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
    private String phone;
    private Integer status;
}

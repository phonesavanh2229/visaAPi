 package com.example.VisaAndContractEmployee.model;

import jakarta.persistence.*;
import lombok.Data;
import com.example.VisaAndContractEmployee.model.enums.Role;
import java.util.Set;
import java.util.HashSet;
 /**
 *
 * @author stl_sdd_phonesavanh
 */
@Data
@Entity
@Table(name = "users")
public class UserEntity {

     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private long id;

     @Column(unique = true, nullable = false)
     private String username;

     @Column(nullable = false)
     private String password;

     @ElementCollection(fetch = FetchType.EAGER)
     @CollectionTable(name = "roles", joinColumns = @JoinColumn(name = "user_id"))
     @Enumerated(EnumType.STRING)
     private Set<Role> roles = new HashSet<>();
 }
 


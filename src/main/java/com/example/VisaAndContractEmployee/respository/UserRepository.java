package com.example.VisaAndContractEmployee.respository;

import com.example.VisaAndContractEmployee.model.UserEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author stl_sdd_phonesavanh
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByUsername(String username);

    Optional<UserEntity> findByUsername(String username);
}

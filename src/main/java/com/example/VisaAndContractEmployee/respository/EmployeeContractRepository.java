package com.example.VisaAndContractEmployee.respository;


import com.example.VisaAndContractEmployee.model.EmployeeContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author stl_sdd_phonesavanh
 */
@Repository
public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Integer> {
}

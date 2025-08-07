package com.example.VisaAndContractEmployee.service;

import com.example.VisaAndContractEmployee.model.EmployeeContract;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author stl_sdd_phonesavanh
 */
public interface UserService {

    EmployeeContract save(EmployeeContract user);
    EmployeeContract update(int id, EmployeeContract UpdateEmployeeName);
    Optional<EmployeeContract> findById(int id);
    List<EmployeeContract> findAll();
    boolean deleteEmployee(int id);
}

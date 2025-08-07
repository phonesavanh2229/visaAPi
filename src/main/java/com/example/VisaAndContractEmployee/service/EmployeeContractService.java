package com.example.VisaAndContractEmployee.service;

import com.example.VisaAndContractEmployee.model.EmployeeContract;
import com.example.VisaAndContractEmployee.respository.EmployeeContractRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeContractService implements UserService {

    private final EmployeeContractRepository employeeContractRepository;

    public EmployeeContractService(EmployeeContractRepository employeeContractRepository) {
        this.employeeContractRepository = employeeContractRepository;
    }

    @Override
    public EmployeeContract save(EmployeeContract contract) {
        return employeeContractRepository.save(contract);
    }

    @Override
    public List<EmployeeContract> findAll() {
        return employeeContractRepository.findAll();
    }

    @Override
    public Optional<EmployeeContract> findById(int id) {
        return employeeContractRepository.findById(id);
    }

    @Override
    public EmployeeContract update(int id, EmployeeContract updated) {
        return employeeContractRepository.findById(id).map(existing -> {
            existing.setEmployeeName(updated.getEmployeeName());
            existing.setDepartment(updated.getDepartment());
            existing.setPhone(updated.getPhone());
            existing.setStartDate(updated.getStartDate());
            existing.setEndDate(updated.getEndDate());
            existing.setDocumentPath(updated.getDocumentPath());
            existing.setStatus(updated.getStatus());
            return employeeContractRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }
    @Override
    public boolean deleteEmployee(int id) {
        if (employeeContractRepository.existsById(id)) {
            employeeContractRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

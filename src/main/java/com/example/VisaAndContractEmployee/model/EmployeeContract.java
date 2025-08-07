package com.example.VisaAndContractEmployee.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;
@Data
@Entity
@Table(name = "employee_contract")
public class EmployeeContract {
     
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "document_path", nullable = false)
    private String documentPath;

    @Column(name = "status", nullable = false)
    private Integer status = 0;

    public EmployeeContract() {}

    public EmployeeContract(String employeeName, String department, String phone, LocalDate startDate, LocalDate endDate, String documentPath, Integer status) {
        this.employeeName = employeeName;
        this.department = department;
        this.phone = phone;
        this.startDate = startDate;
        this.endDate = endDate;
        this.documentPath = documentPath;
        this.status = status;
    }

}

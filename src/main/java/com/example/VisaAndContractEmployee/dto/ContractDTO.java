package com.example.VisaAndContractEmployee.dto;

import com.example.VisaAndContractEmployee.model.EmployeeContract;
import lombok.Data;
@Data
public class ContractDTO {
    private int id;
    private String employeeName;
    private String department;
    private String phone;
    private String startDate;
    private String endDate;
    private String documentPath;
    private int status;
    private String statusLabel;

    public ContractDTO(EmployeeContract contract) {
        this.id = contract.getId();
        this.employeeName = contract.getEmployeeName();
        this.department = contract.getDepartment();
        this.phone = contract.getPhone();
        this.startDate = contract.getStartDate().toString();
        this.endDate = contract.getEndDate().toString();
        this.documentPath = contract.getDocumentPath();
        this.status = contract.getStatus();
        this.statusLabel = mapStatusLabel(contract.getStatus());
    }

    private String mapStatusLabel(int status) {
        return switch (status) {
            case 1 -> "Active";
            case 0 -> "Pending";
            case -1 -> "Expired";
            default -> "Unknown";
        };
    }


}

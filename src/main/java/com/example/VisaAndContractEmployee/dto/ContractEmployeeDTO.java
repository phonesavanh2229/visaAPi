
package com.example.VisaAndContractEmployee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author stl_sdd_phonesavanh
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractEmployeeDTO {
    private int id;
    private String employeeName;
    private String department;
    private String phone;
    private String startDate;
    private String endDate;
    private String documentPath;
    private int status;
    private String statusLabel;
}

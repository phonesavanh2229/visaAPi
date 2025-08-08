package com.example.VisaAndContractEmployee.controller;

import com.example.VisaAndContractEmployee.dto.ApiResponse;
import com.example.VisaAndContractEmployee.dto.ContractEmployeeDTO;
import com.example.VisaAndContractEmployee.model.EmployeeContract;
import com.example.VisaAndContractEmployee.ratelimiter.IpRateLimiter;
import com.example.VisaAndContractEmployee.service.EmployeeContractService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contracts")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class EmployeeContractController {

    private final EmployeeContractService service;
    private final IpRateLimiter rateLimiter = new IpRateLimiter(5, 60_000);

    public EmployeeContractController(EmployeeContractService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ContractEmployeeDTO>> getContractById(@PathVariable int id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().body(ApiResponse.<ContractEmployeeDTO>builder()
                    .success(false)
                    .message("Invalid contract ID")
                    .status(HttpStatus.BAD_REQUEST.value())
                    .timestamp(LocalDateTime.now())
                    .build());
        }

        Optional<EmployeeContract> optionalContract = service.findById(id);

        if (optionalContract.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.<ContractEmployeeDTO>builder()
                            .success(false)
                            .message("Contract not found")
                            .status(HttpStatus.NOT_FOUND.value())
                            .timestamp(LocalDateTime.now())
                            .build());
        }

        EmployeeContract contract = optionalContract.get();
        ContractEmployeeDTO dto = mapToDTO(contract);

        return ResponseEntity.ok(ApiResponse.<ContractEmployeeDTO>builder()
                .success(true)
                .message("Contract retrieved successfully")
                .status(HttpStatus.OK.value())
                .data(dto)
                .timestamp(LocalDateTime.now())
                .build());
    }

    private ContractEmployeeDTO mapToDTO(EmployeeContract contract) {
        ContractEmployeeDTO dto = new ContractEmployeeDTO();
        dto.setId(contract.getId());
        dto.setEmployeeName(contract.getEmployeeName());
        dto.setDepartment(contract.getDepartment());
        dto.setPhone(contract.getPhone());
        dto.setStartDate(contract.getStartDate() != null ? contract.getStartDate().toString() : null);
        dto.setEndDate(contract.getEndDate() != null ? contract.getEndDate().toString() : null);
        dto.setDocumentPath(contract.getDocumentPath());
        dto.setStatus(contract.getStatus());
        dto.setStatusLabel(contract.getStatus() != null && contract.getStatus() == 1 ? "Active" : "Inactive");
        return dto;
    }


    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ContractEmployeeDTO>>> getAllContracts() {

        List<ContractEmployeeDTO> dtos = service.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        dtos.forEach(dto -> {
            dto.setStatusLabel(dto.getStatus() == 1 ? "Active" : "Inactive");
        });

        ApiResponse<List<ContractEmployeeDTO>> response =  ApiResponse.<List<ContractEmployeeDTO>>builder()
                .success(true)
                .message("Successfully fetched contract list")
                .status(200)
                .data(dtos)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeContract>> addContract(@RequestBody EmployeeContract contract) {
        contract.setId(0);
        EmployeeContract saved = service.save(contract);

        ApiResponse<EmployeeContract> response = ApiResponse.<EmployeeContract>builder()
                .success(true)
                .message("Contract created successfully")
                .status(201)
                .timestamp(LocalDateTime.now())
                .data(saved)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeContract>> updateContract(
            @PathVariable int id,
            @RequestBody EmployeeContract contract) {

        EmployeeContract updatedContract = service.update(id, contract);
        if (updatedContract == null) {
            return ResponseEntity.notFound().build();
        }

        ApiResponse<EmployeeContract> response = ApiResponse.<EmployeeContract>builder()
                .success(true)
                .status(200)
                .message("Contract updated successfully")
                .timestamp(LocalDateTime.now())
                .data(updatedContract)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeContract>> deleteContract(@PathVariable int id) {

        Optional<EmployeeContract> contractOpt = service.findById(id);
        if(contractOpt.isEmpty()){
            ApiResponse<EmployeeContract> response = ApiResponse.<EmployeeContract>builder()
                    .success(false)
                    .status(404)
                    .message("Contract with ID " + id + " not found")
                    .timestamp(LocalDateTime.now())
                    .data(null)
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        boolean deleted = service.deleteEmployee(id);
        if (!deleted) {
            ApiResponse<EmployeeContract> response = ApiResponse.<EmployeeContract>builder()
                    .success(false)
                    .status(500)
                    .message("Failed to delete contract with ID " + id)
                    .timestamp(LocalDateTime.now())
                    .data(null)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
        ApiResponse<EmployeeContract> response = ApiResponse.<EmployeeContract>builder()
                .success(true)
                .status(200)
                .message("Contract deleted successfully")
                .timestamp(LocalDateTime.now())
                .data(contractOpt.get())
                .build();

        return ResponseEntity.ok(response);
    }

    private ContractEmployeeDTO toDTO(EmployeeContract contract) {
        return new ContractEmployeeDTO(
                contract.getId(),
                contract.getEmployeeName(),
                contract.getDepartment(),
                contract.getPhone(),
                contract.getStartDate().toString(),
                contract.getEndDate().toString(),
                contract.getDocumentPath(),
                contract.getStatus(),
                null
        );
    }
}

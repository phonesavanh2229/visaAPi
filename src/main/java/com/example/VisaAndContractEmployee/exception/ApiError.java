//package com.example.VisaAndContractEmployee.exception;
//
//import java.time.LocalDateTime;
//import lombok.Data;
//import org.springframework.http.HttpStatus;
//
//@Data
//public class ApiError {
//
//    private LocalDateTime timestamp;
//    private int status;
//    private String error;
//    private String message;
//    private String path;
//
//    public ApiError(HttpStatus status, String message, String path) {
//        this.timestamp = LocalDateTime.now();
//        this.status = status.value();
//        this.error = status.getReasonPhrase();
//        this.message = message;
//        this.path = path;
//    }
//}

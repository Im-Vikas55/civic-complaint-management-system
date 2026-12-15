package com.civicsystem.civiccomplaintbackend.dto;

import lombok.Data;

@Data
public class CreateOfficerRequest {
    private String name;
    private String email;
    private String password;
    private String phone;
    private Long departmentId;
}
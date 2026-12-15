package com.civicsystem.civiccomplaintbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OfficerResponse {
    private Long id;
    private String name;
    private String email;
    private String departmentName;
}

package com.civicsystem.civiccomplaintbackend.dto;

import lombok.Data;

@Data
public class UpdateStatusRequest {
    private String status;
    private String note;
}

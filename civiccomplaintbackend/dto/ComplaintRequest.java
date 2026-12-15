package com.civicsystem.civiccomplaintbackend.dto;

import lombok.Data;

@Data
public class ComplaintRequest {
    private String title;
    private String description;
    private Long departmentId;
    private Double latitude;
    private Double longitude;
    private String photoUrl;
}

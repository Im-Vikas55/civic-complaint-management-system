package com.civicsystem.civiccomplaintbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class ComplaintDetailResponse {
    private Long id;
    private String title;
    private String description;
    private String departmentName;
    private String status;
    private Double latitude;
    private Double longitude;
    private String photoUrl;
    private LocalDateTime createdAt;
    private List<StatusHistoryResponse> timeline;
}
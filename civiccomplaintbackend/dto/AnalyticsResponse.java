package com.civicsystem.civiccomplaintbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Map;

@Data
@AllArgsConstructor
public class AnalyticsResponse {
    private long totalComplaints;
    private Map<String, Long> countByStatus;
    private Map<String, Long> countByDepartment;
}
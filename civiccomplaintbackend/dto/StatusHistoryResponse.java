package com.civicsystem.civiccomplaintbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class StatusHistoryResponse {
    private String status;
    private String updatedByName;
    private String note;
    private LocalDateTime updatedAt;
}

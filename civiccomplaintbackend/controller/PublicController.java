package com.civicsystem.civiccomplaintbackend.controller;

import com.civicsystem.civiccomplaintbackend.dto.ComplaintDetailResponse;
import com.civicsystem.civiccomplaintbackend.dto.StatusHistoryResponse;
import com.civicsystem.civiccomplaintbackend.entity.Complaint;
import com.civicsystem.civiccomplaintbackend.repository.ComplaintRepository;
import com.civicsystem.civiccomplaintbackend.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final ComplaintRepository complaintRepository;
    private final StatusHistoryRepository statusHistoryRepository;

    @GetMapping("/track")
    public ResponseEntity<?> trackComplaint(@RequestParam Long complaintId, @RequestParam String phone) {
        return complaintRepository.findById(complaintId)
                .map(complaint -> {
                    if (!complaint.getCitizen().getPhone().equals(phone)) {
                        return ResponseEntity.status(403).body("Phone number does not match our records for this complaint");
                    }

                    List<StatusHistoryResponse> timeline = statusHistoryRepository
                            .findByComplaintOrderByUpdatedAtAsc(complaint).stream()
                            .map(h -> new StatusHistoryResponse(
                                    h.getStatus().name(),
                                    h.getUpdatedBy().getName(),
                                    h.getNote(),
                                    h.getUpdatedAt()
                            ))
                            .toList();

                    ComplaintDetailResponse response = new ComplaintDetailResponse(
                            complaint.getId(),
                            complaint.getTitle(),
                            complaint.getDescription(),
                            complaint.getDepartment().getName(),
                            complaint.getStatus().name(),
                            complaint.getLatitude(),
                            complaint.getLongitude(),
                            complaint.getPhotoUrl(),
                            complaint.getCreatedAt(),
                            timeline
                    );

                    return (ResponseEntity<?>) ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.status(404).body("Complaint not found"));
    }
}
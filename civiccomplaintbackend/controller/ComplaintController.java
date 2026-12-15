package com.civicsystem.civiccomplaintbackend.controller;

import com.civicsystem.civiccomplaintbackend.dto.ComplaintRequest;
import com.civicsystem.civiccomplaintbackend.dto.ComplaintResponse;
import com.civicsystem.civiccomplaintbackend.entity.Complaint;
import com.civicsystem.civiccomplaintbackend.entity.Department;
import com.civicsystem.civiccomplaintbackend.entity.StatusHistory;
import com.civicsystem.civiccomplaintbackend.entity.User;
import com.civicsystem.civiccomplaintbackend.repository.ComplaintRepository;
import com.civicsystem.civiccomplaintbackend.repository.DepartmentRepository;
import com.civicsystem.civiccomplaintbackend.repository.StatusHistoryRepository;
import com.civicsystem.civiccomplaintbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.civicsystem.civiccomplaintbackend.dto.ComplaintDetailResponse;
import com.civicsystem.civiccomplaintbackend.dto.StatusHistoryResponse;
import com.civicsystem.civiccomplaintbackend.dto.AssignComplaintRequest;
import com.civicsystem.civiccomplaintbackend.dto.UpdateStatusRequest;
import com.civicsystem.civiccomplaintbackend.dto.FeedbackRequest;
import com.civicsystem.civiccomplaintbackend.dto.AnalyticsResponse;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintRepository complaintRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final StatusHistoryRepository statusHistoryRepository;


    @PostMapping
    public ResponseEntity<?> submitComplaint(@RequestBody ComplaintRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User citizen = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        Complaint complaint = new Complaint();
        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setCitizen(citizen);
        complaint.setDepartment(department);
        complaint.setLatitude(request.getLatitude());
        complaint.setLongitude(request.getLongitude());
        complaint.setPhotoUrl(request.getPhotoUrl());
        complaint.setStatus(Complaint.Status.PENDING);

        complaintRepository.save(complaint);

        StatusHistory history = new StatusHistory();
        history.setComplaint(complaint);
        history.setStatus(Complaint.Status.PENDING);
        history.setUpdatedBy(citizen);
        history.setNote("Complaint submitted");
        statusHistoryRepository.save(history);

        ComplaintResponse response = new ComplaintResponse(
                complaint.getId(),
                complaint.getTitle(),
                complaint.getDescription(),
                department.getName(),
                complaint.getStatus().name(),
                complaint.getLatitude(),
                complaint.getLongitude(),
                complaint.getPhotoUrl(),
                complaint.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }
    @GetMapping("/my")
    public List<ComplaintResponse> getMyComplaints() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User citizen = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return complaintRepository.findByCitizen(citizen).stream()
                .map(c -> new ComplaintResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getDescription(),
                        c.getDepartment().getName(),
                        c.getStatus().name(),
                        c.getLatitude(),
                        c.getLongitude(),
                        c.getPhotoUrl(),
                        c.getCreatedAt()
                ))
                .toList();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getComplaintDetail(@PathVariable Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        boolean isOwner = complaint.getCitizen().getId().equals(currentUser.getId());
        boolean isAssignedOfficer = complaint.getAssignedOfficer() != null
                && complaint.getAssignedOfficer().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;

        if (!isOwner && !isAssignedOfficer && !isAdmin) {
            return ResponseEntity.status(403).body("You are not authorized to view this complaint");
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

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}/assign")
    public ResponseEntity<?> assignComplaint(@PathVariable Long id, @RequestBody AssignComplaintRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        User officer = userRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        if (officer.getRole() != User.Role.OFFICER) {
            return ResponseEntity.badRequest().body("Selected user is not an officer");
        }

        complaint.setAssignedOfficer(officer);
        complaint.setStatus(Complaint.Status.ASSIGNED);
        complaintRepository.save(complaint);

        StatusHistory history = new StatusHistory();
        history.setComplaint(complaint);
        history.setStatus(Complaint.Status.ASSIGNED);
        history.setUpdatedBy(admin);
        history.setNote("Assigned to officer: " + officer.getName());
        statusHistoryRepository.save(history);

        return ResponseEntity.ok("Complaint assigned successfully to " + officer.getName());
    }
    @GetMapping("/assigned")
    public List<ComplaintResponse> getAssignedComplaints() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User officer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return complaintRepository.findByAssignedOfficer(officer).stream()
                .map(c -> new ComplaintResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getDescription(),
                        c.getDepartment().getName(),
                        c.getStatus().name(),
                        c.getLatitude(),
                        c.getLongitude(),
                        c.getPhotoUrl(),
                        c.getCreatedAt()
                ))
                .toList();
    }
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User officer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (complaint.getAssignedOfficer() == null || !complaint.getAssignedOfficer().getId().equals(officer.getId())) {
            return ResponseEntity.status(403).body("You are not assigned to this complaint");
        }

        Complaint.Status newStatus;
        try {
            newStatus = Complaint.Status.valueOf(request.getStatus());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status value");
        }

        complaint.setStatus(newStatus);
        complaintRepository.save(complaint);

        StatusHistory history = new StatusHistory();
        history.setComplaint(complaint);
        history.setStatus(newStatus);
        history.setUpdatedBy(officer);
        history.setNote(request.getNote());
        statusHistoryRepository.save(history);

        return ResponseEntity.ok("Status updated to " + newStatus);
    }
    @PostMapping("/{id}/feedback")
    public ResponseEntity<?> submitFeedback(@PathVariable Long id, @RequestBody FeedbackRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User citizen = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!complaint.getCitizen().getId().equals(citizen.getId())) {
            return ResponseEntity.status(403).body("You can only give feedback on your own complaints");
        }

        if (complaint.getStatus() != Complaint.Status.RESOLVED) {
            return ResponseEntity.badRequest().body("Feedback can only be given on resolved complaints");
        }

        complaint.setRating(request.getRating());
        complaint.setFeedbackComment(request.getComment());
        complaint.setStatus(Complaint.Status.CLOSED);
        complaintRepository.save(complaint);

        StatusHistory history = new StatusHistory();
        history.setComplaint(complaint);
        history.setStatus(Complaint.Status.CLOSED);
        history.setUpdatedBy(citizen);
        history.setNote("Citizen feedback: " + request.getRating() + "/5 - " + request.getComment());
        statusHistoryRepository.save(history);

        return ResponseEntity.ok("Feedback submitted, complaint closed");
    }
    @GetMapping("/analytics")
    public AnalyticsResponse getAnalytics() {
        List<Complaint> allComplaints = complaintRepository.findAll();

        long total = allComplaints.size();

        Map<String, Long> byStatus = allComplaints.stream()
                .collect(Collectors.groupingBy(c -> c.getStatus().name(), Collectors.counting()));

        Map<String, Long> byDepartment = allComplaints.stream()
                .collect(Collectors.groupingBy(c -> c.getDepartment().getName(), Collectors.counting()));

        return new AnalyticsResponse(total, byStatus, byDepartment);
    }
    @GetMapping
    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(c -> new ComplaintResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getDescription(),
                        c.getDepartment().getName(),
                        c.getStatus().name(),
                        c.getLatitude(),
                        c.getLongitude(),
                        c.getPhotoUrl(),
                        c.getCreatedAt()
                ))
                .toList();
    }
}
package com.civicsystem.civiccomplaintbackend.controller;

import com.civicsystem.civiccomplaintbackend.dto.CreateOfficerRequest;
import com.civicsystem.civiccomplaintbackend.entity.Department;
import com.civicsystem.civiccomplaintbackend.entity.User;
import com.civicsystem.civiccomplaintbackend.repository.DepartmentRepository;
import com.civicsystem.civiccomplaintbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.civicsystem.civiccomplaintbackend.dto.OfficerResponse;
import java.util.List;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/officers")
    public ResponseEntity<?> createOfficer(@RequestBody CreateOfficerRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already in use");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        User officer = new User();
        officer.setName(request.getName());
        officer.setEmail(request.getEmail());
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setPhone(request.getPhone());
        officer.setRole(User.Role.OFFICER);
        officer.setDepartment(department);

        userRepository.save(officer);

        return ResponseEntity.ok("Officer created successfully with ID: " + officer.getId());
    }
    @GetMapping("/officers")
    public List<OfficerResponse> getAllOfficers() {
        return userRepository.findByRole(User.Role.OFFICER).stream()
                .map(o -> new OfficerResponse(
                        o.getId(),
                        o.getName(),
                        o.getEmail(),
                        o.getDepartment() != null ? o.getDepartment().getName() : null
                ))
                .toList();
    }
}
package com.civicsystem.civiccomplaintbackend.config;

import com.civicsystem.civiccomplaintbackend.entity.Department;
import com.civicsystem.civiccomplaintbackend.entity.User;
import com.civicsystem.civiccomplaintbackend.repository.DepartmentRepository;
import com.civicsystem.civiccomplaintbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (departmentRepository.count() == 0) {
            List<Department> departments = List.of(
                    createDept("Water", "Water supply, leaks, and pipeline issues"),
                    createDept("Electricity", "Power outages and electrical faults"),
                    createDept("Roads", "Potholes, road damage, and construction issues"),
                    createDept("Sanitation", "Garbage collection and cleanliness"),
                    createDept("Street Lighting", "Broken or non-functional street lights")
            );
            departmentRepository.saveAll(departments);
            System.out.println("Seeded 5 departments.");
        }

        if (userRepository.findByEmail("admin@civic.com").isEmpty()) {
            User admin = new User();
            admin.setName("System Admin");
            admin.setEmail("admin@civic.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("9999999999");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Seeded default admin account.");
        }
    }

    private Department createDept(String name, String description) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(description);
        return d;
    }
}
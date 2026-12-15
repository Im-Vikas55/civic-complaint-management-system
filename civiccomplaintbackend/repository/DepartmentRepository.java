package com.civicsystem.civiccomplaintbackend.repository;

import com.civicsystem.civiccomplaintbackend.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
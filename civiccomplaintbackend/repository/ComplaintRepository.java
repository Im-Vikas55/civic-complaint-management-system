package com.civicsystem.civiccomplaintbackend.repository;

import com.civicsystem.civiccomplaintbackend.entity.Complaint;
import com.civicsystem.civiccomplaintbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByCitizen(User citizen);
    List<Complaint> findByAssignedOfficer(User officer);
}
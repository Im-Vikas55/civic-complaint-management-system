package com.civicsystem.civiccomplaintbackend.repository;

import com.civicsystem.civiccomplaintbackend.entity.Complaint;
import com.civicsystem.civiccomplaintbackend.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByComplaintOrderByUpdatedAtAsc(Complaint complaint);
}
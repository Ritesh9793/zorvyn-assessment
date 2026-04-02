package com.zorvyn.assignment.repository;

import com.zorvyn.assignment.entity.FinanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface FinanceRecordRepository extends JpaRepository<FinanceRecord, Long>, JpaSpecificationExecutor<FinanceRecord> {
    List<FinanceRecord> findTop5ByOrderByRecordDateDescCreatedAtDesc();
}

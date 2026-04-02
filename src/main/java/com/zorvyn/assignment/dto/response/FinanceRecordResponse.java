package com.zorvyn.assignment.dto.response;

import com.zorvyn.assignment.enums.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record FinanceRecordResponse(
        Long id,
        BigDecimal amount,
        RecordType type,
        String category,
        LocalDate recordDate,
        String notes,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

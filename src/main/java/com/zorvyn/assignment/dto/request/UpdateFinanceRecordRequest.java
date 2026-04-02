package com.zorvyn.assignment.dto.request;

import com.zorvyn.assignment.enums.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateFinanceRecordRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull RecordType type,
        @NotBlank @Size(max = 50) String category,
        @NotNull LocalDate recordDate,
        @Size(max = 500) String notes
) {
}

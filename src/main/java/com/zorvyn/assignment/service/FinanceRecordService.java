package com.zorvyn.assignment.service;

import com.zorvyn.assignment.dto.request.CreateFinanceRecordRequest;
import com.zorvyn.assignment.dto.request.UpdateFinanceRecordRequest;
import com.zorvyn.assignment.dto.response.FinanceRecordResponse;
import com.zorvyn.assignment.dto.response.PageResponse;
import com.zorvyn.assignment.entity.AppUser;
import com.zorvyn.assignment.entity.FinanceRecord;
import com.zorvyn.assignment.enums.RecordType;
import com.zorvyn.assignment.exception.ResourceNotFoundException;
import com.zorvyn.assignment.repository.FinanceRecordRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FinanceRecordService {

    private final FinanceRecordRepository financeRecordRepository;
    private final UserService userService;

    public FinanceRecordService(FinanceRecordRepository financeRecordRepository, UserService userService) {
        this.financeRecordRepository = financeRecordRepository;
        this.userService = userService;
    }

    public FinanceRecordResponse createRecord(CreateFinanceRecordRequest request, String username) {
        AppUser user = userService.getEntityByUsername(username);

        FinanceRecord record = new FinanceRecord();
        apply(record, request.amount(), request.type(), request.category(), request.recordDate(), request.notes());
        record.setCreatedBy(user);

        return toResponse(financeRecordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public PageResponse<FinanceRecordResponse> getRecords(LocalDate startDate, LocalDate endDate, String category, RecordType type, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index cannot be negative");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        Page<FinanceRecord> result = financeRecordRepository.findAll(
                buildSpecification(startDate, endDate, category, type),
                PageRequest.of(page, size)
        );
        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Transactional(readOnly = true)
    public FinanceRecordResponse getRecordById(Long id) {
        return toResponse(getEntityById(id));
    }

    public FinanceRecordResponse updateRecord(Long id, UpdateFinanceRecordRequest request) {
        FinanceRecord record = getEntityById(id);
        apply(record, request.amount(), request.type(), request.category(), request.recordDate(), request.notes());
        return toResponse(financeRecordRepository.saveAndFlush(record));
    }

    public void deleteRecord(Long id) {
        financeRecordRepository.delete(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<FinanceRecord> getAllEntities() {
        return financeRecordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FinanceRecord> getRecentEntities() {
        return financeRecordRepository.findTop5ByOrderByRecordDateDescCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public FinanceRecord getEntityById(Long id) {
        return financeRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Finance record not found with id: " + id));
    }

    public FinanceRecordResponse toResponse(FinanceRecord record) {
        return new FinanceRecordResponse(
                record.getId(),
                record.getAmount(),
                record.getType(),
                record.getCategory(),
                record.getRecordDate(),
                record.getNotes(),
                record.getCreatedBy().getUsername(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    private void apply(FinanceRecord record, BigDecimal amount, RecordType type, String category, LocalDate recordDate, String notes) {
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category.trim());
        record.setRecordDate(recordDate);
        record.setNotes(notes == null || notes.isBlank() ? null : notes.trim());
    }

    private Specification<FinanceRecord> buildSpecification(LocalDate startDate, LocalDate endDate, String category, RecordType type) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("recordDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("recordDate"), endDate));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }
            query.orderBy(criteriaBuilder.desc(root.get("recordDate")), criteriaBuilder.desc(root.get("createdAt")));
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}

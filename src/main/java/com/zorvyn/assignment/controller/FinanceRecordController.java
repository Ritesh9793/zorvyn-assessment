package com.zorvyn.assignment.controller;

import com.zorvyn.assignment.dto.request.CreateFinanceRecordRequest;
import com.zorvyn.assignment.dto.request.UpdateFinanceRecordRequest;
import com.zorvyn.assignment.dto.response.FinanceRecordResponse;
import com.zorvyn.assignment.dto.response.PageResponse;
import com.zorvyn.assignment.enums.RecordType;
import com.zorvyn.assignment.service.FinanceRecordService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
@RestController
@RequestMapping("/api/records")
public class FinanceRecordController {

    private static final Logger log = LoggerFactory.getLogger(FinanceRecordController.class);

    private final FinanceRecordService financeRecordService;

    public FinanceRecordController(FinanceRecordService financeRecordService) {
        this.financeRecordService = financeRecordService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FinanceRecordResponse createRecord(@Valid @RequestBody CreateFinanceRecordRequest request, Authentication authentication) {
        log.info("Creating finance record by user={} category={} type={} amount={}",
                authentication.getName(), request.category(), request.type(), request.amount());
        return financeRecordService.createRecord(request, authentication.getName());
    }

    @GetMapping
    public PageResponse<FinanceRecordResponse> getRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) RecordType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Listing finance records startDate={} endDate={} category={} type={} page={} size={}",
                startDate, endDate, category, type, page, size);
        return financeRecordService.getRecords(startDate, endDate, category, type, page, size);
    }

    @GetMapping("/{id}")
    public FinanceRecordResponse getRecord(@PathVariable Long id) {
        log.info("Fetching finance record id={}", id);
        return financeRecordService.getRecordById(id);
    }

    @PutMapping("/{id}")
    public FinanceRecordResponse updateRecord(@PathVariable Long id, @Valid @RequestBody UpdateFinanceRecordRequest request) {
        log.info("Updating finance record id={} category={} type={} amount={}",
                id, request.category(), request.type(), request.amount());
        return financeRecordService.updateRecord(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(@PathVariable Long id) {
        log.info("Deleting finance record id={}", id);
        financeRecordService.deleteRecord(id);
    }
}

package com.zorvyn.assignment.service;

import com.zorvyn.assignment.dto.response.CategoryTotalResponse;
import com.zorvyn.assignment.dto.response.DashboardSummaryResponse;
import com.zorvyn.assignment.dto.response.TrendPointResponse;
import com.zorvyn.assignment.entity.FinanceRecord;
import com.zorvyn.assignment.enums.RecordType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final FinanceRecordService financeRecordService;

    public DashboardService(FinanceRecordService financeRecordService) {
        this.financeRecordService = financeRecordService;
    }

    public DashboardSummaryResponse getSummary() {
        List<FinanceRecord> records = financeRecordService.getAllEntities();
        BigDecimal totalIncome = sumByType(records, RecordType.INCOME);
        BigDecimal totalExpenses = sumByType(records, RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        return new DashboardSummaryResponse(
                totalIncome,
                totalExpenses,
                netBalance,
                buildCategoryTotals(records),
                financeRecordService.getRecentEntities().stream().map(financeRecordService::toResponse).toList(),
                buildMonthlyTrends(records)
        );
    }

    private BigDecimal sumByType(List<FinanceRecord> records, RecordType type) {
        return records.stream()
                .filter(record -> record.getType() == type)
                .map(FinanceRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<CategoryTotalResponse> buildCategoryTotals(List<FinanceRecord> records) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (FinanceRecord record : records) {
            totals.merge(record.getCategory(), record.getAmount(), BigDecimal::add);
        }

        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder()))
                .map(entry -> new CategoryTotalResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<TrendPointResponse> buildMonthlyTrends(List<FinanceRecord> records) {
        Map<YearMonth, BigDecimal> incomeByMonth = new LinkedHashMap<>();
        Map<YearMonth, BigDecimal> expenseByMonth = new LinkedHashMap<>();

        records.stream()
                .sorted(Comparator.comparing(FinanceRecord::getRecordDate))
                .forEach(record -> {
                    YearMonth month = YearMonth.from(record.getRecordDate());
                    if (record.getType() == RecordType.INCOME) {
                        incomeByMonth.merge(month, record.getAmount(), BigDecimal::add);
                    } else {
                        expenseByMonth.merge(month, record.getAmount(), BigDecimal::add);
                    }
                });

        return records.stream()
                .map(record -> YearMonth.from(record.getRecordDate()))
                .distinct()
                .sorted()
                .map(month -> {
                    BigDecimal income = incomeByMonth.getOrDefault(month, BigDecimal.ZERO);
                    BigDecimal expense = expenseByMonth.getOrDefault(month, BigDecimal.ZERO);
                    return new TrendPointResponse(month.toString(), income, expense, income.subtract(expense));
                })
                .toList();
    }
}

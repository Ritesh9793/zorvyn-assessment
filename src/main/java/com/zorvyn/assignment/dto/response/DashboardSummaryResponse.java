package com.zorvyn.assignment.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netBalance,
        List<CategoryTotalResponse> categoryTotals,
        List<FinanceRecordResponse> recentActivity,
        List<TrendPointResponse> monthlyTrends
) {
}

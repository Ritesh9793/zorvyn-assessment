package com.zorvyn.assignment.dto.response;

import java.math.BigDecimal;

public record TrendPointResponse(
        String period,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal net
) {
}

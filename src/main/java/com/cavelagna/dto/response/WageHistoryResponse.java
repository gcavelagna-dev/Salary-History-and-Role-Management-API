package com.cavelagna.dto.response;

import com.cavelagna.entity.WageHistory;

import java.math.BigDecimal;
import java.time.Instant;

public record WageHistoryResponse(
        Long id,
        Long userId,
        BigDecimal previousWage,
        BigDecimal newWage,
        BigDecimal increasePercentage,
        String reason,
        String appliedBy,
        Instant appliedAt
) {
    public static WageHistoryResponse from(WageHistory history) {
        if (history == null) {
            return null;
        }
        return new WageHistoryResponse(
                history.getId(),
                history.getUser().getId(),
                history.getPreviousWage(),
                history.getNewWage(),
                history.getIncreasePercentage(),
                history.getReason(),
                history.getAppliedBy(),
                history.getAppliedAt()
        );
    }
}

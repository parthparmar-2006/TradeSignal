package com.project.tradesignal.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.tradesignal.domain.AlertCondition;
import com.project.tradesignal.domain.AlertStatus;

public record MarketAlertResponse(
		Long id,
		String symbol,
		BigDecimal targetPrice,
		AlertCondition condition,
		AlertStatus status,
		LocalDateTime createdAt
) {
}

package com.project.tradesignal.dto;

import java.math.BigDecimal;

import com.project.tradesignal.domain.AlertCondition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MarketAlertRequest(
		@NotBlank String symbol,
		@NotNull @Positive BigDecimal targetPrice,
		@NotNull AlertCondition condition
) {
}

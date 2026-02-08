package com.project.tradesignal.integration;

import java.math.BigDecimal;

public record BinancePriceResponse(String symbol, BigDecimal price) {
}

package com.project.tradesignal.integration;

import java.math.BigDecimal;

public interface PriceProvider {

	BigDecimal getPrice(String symbol);
}

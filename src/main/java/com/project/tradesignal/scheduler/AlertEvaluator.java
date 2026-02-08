package com.project.tradesignal.scheduler;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.project.tradesignal.domain.AlertCondition;
import com.project.tradesignal.domain.AlertStatus;
import com.project.tradesignal.domain.MarketAlert;
import com.project.tradesignal.integration.PriceProvider;
import com.project.tradesignal.repository.MarketAlertRepository;

@Component
public class AlertEvaluator {

	private static final Logger logger = LoggerFactory.getLogger(AlertEvaluator.class);

	private final MarketAlertRepository repository;
	private final PriceProvider priceProvider;

	public AlertEvaluator(MarketAlertRepository repository, PriceProvider priceProvider) {
		this.repository = repository;
		this.priceProvider = priceProvider;
	}

	@Scheduled(fixedDelayString = "${tradesignal.scheduler.fixed-delay-ms:10000}")
	@Transactional
	public void evaluateAlerts() {
		List<MarketAlert> createdAlerts = repository.findByStatus(AlertStatus.CREATED);
		if (createdAlerts.isEmpty()) {
			return;
		}

		Map<String, List<MarketAlert>> alertsBySymbol = createdAlerts.stream()
				.collect(Collectors.groupingBy(MarketAlert::getSymbol));

		for (Map.Entry<String, List<MarketAlert>> entry : alertsBySymbol.entrySet()) {
			String symbol = entry.getKey();
			BigDecimal currentPrice;
			try {
				currentPrice = priceProvider.getPrice(symbol);
			} catch (RuntimeException ex) {
				logger.warn("Failed to fetch price for symbol {}", symbol, ex);
				continue;
			}

			List<MarketAlert> triggered = entry.getValue().stream()
					.filter(alert -> isTriggered(alert, currentPrice))
					.peek(alert -> alert.setStatus(AlertStatus.TRIGGERED))
					.toList();

			if (!triggered.isEmpty()) {
				repository.saveAll(triggered);
			}
		}
	}

	private boolean isTriggered(MarketAlert alert, BigDecimal currentPrice) {
		if (alert.getCondition() == AlertCondition.GREATER_THAN) {
			return currentPrice.compareTo(alert.getTargetPrice()) > 0;
		}
		return currentPrice.compareTo(alert.getTargetPrice()) < 0;
	}
}

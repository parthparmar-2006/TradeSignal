package com.project.tradesignal.integration;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BinancePriceProvider implements PriceProvider {

	private final RestClient restClient;
	private final String pricePath;

	public BinancePriceProvider(RestClient restClient,
			@Value("${tradesignal.crypto.binance.price-path:/api/v3/ticker/price}") String pricePath) {
		this.restClient = restClient;
		this.pricePath = pricePath;
	}

	@Override
	public BigDecimal getPrice(String symbol) {
		BinancePriceResponse response = restClient.get()
				.uri(uriBuilder -> uriBuilder.path(pricePath)
						.queryParam("symbol", symbol)
						.build())
				.retrieve()
				.body(BinancePriceResponse.class);
		if (response == null || response.price() == null) {
			throw new IllegalStateException("No price available for symbol: " + symbol);
		}
		return response.price();
	}
}

package com.project.tradesignal.api;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.tradesignal.domain.AlertStatus;
import com.project.tradesignal.dto.MarketAlertRequest;
import com.project.tradesignal.dto.MarketAlertResponse;
import com.project.tradesignal.service.MarketAlertService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/alerts")
public class MarketAlertController {

	private final MarketAlertService service;

	public MarketAlertController(MarketAlertService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MarketAlertResponse createAlert(@Valid @RequestBody MarketAlertRequest request) {
		return service.createAlert(request);
	}

	@GetMapping
	public Page<MarketAlertResponse> getAlerts(@RequestParam Optional<AlertStatus> status, Pageable pageable) {
		return service.getAlerts(status, pageable);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cancelAlert(@PathVariable Long id) {
		service.cancelAlert(id);
	}
}

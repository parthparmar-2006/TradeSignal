package com.project.tradesignal.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.tradesignal.domain.AlertStatus;
import com.project.tradesignal.domain.MarketAlert;
import com.project.tradesignal.dto.MarketAlertRequest;
import com.project.tradesignal.dto.MarketAlertResponse;
import com.project.tradesignal.exception.ResourceNotFoundException;
import com.project.tradesignal.mapper.MarketAlertMapper;
import com.project.tradesignal.repository.MarketAlertRepository;

@Service
public class MarketAlertService {

	private final MarketAlertRepository repository;
	private final MarketAlertMapper mapper;

	public MarketAlertService(MarketAlertRepository repository, MarketAlertMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Transactional
	public MarketAlertResponse createAlert(MarketAlertRequest request) {
		MarketAlert alert = mapper.toEntity(request);
		alert.setStatus(AlertStatus.CREATED);
		alert.setCreatedAt(LocalDateTime.now());
		MarketAlert saved = repository.save(alert);
		return mapper.toResponse(saved);
	}

	@Transactional(readOnly = true)
	public Page<MarketAlertResponse> getAlerts(Optional<AlertStatus> status, Pageable pageable) {
		Page<MarketAlert> alerts = status.map(alertStatus -> repository.findByStatus(alertStatus, pageable))
				.orElseGet(() -> repository.findAll(pageable));
		return alerts.map(mapper::toResponse);
	}

	@Transactional
	public void cancelAlert(Long id) {
		MarketAlert alert = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));
		if (alert.getStatus() != AlertStatus.CANCELLED) {
			alert.setStatus(AlertStatus.CANCELLED);
			repository.save(alert);
		}
	}
}

package com.project.tradesignal.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.tradesignal.domain.AlertStatus;
import com.project.tradesignal.domain.MarketAlert;

public interface MarketAlertRepository extends JpaRepository<MarketAlert, Long> {

	List<MarketAlert> findByStatus(AlertStatus status);

	Page<MarketAlert> findByStatus(AlertStatus status, Pageable pageable);
}

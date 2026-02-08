package com.project.tradesignal.mapper;

import org.mapstruct.Mapper;

import com.project.tradesignal.domain.MarketAlert;
import com.project.tradesignal.dto.MarketAlertRequest;
import com.project.tradesignal.dto.MarketAlertResponse;

@Mapper(componentModel = "spring")
public interface MarketAlertMapper {

	MarketAlert toEntity(MarketAlertRequest request);

	MarketAlertResponse toResponse(MarketAlert alert);
}

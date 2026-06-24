package ru.transport.fines.dto;

import java.math.BigDecimal;
import java.util.List;

public record StatsResponse(
        long vehicleCount,
        long ownerCount,
        long fineCount,
        long unpaidFineCount,
        long paidFineCount,
        BigDecimal unpaidAmount,
        List<FineDtos.FineResponse> lastFines
) {}

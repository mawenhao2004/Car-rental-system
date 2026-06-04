package com.r304.carrental.domain.dto;

import java.math.BigDecimal;

public record ReturnSettlementResult(
        Long orderId,
        BigDecimal distanceKm,
        BigDecimal remoteUnitPrice,
        BigDecimal remoteFee,
        BigDecimal damageAmount,
        BigDecimal finalReceivableAmount
) {
}

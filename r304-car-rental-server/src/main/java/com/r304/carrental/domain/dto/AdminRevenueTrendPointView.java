package com.r304.carrental.domain.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminRevenueTrendPointView {
    private String periodKey;
    private BigDecimal revenueAmount;
    private BigDecimal utilizationRate;
}

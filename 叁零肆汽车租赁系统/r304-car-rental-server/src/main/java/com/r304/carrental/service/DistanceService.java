package com.r304.carrental.service;

import com.r304.carrental.domain.entity.AeStore;
import java.math.BigDecimal;

public interface DistanceService {
    BigDecimal calculateDistanceKm(AeStore fromStore, AeStore toStore);
}

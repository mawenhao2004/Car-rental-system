package com.r304.carrental.service.impl;

import com.r304.carrental.domain.entity.AeStore;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class MockAmapDistanceService {

    public BigDecimal calculateDistanceKm(AeStore fromStore, AeStore toStore) {
        double earthRadiusKm = 6371.0;
        double fromLat = Math.toRadians(fromStore.getLat().doubleValue());
        double toLat = Math.toRadians(toStore.getLat().doubleValue());
        double deltaLat = toLat - fromLat;
        double deltaLng = Math.toRadians(toStore.getLng().doubleValue() - fromStore.getLng().doubleValue());

        double haversine = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(fromLat) * Math.cos(toLat) * Math.pow(Math.sin(deltaLng / 2), 2);
        double distance = 2 * earthRadiusKm * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
        return BigDecimal.valueOf(distance).setScale(2, RoundingMode.HALF_UP);
    }
}

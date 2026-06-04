package com.r304.carrental.domain.dto;

public record TenantFavoriteToggleView(
        Long vehicleId,
        boolean favorited
) {
}

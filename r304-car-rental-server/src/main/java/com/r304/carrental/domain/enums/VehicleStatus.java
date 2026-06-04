package com.r304.carrental.domain.enums;

public final class VehicleStatus {
    public static final String AVAILABLE = "0";
    public static final String RENTED = "1";
    public static final String PENDING_DISPATCH = "2";
    public static final String RETURNING = "3";
    public static final String MAINTAINING = "4";
    public static final String ACCIDENT_REPAIR = "5";
    public static final String SUSPENDED = "6";

    private VehicleStatus() {
    }
}

package com.r304.carrental.domain.enums;

public final class OrderStatus {
    public static final String WAIT_PAY = "0";
    public static final String WAIT_PICKUP = "1";
    public static final String RENTING = "2";
    public static final String WAIT_CHECK = "3";
    public static final String COMPLETED = "4";
    public static final String CANCELLED = "5";

    private OrderStatus() {
    }
}

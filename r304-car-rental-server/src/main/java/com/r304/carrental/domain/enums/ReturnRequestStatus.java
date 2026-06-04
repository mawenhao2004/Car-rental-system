package com.r304.carrental.domain.enums;

public final class ReturnRequestStatus {
    public static final String LOCAL_PENDING_AUDIT = "LOCAL_PENDING_AUDIT";
    public static final String REMOTE_PENDING_A_AUDIT = "REMOTE_PENDING_A_AUDIT";
    public static final String REMOTE_PENDING_ASSIGN = "REMOTE_PENDING_ASSIGN";
    public static final String REMOTE_PENDING_B_CONFIRM = "REMOTE_PENDING_B_CONFIRM";
    public static final String COMPLETED = "COMPLETED";
    public static final String REJECTED = "REJECTED";

    private ReturnRequestStatus() {
    }
}

package com.r304.carrental.domain.enums;

public final class StoreStatus {
    /** 停用 / 店员暂停营业 */
    public static final int PAUSED = 0;
    /** 营业中 */
    public static final int OPEN = 1;
    /** 已永久关闭（不可对新客展示、不可下单） */
    public static final int CLOSED = 2;

    private StoreStatus() {
    }
}

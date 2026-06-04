package com.r304.carrental.domain.enums;

public enum AssetDispatchAction {
    STAY,
    RETURN;

    public static AssetDispatchAction from(String value) {
        return AssetDispatchAction.valueOf(value.toUpperCase());
    }
}

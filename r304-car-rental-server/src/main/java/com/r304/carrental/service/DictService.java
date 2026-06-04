package com.r304.carrental.service;

import java.math.BigDecimal;

public interface DictService {
    BigDecimal getRemoteFeeUnitPrice();

    void ensureVehicleStatusExists(String status);

    void ensureOrderStatusExists(String status);

    void ensureDictValueExists(String type, String value);
}

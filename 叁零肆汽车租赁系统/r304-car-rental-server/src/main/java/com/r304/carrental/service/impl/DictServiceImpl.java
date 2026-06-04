package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.repository.AeDictRepository;
import com.r304.carrental.service.DictService;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class DictServiceImpl implements DictService {

    private static final String REMOTE_FEE_PRICE_TYPE = "remote_fee_price";
    private static final String VEHICLE_STATUS_TYPE = "vehicle_status";
    private static final String ORDER_STATUS_TYPE = "order_status";

    private final AeDictRepository aeDictRepository;

    public DictServiceImpl(AeDictRepository aeDictRepository) {
        this.aeDictRepository = aeDictRepository;
    }

    @Override
    public BigDecimal getRemoteFeeUnitPrice() {
        String configuredValue = aeDictRepository.findFirstByType(REMOTE_FEE_PRICE_TYPE)
                .orElseThrow(() -> new BusinessException("缺少 remote_fee_price 字典配置"))
                .getValue();
        try {
            return new BigDecimal(configuredValue);
        } catch (NumberFormatException exception) {
            throw new BusinessException("remote_fee_price 字典值不是合法数字");
        }
    }

    @Override
    public void ensureVehicleStatusExists(String status) {
        if (!aeDictRepository.existsByTypeAndValue(VEHICLE_STATUS_TYPE, status)) {
            throw new BusinessException("车辆状态字典不存在: " + status);
        }
    }

    @Override
    public void ensureOrderStatusExists(String status) {
        if (!aeDictRepository.existsByTypeAndValue(ORDER_STATUS_TYPE, status)) {
            throw new BusinessException("订单状态字典不存在: " + status);
        }
    }

    @Override
    public void ensureDictValueExists(String type, String value) {
        if (!aeDictRepository.existsByTypeAndValue(type, value)) {
            throw new BusinessException("字典不存在: " + type + "=" + value);
        }
    }
}

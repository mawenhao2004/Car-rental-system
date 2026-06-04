package com.r304.carrental.domain.dto;

import com.r304.carrental.domain.entity.AeFinance;
import lombok.Data;

@Data
public class FinanceImportRowContext {
    private AeFinance finance;
    private String orderNo;
    private Long returnStoreId;
}

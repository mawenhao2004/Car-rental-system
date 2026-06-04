package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.domain.dto.ReturnSettlementRequest;
import com.r304.carrental.domain.dto.ReturnSettlementResult;
import com.r304.carrental.service.SettlementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderSettlementController {

    private final SettlementService settlementService;

    public OrderSettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/{orderId}/return-settlement")
    public ApiResponse<ReturnSettlementResult> settleReturn(@PathVariable Long orderId,
                                                            @Valid @RequestBody ReturnSettlementRequest request) {
        return ApiResponse.ok("还车结算完成", settlementService.settleReturnOrder(orderId, request));
    }
}

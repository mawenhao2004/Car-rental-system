package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.StaffAuthInterceptor;
import com.r304.carrental.domain.dto.DispatchLogCreateRequest;
import com.r304.carrental.domain.dto.DispatchLogItemView;
import com.r304.carrental.domain.dto.StaffSession;
import com.r304.carrental.service.DispatchLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/dispatch-logs")
public class StaffDispatchLogController {

    private final DispatchLogService dispatchLogService;

    public StaffDispatchLogController(DispatchLogService dispatchLogService) {
        this.dispatchLogService = dispatchLogService;
    }

    @GetMapping
    public ApiResponse<List<DispatchLogItemView>> listLogs(HttpServletRequest request,
                                                           @RequestParam(defaultValue = "120") int limit) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        return ApiResponse.ok(dispatchLogService.listStoreLogs(session.storeId(), limit));
    }

    @PostMapping
    public ApiResponse<Void> appendLog(HttpServletRequest request,
                                       @Valid @RequestBody DispatchLogCreateRequest body) {
        StaffSession session = (StaffSession) request.getAttribute(StaffAuthInterceptor.ATTR_STAFF_SESSION);
        dispatchLogService.appendLog(session.storeId(), session.staffId(), body);
        return ApiResponse.ok("调度记录已保存", null);
    }
}

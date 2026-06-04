package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.domain.dto.SystemStatusView;
import com.r304.carrental.service.NoticeService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final NoticeService noticeService;
    private final JdbcTemplate jdbcTemplate;

    public SystemController(NoticeService noticeService, JdbcTemplate jdbcTemplate) {
        this.noticeService = noticeService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/status")
    public ApiResponse<SystemStatusView> getSystemStatus() {
        return ApiResponse.ok(noticeService.getSystemStatus());
    }

    /** Quick check: backend up + database 51a_01 reachable. */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("database", "51a_01");
        try {
            Integer users = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ae_user", Integer.class);
            Integer dicts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ae_dict", Integer.class);
            body.put("userCount", users == null ? 0 : users);
            body.put("dictCount", dicts == null ? 0 : dicts);
            body.put("databaseStatus", "OK");
        } catch (Exception ex) {
            body.put("status", "DEGRADED");
            body.put("databaseStatus", "ERROR");
            body.put("databaseMessage", ex.getMessage());
            return ApiResponse.failTyped("数据库不可用，请执行 db/51a_01.sql 初始化");
        }
        return ApiResponse.ok(body);
    }
}

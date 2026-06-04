package com.r304.carrental.controller;

import com.r304.carrental.service.FinanceExportService;
import java.io.ByteArrayOutputStream;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finances")
public class FinanceController {

    private final FinanceExportService financeExportService;

    public FinanceController(FinanceExportService financeExportService) {
        this.financeExportService = financeExportService;
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFinance() {
        ByteArrayOutputStream outputStream = financeExportService.exportFinanceWorkbook(java.util.List.of());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=finance-export.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(outputStream.toByteArray());
    }
}

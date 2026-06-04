package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.FinanceImportResult;
import com.r304.carrental.domain.dto.FinanceImportRowContext;
import com.r304.carrental.domain.entity.AeFinance;
import com.r304.carrental.repository.AeFinanceRepository;
import com.r304.carrental.service.FinanceImportService;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class FinanceImportServiceImpl implements FinanceImportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AeFinanceRepository aeFinanceRepository;

    public FinanceImportServiceImpl(AeFinanceRepository aeFinanceRepository) {
        this.aeFinanceRepository = aeFinanceRepository;
    }

    @Override
    public FinanceImportResult importFinanceWorkbook(InputStream inputStream, AdminDataScope scope) {
        FinanceImportResult result = new FinanceImportResult();
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                result.addMessage("工作簿为空");
                return result;
            }
            Row header = sheet.getRow(0);
            if (header == null || !"财务ID".equals(trimCell(formatter, header.getCell(0)))) {
                result.addMessage("首行须为导出模板表头（首列「财务ID」）");
                return result;
            }
            int last = sheet.getLastRowNum();
            for (int r = 1; r <= last; r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String idText = trimCell(formatter, row.getCell(0));
                if (idText.isEmpty()) {
                    result.setSkippedRows(result.getSkippedRows() + 1);
                    continue;
                }
                long financeId;
                try {
                    financeId = Long.parseLong(idText);
                } catch (NumberFormatException ex) {
                    result.addMessage("第 " + (r + 1) + " 行：财务ID 无效");
                    result.setSkippedRows(result.getSkippedRows() + 1);
                    continue;
                }
                Optional<FinanceImportRowContext> ctxOpt = aeFinanceRepository.findImportContext(financeId);
                if (ctxOpt.isEmpty()) {
                    result.addMessage("第 " + (r + 1) + " 行：财务ID " + financeId + " 不存在");
                    result.setSkippedRows(result.getSkippedRows() + 1);
                    continue;
                }
                FinanceImportRowContext ctx = ctxOpt.get();
                if (!scope.systemAdmin()) {
                    Long sid = scope.storeId();
                    if (sid == null || !sid.equals(ctx.getReturnStoreId())) {
                        result.addMessage("第 " + (r + 1) + " 行：无权限更新该门店财务记录");
                        result.setSkippedRows(result.getSkippedRows() + 1);
                        continue;
                    }
                }
                String fileOrderNo = trimCell(formatter, row.getCell(1));
                if (!fileOrderNo.isEmpty() && ctx.getOrderNo() != null && !fileOrderNo.equals(ctx.getOrderNo())) {
                    result.addMessage("第 " + (r + 1) + " 行：订单号与系统不一致，已跳过");
                    result.setSkippedRows(result.getSkippedRows() + 1);
                    continue;
                }
                AeFinance next = new AeFinance();
                next.setId(ctx.getFinance().getId());
                next.setOrderId(ctx.getFinance().getOrderId());
                next.setInvoiceStatus(ctx.getFinance().getInvoiceStatus());
                next.setReceivableAmount(parseDecimal(formatter, row.getCell(5), "应收金额", r + 1, result));
                if (next.getReceivableAmount() == null) {
                    continue;
                }
                next.setReceivedAmount(parseDecimal(formatter, row.getCell(6), "实收金额", r + 1, result));
                if (next.getReceivedAmount() == null) {
                    continue;
                }
                next.setRefundAmount(parseDecimal(formatter, row.getCell(7), "退款金额", r + 1, result));
                if (next.getRefundAmount() == null) {
                    continue;
                }
                next.setPaymentMethod(blankToNull(trimCell(formatter, row.getCell(8))));
                next.setPaymentTime(parseDateTime(formatter, row.getCell(9)));
                next.setFinanceStatus(parseFinanceStatus(formatter, row.getCell(10), r + 1, result));
                if (next.getFinanceStatus() == null) {
                    continue;
                }
                next.setRemark(blankToNull(trimCell(formatter, row.getCell(11))));
                aeFinanceRepository.update(next);
                result.setUpdatedRows(result.getUpdatedRows() + 1);
            }
        } catch (Exception ex) {
            result.addMessage("解析失败：" + ex.getMessage());
        }
        return result;
    }

    private static BigDecimal parseDecimal(DataFormatter formatter, Cell cell, String label, int excelRow,
                                           FinanceImportResult result) {
        String raw = trimCell(formatter, cell);
        if (raw.isEmpty()) {
            result.addMessage("第 " + excelRow + " 行：" + label + " 不能为空");
            result.setSkippedRows(result.getSkippedRows() + 1);
            return null;
        }
        try {
            return new BigDecimal(raw.replace(",", ""));
        } catch (NumberFormatException ex) {
            result.addMessage("第 " + excelRow + " 行：" + label + " 格式错误");
            result.setSkippedRows(result.getSkippedRows() + 1);
            return null;
        }
    }

    private static Integer parseFinanceStatus(DataFormatter formatter, Cell cell, int excelRow, FinanceImportResult result) {
        String raw = trimCell(formatter, cell);
        if (raw.isEmpty()) {
            result.addMessage("第 " + excelRow + " 行：财务状态 不能为空");
            result.setSkippedRows(result.getSkippedRows() + 1);
            return null;
        }
        try {
            double d = Double.parseDouble(raw);
            return (int) d;
        } catch (NumberFormatException ex) {
            result.addMessage("第 " + excelRow + " 行：财务状态 须为数字");
            result.setSkippedRows(result.getSkippedRows() + 1);
            return null;
        }
    }

    private static LocalDateTime parseDateTime(DataFormatter formatter, Cell cell) {
        String raw = trimCell(formatter, cell);
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static String trimCell(DataFormatter formatter, Cell cell) {
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell).trim();
    }

    private static String blankToNull(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        return s;
    }
}

package com.r304.carrental.service.impl;

import com.r304.carrental.domain.dto.FinanceExportRow;
import com.r304.carrental.repository.AeFinanceRepository;
import com.r304.carrental.service.FinanceExportService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class FinanceExportServiceImpl implements FinanceExportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AeFinanceRepository aeFinanceRepository;

    public FinanceExportServiceImpl(AeFinanceRepository aeFinanceRepository) {
        this.aeFinanceRepository = aeFinanceRepository;
    }

    @Override
    public ByteArrayOutputStream exportFinanceWorkbook(List<Long> returnStoreIds) {
        List<FinanceExportRow> rows = aeFinanceRepository.findAllForExportByReturnStoreIds(returnStoreIds);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("finance");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {
                    "财务ID", "订单号", "客户手机号", "取车门店", "还车门店",
                    "应收金额", "实收金额", "退款金额", "支付方式", "支付时间", "财务状态", "备注"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (FinanceExportRow rowData : rows) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(rowData.getFinanceId());
                row.createCell(1).setCellValue(rowData.getOrderNo());
                row.createCell(2).setCellValue(rowData.getCustomerPhone());
                row.createCell(3).setCellValue(rowData.getPickupStoreName());
                row.createCell(4).setCellValue(rowData.getReturnStoreName());
                row.createCell(5).setCellValue(rowData.getReceivableAmount().doubleValue());
                row.createCell(6).setCellValue(rowData.getReceivedAmount().doubleValue());
                row.createCell(7).setCellValue(rowData.getRefundAmount().doubleValue());
                row.createCell(8).setCellValue(rowData.getPaymentMethod());
                row.createCell(9).setCellValue(rowData.getPaymentTime() == null ? "" : rowData.getPaymentTime().format(DATE_TIME_FORMATTER));
                row.createCell(10).setCellValue(rowData.getFinanceStatus());
                row.createCell(11).setCellValue(rowData.getRemark() == null ? "" : rowData.getRemark());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream;
        } catch (IOException exception) {
            throw new IllegalStateException("导出财务 Excel 失败", exception);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFillForegroundColor((short) 22);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor((short) 9);
        style.setFont(font);
        return style;
    }
}

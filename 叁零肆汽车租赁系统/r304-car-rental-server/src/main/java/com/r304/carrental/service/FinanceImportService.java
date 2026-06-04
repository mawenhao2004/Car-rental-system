package com.r304.carrental.service;

import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.FinanceImportResult;
import java.io.InputStream;

public interface FinanceImportService {

    /**
     * Import rows from an Excel workbook produced by {@link FinanceExportService#exportFinanceWorkbook(java.util.List)}.
     * Updates existing finance rows by ID; does not insert new rows.
     */
    FinanceImportResult importFinanceWorkbook(InputStream inputStream, AdminDataScope scope);
}

package com.r304.carrental.service;

import java.io.ByteArrayOutputStream;
import java.util.List;

public interface FinanceExportService {
    ByteArrayOutputStream exportFinanceWorkbook(List<Long> returnStoreIds);
}

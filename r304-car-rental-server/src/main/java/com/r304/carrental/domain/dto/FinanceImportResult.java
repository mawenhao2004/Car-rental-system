package com.r304.carrental.domain.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class FinanceImportResult {
    private int updatedRows;
    private int skippedRows;
    private final List<String> messages = new ArrayList<>();

    public void addMessage(String line) {
        messages.add(line);
    }
}

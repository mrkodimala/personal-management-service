package org.personal.management.domains.expenses.utils;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.personal.management.models.Transaction;
import org.personal.management.models.TransactionType;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class HDFCBankStatementExcelParser {

    private static final String END_DELIMITER =
            "*********************************************************************************************************************************";
    private static final String START_DELIMITER
            = "********************************************************************************************************************************************************************************************";

    public List<Transaction> parse(InputStream inputStream) {

        List<Map<String, String>> transactions = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            boolean inTransactionSection = false;
            boolean headerParsed = false;

            List<String> headers = new ArrayList<>();

            for (Row row : sheet) {

                String firstCellValue = getCellValue(row.getCell(0));
                if (START_DELIMITER.equals(firstCellValue)) {
                    inTransactionSection = true;
                    continue;
                }
                if(END_DELIMITER.equals(firstCellValue)) {
                    break;
                }
                if(!inTransactionSection || "********".equals(firstCellValue)) {
                    continue;
                }


                log.info("Row in transaction section {} ", row.getRowNum() + 1);

                // Parse header row
                if (!headerParsed) {
                    for (Cell cell : row) {
                        headers.add(getCellValue(cell));
                    }
                    headerParsed = true;
                    continue;
                }

                // Parse transaction rows
                Map<String, String> transaction = new LinkedHashMap<>();

                for (int i = 0; i < headers.size(); i++) {
                    Cell cell = row.getCell(i);
                    transaction.put(
                            headers.get(i),
                            getCellValue(cell)
                    );
                }

                // Skip empty rows
                if (transaction.values().stream().allMatch(String::isBlank)) {
                    continue;
                }

                transactions.add(transaction);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse bank statement Excel file", e);
        }

        return transactions.parallelStream()
                .map(transaction -> constructTransaction(transaction))
                .collect(Collectors.toList());
    }

    @SneakyThrows
    private Transaction constructTransaction(final Map<String, String> trasactionMap) {
        final Transaction.TransactionBuilder builder =  Transaction.builder()
                .transactionId(trasactionMap.get("Chq./Ref.No."))
                .transactionDate(getFormattedDate(trasactionMap.get("Value Dt")))
                .remarks(trasactionMap.get("Narration"));

        populateAmount(builder, trasactionMap);
        return builder.build();
    }


    private void populateAmount(final Transaction.TransactionBuilder builder,
                                final Map<String, String> transactionMap) {
        final String amount = transactionMap.get("Withdrawal Amt.");
        if(StringUtils.isNotBlank(amount)) {
            builder.amount(BigDecimal.valueOf(Double.parseDouble(amount)));
            builder.type(TransactionType.DEBIT);
        } else {
            builder.amount(BigDecimal.valueOf(Double
                    .parseDouble(transactionMap.get("Deposit Amt."))));
            builder.type(TransactionType.CREDIT);
        }
    }

    private Date getFormattedDate(String rawDate) {
        final DateFormat transactionDateFormat = new SimpleDateFormat("dd/MM/yy");
        if(StringUtils.isBlank(rawDate)) {
            return null;
        }
        try {
            return transactionDateFormat.parse(rawDate);
        } catch (final Exception e) {
            log.error("Error while parsing the date ", e);
            return null;
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                    : String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}


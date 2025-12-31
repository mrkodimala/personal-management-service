package org.personal.management.controller;

import lombok.RequiredArgsConstructor;
import org.personal.management.domains.expenses.service.BankStatementStorageService;
import org.personal.management.domains.expenses.service.MonthlyTransactionService;
import org.personal.management.domains.expenses.service.TransactionExtractionService;
import org.personal.management.domains.expenses.service.UnprocessedTransactionService;
import org.personal.management.dtos.expenses.MonthlyExpenseSummaryResponse;
import org.personal.management.dtos.expenses.MonthlyTransactionRequest;
import org.personal.management.dtos.expenses.SplitTransactionRequest;
import org.personal.management.models.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ExpenseController {

    private final BankStatementStorageService bankStatementStorageService;
    private final TransactionExtractionService transactionExtractionService;
    private final UnprocessedTransactionService unprocessedTransactionService;
    private final MonthlyTransactionService monthlyTransactionService;

    @PostMapping("/bank-statements")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadedStatementMetadata uploadBankStatement(@RequestParam("file") MultipartFile file) {

        if (!file.getOriginalFilename().endsWith(".xlsx")
                && !file.getOriginalFilename().endsWith(".xls")
                && !file.getOriginalFilename().endsWith(".csv")) {
            throw new IllegalArgumentException("Only .xlsx files are allowed");
        }
        return bankStatementStorageService.store(file);
    }

    @GetMapping("/bank-statements")
    public List<UploadedStatementMetadata> getBankStatements(
            @RequestParam("processingStatus") final List<FileProcessingStatus> processingStatuses) {
        return bankStatementStorageService.getBankStatements(processingStatuses);
    }

    @PostMapping("/bank-statements/{fileId}/extract-transactions-request")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<Transaction>> extractTransactions(
            @PathVariable("fileId") String fileId) {
        return ResponseEntity.ok(transactionExtractionService.extractAndStore(fileId));
    }

    @PostMapping("/bank-statements/{fileId}/mark-file-completed")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<UploadedStatementMetadata> markFileCompleted(
            @PathVariable("fileId") String fileId) {
        return ResponseEntity.ok(bankStatementStorageService.markFileAsCompleted(fileId));
    }

    @PostMapping("/bank-statements/{fileId}/commit-transactions")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<UnprocessedTransaction>> commitTransactions(
            @PathVariable("fileId") String fileId) {
        return ResponseEntity.ok(bankStatementStorageService.commitTransactions(fileId));
    }

    @GetMapping("/bank-statements/{fileId}/unprocessed-transactions")
    public List<UnprocessedTransaction> getUnprocessedTransactionsByFileId(
            @PathVariable("fileId") String fileId) {
        return unprocessedTransactionService.fetchUnprocessedTransactions(fileId);
    }

    @PutMapping("/bank-statements/unprocessed-transactions/{id}")
    public UnprocessedTransaction updateUnprocessedTransaction(
            @PathVariable("id") String id,
            @RequestBody UnprocessedTransaction transaction) {
        return unprocessedTransactionService.update(id, transaction);
    }

    @GetMapping("/bank-statements/unprocessed-transactions")
    public List<UnprocessedTransaction> getUnprocessedTransactions(
            @RequestParam("transactionStatus") final UnprocessedTransactionStatus unprocessedTransactionStatus,
            @RequestParam("requiresSplitting") final Boolean requiresSplitting) {
        return unprocessedTransactionService.getUnprocessedTransactions(unprocessedTransactionStatus,
                requiresSplitting);
    }

    @PostMapping("/bank-statements/unprocessed-transactions/split-transactions")
    public void splitTransaction(@RequestBody SplitTransactionRequest request) {
        unprocessedTransactionService.splitTransaction(request);
    }

    @GetMapping("/monthly-transactions")
    public List<MonthlyTransaction> getMonthlyTransactions(@RequestParam("monthId") String monthId) {
        return monthlyTransactionService.getMonthlyTransactions(monthId);
    }

    @GetMapping("/monthly-transactions/summary/{monthId}")
    public MonthlyExpenseSummaryResponse getMonthlyTransactionsSummary(@PathVariable("monthId") String monthId) {
        return monthlyTransactionService.getMonthlySummary(monthId);
    }

    @GetMapping("/monthly-transactions/yearly-summary/{yearId}")
    public List<MonthlyExpenseSummaryResponse> getYearlySummary(@PathVariable("yearId") String year) {
        return monthlyTransactionService.getYearlySummary(year);
    }

    @PostMapping("/monthly-transactions")
    public MonthlyTransaction createMonthlyTransaction(
            @RequestBody MonthlyTransactionRequest request) {
        return monthlyTransactionService.createMonthlyTransaction(request);
    }

}


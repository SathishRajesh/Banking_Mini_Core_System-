package com.example.demo.controller;

import com.example.demo.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/daily/{accountId}")
    public ResponseEntity<Map<String, Object>> getDailyStatement(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Daily statement request - Account: {}, Page: {}", accountId, page);
        return ResponseEntity.ok(reportService.getDailyStatement(accountId, page, size));
    }

    @GetMapping("/summary/{customerId}")
    public ResponseEntity<Map<String, Object>> getBalanceSummary( @PathVariable Long customerId) {

        log.info("Balance summary request for customer: {}", customerId);
        return ResponseEntity.ok(
            reportService.getBalanceSummary(customerId));
    }

    @GetMapping("/statement/{accountId}")
    public ResponseEntity<Map<String, Object>> getStatement(
            @PathVariable Long accountId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Statement request - Account: {}, from {} to {}, Page: {}",
            accountId, from, to, page);

        return ResponseEntity.ok(
            reportService.getStatementByDateRange(accountId, from, to, page, size));
    }
}
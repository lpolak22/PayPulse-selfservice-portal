package com.example.paypulse.controller;

import com.example.paypulse.config.SecurityConfig;
import com.example.paypulse.dto.common.ErrorResponse;
import com.example.paypulse.dto.common.PageQuery;
import com.example.paypulse.dto.report.ReportCriteria;
import com.example.paypulse.dto.report.ReportResponse;
import com.example.paypulse.dto.report.ReportTransactionPageResponse;
import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.repository.report.ReportRules;
import com.example.paypulse.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Daily, weekly and monthly transaction reports of one merchant")
@SecurityRequirement(name = SecurityConfig.BEARER_AUTH)
@ApiResponse(responseCode = "401", description = "UNAUTHORIZED: not signed in",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @Operation(summary = "Get report data",
            description = "Dates are inclusive days in Europe/Zagreb. WEEKLY widens the period to whole ISO weeks "
                    + "(Monday to Sunday), MONTHLY to whole calendar months. The requested range is at most "
                    + "3 months for DAILY and 13 months for WEEKLY and MONTHLY. Only EUR transactions are included. "
                    + "gross counts approved sales and is not reduced by refunds; refunds count refunded refunds "
                    + "and are shown separately. Header, rows and totals are the same on every page; only "
                    + "transactions are paged, oldest first. Times in transactions are UTC.")
    @ApiResponse(responseCode = "200", description = "The report with one page of transactions")
    @ApiResponse(responseCode = "400", description = "INVALID_PERIOD: to is before from; "
            + "RANGE_TOO_LARGE: the range is longer than allowed for the type; "
            + "BAD_REQUEST: a parameter is missing or has an invalid value",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "NOT_FOUND: the merchant is not in the user's organisation, "
            + "or an outlet does not belong to the merchant; NO_DATA: no transactions for the selection",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ReportResponse getReport(
            @Parameter(description = "Internal merchant ID (id in the merchant list)")
            @RequestParam Long merchantId,
            @Parameter(description = "Outlets of the merchant, comma-separated or repeated; empty means all")
            @RequestParam(required = false) List<Long> outletIds,
            @RequestParam ReportType type,
            @Parameter(description = "First day, inclusive (yyyy-MM-dd)", example = "2026-11-02")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, inclusive (yyyy-MM-dd)", example = "2026-11-29")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "Zero-based page of transactions")
            @RequestParam(required = false) Integer page,
            @Parameter(description = "Transactions per page, default 100, at most 100")
            @RequestParam(required = false) Integer pageSize) {
        return reportService.getReport(new ReportCriteria(merchantId, outletIds, type, from, to),
                pageQuery(page, pageSize));
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get report transactions after a cursor",
            description = "Lists the transactions of the same selection as GET /api/reports, oldest first, without "
                    + "the header, rows and totals. Pass the nextAfterId of the previous response as afterId to "
                    + "read the next page; nextAfterId is null on the last page. Times are UTC.")
    @ApiResponse(responseCode = "200", description = "One page of transactions")
    @ApiResponse(responseCode = "400", description = "INVALID_PERIOD: to is before from; "
            + "RANGE_TOO_LARGE: the range is longer than allowed for the type; "
            + "BAD_REQUEST: a parameter is missing or has an invalid value",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "NOT_FOUND: the merchant is not in the user's organisation, "
            + "or an outlet does not belong to the merchant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ReportTransactionPageResponse getReportTransactions(
            @Parameter(description = "Internal merchant ID (id in the merchant list)")
            @RequestParam Long merchantId,
            @Parameter(description = "Outlets of the merchant, comma-separated or repeated; empty means all")
            @RequestParam(required = false) List<Long> outletIds,
            @RequestParam ReportType type,
            @Parameter(description = "First day, inclusive (yyyy-MM-dd)", example = "2026-11-02")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, inclusive (yyyy-MM-dd)", example = "2026-11-29")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @Parameter(description = "ID of the last transaction already read; empty starts at the oldest")
            @RequestParam(required = false) Long afterId,
            @Parameter(description = "Transactions per page, default 100, at most 100")
            @RequestParam(required = false) Integer pageSize) {
        return reportService.getTransactions(new ReportCriteria(merchantId, outletIds, type, from, to), afterId,
                pageQuery(0, pageSize).pageSize());
    }

    private static PageQuery pageQuery(Integer page, Integer pageSize) {
        boolean missing = pageSize == null || pageSize < 1;
        return new PageQuery(page, missing ? ReportRules.DEFAULT_PAGE_SIZE : pageSize);
    }
}

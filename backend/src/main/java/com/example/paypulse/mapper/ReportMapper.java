package com.example.paypulse.mapper;

import com.example.paypulse.dto.report.ReportHeaderResponse;
import com.example.paypulse.dto.report.ReportMerchantResponse;
import com.example.paypulse.dto.report.ReportOutletResponse;
import com.example.paypulse.dto.report.ReportPeriodResponse;
import com.example.paypulse.dto.report.ReportRowResponse;
import com.example.paypulse.dto.report.ReportTotalsResponse;
import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.model.Merchant;
import com.example.paypulse.model.Outlet;
import com.example.paypulse.repository.report.ReportRowData;
import com.example.paypulse.repository.report.ReportRules;
import com.example.paypulse.service.ReportPeriod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.function.Function;

@Component
public class ReportMapper {

    public ReportHeaderResponse toHeader(ReportType type, Merchant merchant, ReportPeriod period,
                                         List<Outlet> outlets, Instant generatedAt) {
        return new ReportHeaderResponse(
                type,
                new ReportMerchantResponse(merchant.getIdMerchant(), merchant.getName()),
                new ReportPeriodResponse(period.from(), period.to()),
                outlets.stream().map(outlet -> new ReportOutletResponse(outlet.getIdOutlet(), outlet.getName())).toList(),
                ReportRules.CURRENCY,
                generatedAt
        );
    }

    public ReportRowResponse toRow(ReportType type, ReportRowData data) {
        BigDecimal gross = amount(data.gross());
        BigDecimal refunds = amount(data.refunds());
        return new ReportRowResponse(
                data.periodStart(),
                type.periodEnd(data.periodStart()),
                new ReportOutletResponse(data.outletId(), data.outletName()),
                data.transactionCount(),
                data.refundCount(),
                gross,
                refunds,
                gross.subtract(refunds)
        );
    }

    public ReportTotalsResponse toTotals(List<ReportRowResponse> rows) {
        return new ReportTotalsResponse(
                rows.stream().mapToLong(ReportRowResponse::transactionCount).sum(),
                rows.stream().mapToLong(ReportRowResponse::refundCount).sum(),
                sum(rows, ReportRowResponse::gross),
                sum(rows, ReportRowResponse::refunds),
                sum(rows, ReportRowResponse::net),
                ReportRules.CURRENCY
        );
    }

    private static BigDecimal sum(List<ReportRowResponse> rows, Function<ReportRowResponse, BigDecimal> value) {
        return amount(rows.stream().map(value).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private static BigDecimal amount(BigDecimal value) {
        return value.setScale(ReportRules.AMOUNT_SCALE, RoundingMode.HALF_UP);
    }
}

package com.example.paypulse.service.impl;

import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.exception.ApiException;
import com.example.paypulse.exception.ErrorCode;
import com.example.paypulse.repository.report.ReportRules;
import com.example.paypulse.service.ReportPeriod;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ReportPeriodResolver {

    public ReportPeriod resolve(ReportType type, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new ApiException(ErrorCode.INVALID_PERIOD);
        }
        int maxMonths = maxMonths(type);
        if (to.plusDays(1).isAfter(from.plusMonths(maxMonths))) {
            throw new ApiException(ErrorCode.RANGE_TOO_LARGE,
                    "The date range of a " + type + " report must not be longer than " + maxMonths + " months.");
        }
        return new ReportPeriod(type.periodStart(from), type.periodEnd(to));
    }

    static int maxMonths(ReportType type) {
        return switch (type) {
            case DAILY -> ReportRules.MAX_MONTHS_DAILY;
            case WEEKLY -> ReportRules.MAX_MONTHS_WEEKLY;
            case MONTHLY -> ReportRules.MAX_MONTHS_MONTHLY;
        };
    }
}

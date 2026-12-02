package com.example.paypulse.service.impl;

import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.exception.ApiException;
import com.example.paypulse.exception.ErrorCode;
import com.example.paypulse.service.ReportPeriod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportPeriodResolverTest {

    private final ReportPeriodResolver resolver = new ReportPeriodResolver();

    @Test
    void dailyKeepsTheGivenDays() {
        ReportPeriod period = resolver.resolve(ReportType.DAILY, day("2026-11-04"), day("2026-11-26"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2026-11-04"), day("2026-11-26")));
    }

    @Test
    void weeklyWidensToMondayAndSunday() {
        ReportPeriod period = resolver.resolve(ReportType.WEEKLY, day("2026-11-04"), day("2026-11-26"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2026-11-02"), day("2026-11-29")));
    }

    @Test
    void weeklyKeepsAMondayStartAndSundayEnd() {
        ReportPeriod period = resolver.resolve(ReportType.WEEKLY, day("2026-11-02"), day("2026-11-29"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2026-11-02"), day("2026-11-29")));
    }

    @Test
    void monthlyWidensToFirstAndLastDayOfMonth() {
        ReportPeriod period = resolver.resolve(ReportType.MONTHLY, day("2026-02-10"), day("2026-04-03"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2026-02-01"), day("2026-04-30")));
    }

    @ParameterizedTest
    @EnumSource(ReportType.class)
    void sameDayIsAValidPeriod(ReportType type) {
        ReportPeriod period = resolver.resolve(type, day("2026-11-04"), day("2026-11-04"));

        assertThat(period.from()).isEqualTo(type.periodStart(day("2026-11-04")));
        assertThat(period.to()).isEqualTo(type.periodEnd(day("2026-11-04")));
    }

    @ParameterizedTest
    @EnumSource(ReportType.class)
    void endBeforeStartIsInvalidPeriod(ReportType type) {
        expectError(type, day("2026-11-04"), day("2026-11-03"), ErrorCode.INVALID_PERIOD);
    }

    @ParameterizedTest
    @EnumSource(value = ReportType.class, names = {"WEEKLY", "MONTHLY"})
    void exactlyThirteenMonthsIsAllowed(ReportType type) {
        ReportPeriod period = resolver.resolve(type, day("2025-11-01"), day("2026-11-30"));

        assertThat(period.to()).isEqualTo(type.periodEnd(day("2026-11-30")));
    }

    @ParameterizedTest
    @EnumSource(value = ReportType.class, names = {"WEEKLY", "MONTHLY"})
    void oneDayOverThirteenMonthsIsRangeTooLarge(ReportType type) {
        expectError(type, day("2025-11-01"), day("2026-12-01"), ErrorCode.RANGE_TOO_LARGE);
    }

    @Test
    void dailyAllowsExactlyThreeMonths() {
        ReportPeriod period = resolver.resolve(ReportType.DAILY, day("2026-09-01"), day("2026-11-30"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2026-09-01"), day("2026-11-30")));
    }

    @Test
    void dailyOneDayOverThreeMonthsIsRangeTooLarge() {
        expectError(ReportType.DAILY, day("2026-09-01"), day("2026-12-01"), ErrorCode.RANGE_TOO_LARGE);
    }

    @ParameterizedTest
    @CsvSource({"DAILY, 2026-09-01, 2026-12-01, 3", "WEEKLY, 2025-11-01, 2026-12-01, 13",
            "MONTHLY, 2025-11-01, 2026-12-01, 13"})
    void rangeTooLargeMessageNamesTheLimitOfTheType(ReportType type, LocalDate from, LocalDate to, int months) {
        assertThatThrownBy(() -> resolver.resolve(type, from, to))
                .hasMessage("The date range of a " + type + " report must not be longer than " + months + " months.");
    }

    @Test
    void limitIsCheckedOnRequestedDatesNotOnWidenedPeriod() {
        ReportPeriod period = resolver.resolve(ReportType.MONTHLY, day("2025-11-15"), day("2026-12-14"));

        assertThat(period).isEqualTo(new ReportPeriod(day("2025-11-01"), day("2026-12-31")));
    }

    @Test
    void periodStartsAndEndsAtZagrebMidnight() {
        ReportPeriod period = new ReportPeriod(day("2026-11-02"), day("2026-11-29"));

        assertThat(period.start()).isEqualTo(Instant.parse("2026-11-01T23:00:00Z"));
        assertThat(period.end()).isEqualTo(Instant.parse("2026-11-29T23:00:00Z"));
    }

    private void expectError(ReportType type, LocalDate from, LocalDate to, ErrorCode code) {
        assertThatThrownBy(() -> resolver.resolve(type, from, to))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(code);
    }

    private static LocalDate day(String value) {
        return LocalDate.parse(value);
    }
}

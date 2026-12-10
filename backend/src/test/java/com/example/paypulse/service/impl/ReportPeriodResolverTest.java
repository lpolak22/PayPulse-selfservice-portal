package com.example.paypulse.service.impl;

import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.exception.ApiException;
import com.example.paypulse.exception.ErrorCode;
import com.example.paypulse.service.ReportPeriod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Duration;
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

    @ParameterizedTest(name = "{0}")
    @CsvSource({"Sunday ends the week, 2026-11-01, 2026-10-26, 2026-11-01",
            "Monday starts the week, 2026-11-02, 2026-11-02, 2026-11-08"})
    void weeklyStartsOnMondayAndEndsOnSunday(String label, LocalDate day, LocalDate start, LocalDate end) {
        ReportPeriod period = resolver.resolve(ReportType.WEEKLY, day, day);

        assertThat(period).isEqualTo(new ReportPeriod(start, end));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"Monday 29.12.2025, 2025-12-29", "Wednesday 31.12.2025, 2025-12-31",
            "Thursday 01.01.2026, 2026-01-01", "Sunday 04.01.2026, 2026-01-04"})
    void weekCrossingTheYearIsOneWeek(String label, LocalDate day) {
        ReportPeriod period = resolver.resolve(ReportType.WEEKLY, day, day);

        assertThat(period).isEqualTo(new ReportPeriod(day("2025-12-29"), day("2026-01-04")));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"leap year 2028, 2028-02-10, 2028-02-29", "non-leap year 2026, 2026-02-10, 2026-02-28"})
    void monthlyFebruaryEndsOnItsLastDay(String label, LocalDate day, LocalDate lastDay) {
        ReportPeriod period = resolver.resolve(ReportType.MONTHLY, day, day);

        assertThat(period).isEqualTo(new ReportPeriod(day.withDayOfMonth(1), lastDay));
    }

    @Test
    void leapFebruaryEndsAtZagrebMidnightAfterThe29th() {
        ReportPeriod period = new ReportPeriod(day("2028-02-01"), day("2028-02-29"));

        assertThat(period.start()).isEqualTo(Instant.parse("2028-01-31T23:00:00Z"));
        assertThat(period.end()).isEqualTo(Instant.parse("2028-02-29T23:00:00Z"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"DST March 23-hour day, 2026-03-29, 2026-03-28T23:00:00Z, 2026-03-29T22:00:00Z, 23",
            "DST October 25-hour day, 2026-10-25, 2026-10-24T22:00:00Z, 2026-10-25T23:00:00Z, 25"})
    void clockChangeDaysLast23And25Hours(String label, LocalDate day, Instant start, Instant end, long hours) {
        ReportPeriod period = resolver.resolve(ReportType.DAILY, day, day);

        assertThat(period.start()).isEqualTo(start);
        assertThat(period.end()).isEqualTo(end);
        assertThat(Duration.between(period.start(), period.end())).isEqualTo(Duration.ofHours(hours));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"DST March week, 2026-03-25, 2026-03-22T23:00:00Z, 2026-03-29T22:00:00Z, 167",
            "DST October week, 2026-10-21, 2026-10-18T22:00:00Z, 2026-10-25T23:00:00Z, 169"})
    void clockChangeWeeksLast167And169Hours(String label, LocalDate day, Instant start, Instant end, long hours) {
        ReportPeriod period = resolver.resolve(ReportType.WEEKLY, day, day);

        assertThat(period.start()).isEqualTo(start);
        assertThat(period.end()).isEqualTo(end);
        assertThat(Duration.between(period.start(), period.end())).isEqualTo(Duration.ofHours(hours));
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

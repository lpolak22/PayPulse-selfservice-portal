package com.example.paypulse.api;

import com.example.paypulse.dto.report.ReportOutletResponse;
import com.example.paypulse.dto.report.ReportPeriodResponse;
import com.example.paypulse.dto.report.ReportResponse;
import com.example.paypulse.dto.report.ReportRowResponse;
import com.example.paypulse.dto.report.ReportTotalsResponse;
import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.dto.transaction.TransactionResponse;
import com.example.paypulse.model.UserRole;
import com.example.paypulse.model.UserStatus;
import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.MerchantFixtures;
import com.example.paypulse.support.TransactionFixtures;
import com.example.paypulse.support.TransactionFixtures.TestTransaction;
import com.example.paypulse.support.UserFixtures.TestUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportPeriodApiTest extends ApiIntegrationTest {

    private static final String URL = "/api/reports";
    private static final ZoneId ZAGREB = ZoneId.of("Europe/Zagreb");

    private TransactionFixtures transactions;
    private MerchantFixtures merchants;
    private TestUser user;
    private long acquirer;
    private long merchantId;
    private long alpha;
    private long alphaTerminal;

    @BeforeEach
    void setUp() {
        transactions = new TransactionFixtures(jdbc);
        merchants = new MerchantFixtures(jdbc);
        long organisationId = fixtures.organisation();
        user = fixtures.user(organisationId, UserRole.USER, UserStatus.ACTIVE);
        acquirer = transactions.acquirer();
        merchantId = merchants.merchant(organisationId, "Period merchant");
        alpha = merchants.outlet(merchantId, "Alpha", MerchantFixtures.sourceId(), "Zagreb", "ACTIVE");
        alphaTerminal = terminalIn(alpha);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"winter midnight CET, 2026-10-31, 2026-11-01", "summer midnight CEST, 2026-06-30, 2026-07-01"})
    void dailyLastSecondAndMidnightFallOnTheirOwnDays(String label, String day, String nextDay) throws Exception {
        saleAtZagrebTime(day + "T23:59:59", "1.00");
        saleAtZagrebTime(nextDay + "T00:00:00", "2.00");

        ReportResponse report = report(ReportType.DAILY, day, nextDay);

        assertThat(report.rows()).containsExactly(
                row(day, day, 1, "1.00"),
                row(nextDay, nextDay, 1, "2.00"));
    }

    @Test
    void dailyReportForOneDayIncludesItsMidnightAndExcludesTheNext() throws Exception {
        saleAtZagrebTime("2026-10-30T23:59:59", "1.00");
        long midnight = saleAtZagrebTime("2026-10-31T00:00:00", "2.00");
        long lastSecond = saleAtZagrebTime("2026-10-31T23:59:59", "4.00");
        saleAtZagrebTime("2026-11-01T00:00:00", "8.00");

        ReportResponse report = report(ReportType.DAILY, "2026-10-31", "2026-10-31");

        assertThat(report.rows()).containsExactly(row("2026-10-31", "2026-10-31", 2, "6.00"));
        assertThat(report.totals()).isEqualTo(totals(2, "6.00"));
        assertThat(ids(report)).containsExactly(midnight, lastSecond);
    }

    @Test
    void weeklyRowsStartOnMondayAndEndOnSunday() throws Exception {
        saleAtZagrebTime("2026-11-01T23:59:59", "1.00");
        saleAtZagrebTime("2026-11-02T00:00:00", "2.00");
        saleAtZagrebTime("2026-11-08T23:59:59", "4.00");
        saleAtZagrebTime("2026-11-09T00:00:00", "8.00");

        ReportResponse report = report(ReportType.WEEKLY, "2026-11-01", "2026-11-09");

        assertThat(report.header().period()).isEqualTo(period("2026-10-26", "2026-11-15"));
        assertThat(report.rows()).containsExactly(
                row("2026-10-26", "2026-11-01", 1, "1.00"),
                row("2026-11-02", "2026-11-08", 2, "6.00"),
                row("2026-11-09", "2026-11-15", 1, "8.00"));
    }

    @Test
    void weekCrossingTheYearIsOneRow() throws Exception {
        saleAtZagrebTime("2025-12-28T23:59:59", "16.00");
        List<Long> inWeek = List.of(
                saleAtZagrebTime("2025-12-29T00:00:00", "1.00"),
                saleAtZagrebTime("2025-12-31T23:59:59", "2.00"),
                saleAtZagrebTime("2026-01-01T00:00:00", "4.00"),
                saleAtZagrebTime("2026-01-04T23:59:59", "8.00"));
        saleAtZagrebTime("2026-01-05T00:00:00", "32.00");

        ReportResponse report = report(ReportType.WEEKLY, "2025-12-31", "2026-01-01");

        assertThat(report.header().period()).isEqualTo(period("2025-12-29", "2026-01-04"));
        assertThat(report.rows()).containsExactly(row("2025-12-29", "2026-01-04", 4, "15.00"));
        assertThat(report.totals()).isEqualTo(totals(4, "15.00"));
        assertThat(ids(report)).containsExactlyElementsOf(inWeek);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"leap year 2028, 2028, 29", "non-leap year 2026, 2026, 28"})
    void monthlyFebruaryCoversTheWholeMonth(String label, int year, int lastDay) throws Exception {
        String first = year + "-02-01";
        String last = year + "-02-" + lastDay;
        saleAtZagrebTime(year + "-01-31T23:59:59", "1.00");
        long firstSecond = saleAtZagrebTime(first + "T00:00:00", "2.00");
        long lastSecond = saleAtZagrebTime(last + "T23:59:59", "4.00");
        saleAtZagrebTime(year + "-03-01T00:00:00", "8.00");

        ReportResponse report = report(ReportType.MONTHLY, year + "-02-10", year + "-02-10");

        assertThat(report.header().period()).isEqualTo(period(first, last));
        assertThat(report.rows()).containsExactly(row(first, last, 2, "6.00"));
        assertThat(ids(report)).containsExactly(firstSecond, lastSecond);
    }

    @Test
    void dailyMarchClockChangeDayHas23HoursOfTransactions() throws Exception {
        addMarchClockChangeSales();

        ReportResponse report = report(ReportType.DAILY, "2026-03-28", "2026-03-30");

        assertThat(report.rows()).containsExactly(
                row("2026-03-28", "2026-03-28", 1, "1.00"),
                row("2026-03-29", "2026-03-29", 4, "30.00"),
                row("2026-03-30", "2026-03-30", 1, "32.00"));
        assertThat(report.totals()).isEqualTo(totals(6, "63.00"));
    }

    @Test
    void dailyOctoberClockChangeDayHas25HoursOfTransactions() throws Exception {
        addOctoberClockChangeSales();

        ReportResponse report = report(ReportType.DAILY, "2026-10-24", "2026-10-26");

        assertThat(report.rows()).containsExactly(
                row("2026-10-24", "2026-10-24", 1, "1.00"),
                row("2026-10-25", "2026-10-25", 4, "30.00"),
                row("2026-10-26", "2026-10-26", 1, "32.00"));
        assertThat(report.totals()).isEqualTo(totals(6, "63.00"));
    }

    @Test
    void weeklyMarchClockChangeWeekHasCorrectTotals() throws Exception {
        addMarchClockChangeSales();

        ReportResponse report = report(ReportType.WEEKLY, "2026-03-28", "2026-03-30");

        assertThat(report.rows()).containsExactly(
                row("2026-03-23", "2026-03-29", 5, "31.00"),
                row("2026-03-30", "2026-04-05", 1, "32.00"));
        assertThat(report.totals()).isEqualTo(totals(6, "63.00"));
    }

    @Test
    void weeklyOctoberClockChangeWeekHasCorrectTotals() throws Exception {
        addOctoberClockChangeSales();

        ReportResponse report = report(ReportType.WEEKLY, "2026-10-24", "2026-10-26");

        assertThat(report.rows()).containsExactly(
                row("2026-10-19", "2026-10-25", 5, "31.00"),
                row("2026-10-26", "2026-11-01", 1, "32.00"));
        assertThat(report.totals()).isEqualTo(totals(6, "63.00"));
    }

    private void addMarchClockChangeSales() {
        saleAtUtc("2026-03-28T22:59:59Z", "1.00");
        saleAtUtc("2026-03-28T23:00:00Z", "2.00");
        saleAtUtc("2026-03-29T00:59:59Z", "4.00");
        saleAtUtc("2026-03-29T01:00:00Z", "8.00");
        saleAtUtc("2026-03-29T21:59:59Z", "16.00");
        saleAtUtc("2026-03-29T22:00:00Z", "32.00");
    }

    private void addOctoberClockChangeSales() {
        saleAtUtc("2026-10-24T21:59:59Z", "1.00");
        saleAtUtc("2026-10-24T22:00:00Z", "2.00");
        saleAtUtc("2026-10-25T00:30:00Z", "4.00");
        saleAtUtc("2026-10-25T01:30:00Z", "8.00");
        saleAtUtc("2026-10-25T22:59:59Z", "16.00");
        saleAtUtc("2026-10-25T23:00:00Z", "32.00");
    }

    private long saleAtZagrebTime(String zagrebTime, String amount) {
        return sale(LocalDateTime.parse(zagrebTime).atZone(ZAGREB).toInstant(), amount);
    }

    private long saleAtUtc(String utcInstant, String amount) {
        return sale(Instant.parse(utcInstant), amount);
    }

    private long sale(Instant at, String amount) {
        return transactions.add(TestTransaction.approvedEurSale(alphaTerminal, acquirer, at, amount));
    }

    private long terminalIn(long outletId) {
        merchants.terminal(outletId);
        return jdbc.queryForObject("select max(id_terminal) from terminal where id_outlet = ?", Long.class, outletId);
    }

    private ReportResponse report(ReportType type, String from, String to) throws Exception {
        String body = performAs(user, get(URL).param("merchantId", String.valueOf(merchantId))
                .param("type", type.name()).param("from", from).param("to", to))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return jsonMapper.readValue(body, ReportResponse.class);
    }

    private ReportRowResponse row(String start, String end, long count, String gross) {
        return new ReportRowResponse(LocalDate.parse(start), LocalDate.parse(end),
                new ReportOutletResponse(alpha, "Alpha"), count, 0, amount(gross), amount("0.00"));
    }

    private static ReportTotalsResponse totals(long count, String gross) {
        return new ReportTotalsResponse(count, 0, amount(gross), amount("0.00"), "EUR");
    }

    private static ReportPeriodResponse period(String from, String to) {
        return new ReportPeriodResponse(LocalDate.parse(from), LocalDate.parse(to));
    }

    private static List<Long> ids(ReportResponse report) {
        return report.transactions().items().stream().map(TransactionResponse::id).toList();
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }
}

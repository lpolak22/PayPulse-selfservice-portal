package com.example.paypulse.api;

import com.example.paypulse.dto.report.ReportOutletResponse;
import com.example.paypulse.dto.report.ReportResponse;
import com.example.paypulse.dto.report.ReportRowResponse;
import com.example.paypulse.dto.report.ReportTotalsResponse;
import com.example.paypulse.dto.report.ReportTransactionPageResponse;
import com.example.paypulse.dto.report.ReportType;
import com.example.paypulse.dto.transaction.TransactionResponse;
import com.example.paypulse.model.CardBrand;
import com.example.paypulse.model.TransactionStatus;
import com.example.paypulse.model.TransactionType;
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
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportApiTest extends ApiIntegrationTest {

    private static final String URL = "/api/reports";
    private static final String TRANSACTIONS_URL = "/api/reports/transactions";
    private static final ZoneId ZAGREB = ZoneId.of("Europe/Zagreb");
    private static final String FROM = "2026-11-04";
    private static final String TO = "2026-11-26";
    private static final Pattern FULL_CARD_NUMBER = Pattern.compile("(?<!\\d)\\d{13,19}(?!\\d)");
    private static final Pattern MASKED_PAN = Pattern.compile("\\d{6}\\*{6}\\d{4}");

    private TransactionFixtures transactions;
    private MerchantFixtures merchants;
    private long organisationId;
    private TestUser user;
    private long acquirer;
    private long merchantId;
    private long alpha;
    private long beta;
    private long alphaTerminal;
    private long betaTerminal;
    private final List<Long> listedIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        transactions = new TransactionFixtures(jdbc);
        merchants = new MerchantFixtures(jdbc);
        organisationId = fixtures.organisation();
        user = fixtures.user(organisationId, UserRole.USER, UserStatus.ACTIVE);
        acquirer = transactions.acquirer();
        merchantId = merchants.merchant(organisationId, "Report merchant");
        alpha = merchants.outlet(merchantId, "Alpha", MerchantFixtures.sourceId(), "Zagreb", "ACTIVE");
        beta = merchants.outlet(merchantId, "Beta", MerchantFixtures.sourceId(), "Split", "ACTIVE");
        alphaTerminal = terminalIn(alpha);
        betaTerminal = terminalIn(beta);
        addFourWeeksOfTransactions();
    }

    @Test
    void weeklyReportForFourWeeksAndAllOutletsReturnsHeaderRowsTotalsAndFirstPage() throws Exception {
        ReportResponse report = report(weekly());

        assertThat(report.header().type()).isEqualTo(ReportType.WEEKLY);
        assertThat(report.header().merchant().id()).isEqualTo(merchantId);
        assertThat(report.header().merchant().name()).isEqualTo("Report merchant");
        assertThat(report.header().period().from()).isEqualTo(LocalDate.parse("2026-11-02"));
        assertThat(report.header().period().to()).isEqualTo(LocalDate.parse("2026-11-29"));
        assertThat(report.header().outlets()).containsExactly(outlet(alpha, "Alpha"), outlet(beta, "Beta"));
        assertThat(report.header().currency()).isEqualTo("EUR");
        assertThat(report.header().generatedAt()).isNotNull();
        assertThat(report.rows()).containsExactly(
                row("2026-11-02", "2026-11-08", outlet(alpha, "Alpha"), 1, 0, "10.00", "0.00"),
                row("2026-11-02", "2026-11-08", outlet(beta, "Beta"), 1, 0, "20.00", "0.00"),
                row("2026-11-09", "2026-11-15", outlet(alpha, "Alpha"), 1, 1, "30.00", "5.00"),
                row("2026-11-16", "2026-11-22", outlet(beta, "Beta"), 1, 0, "40.00", "0.00"),
                row("2026-11-23", "2026-11-29", outlet(alpha, "Alpha"), 1, 0, "50.00", "0.00"));
        assertThat(report.totals()).isEqualTo(new ReportTotalsResponse(5, 1, amount("150.00"), amount("5.00"), "EUR"));
        assertThat(report.transactions().page()).isZero();
        assertThat(report.transactions().pageSize()).isEqualTo(100);
        assertThat(report.transactions().total()).isEqualTo(listedIds.size());
        assertThat(ids(report)).containsExactlyElementsOf(listedIds);
    }

    @ParameterizedTest
    @CsvSource({
            "DAILY, 2026-11-05 2026-11-10 2026-11-11 2026-11-18, 0",
            "WEEKLY, 2026-11-02 2026-11-09 2026-11-16 2026-11-23, 6",
            "MONTHLY, 2026-11-01, 29"})
    void reportTypeGroupsTransactionsIntoItsPeriods(ReportType type, String starts, int lengthMinusOne)
            throws Exception {
        ReportResponse report = report(request(type, FROM, TO));

        assertThat(report.rows().stream().map(ReportRowResponse::periodStart).distinct().toList())
                .containsExactlyElementsOf(Arrays.stream(starts.split(" ")).map(LocalDate::parse).toList());
        assertThat(report.rows()).allSatisfy(row ->
                assertThat(row.periodEnd()).isEqualTo(row.periodStart().plusDays(lengthMinusOne)));
    }

    @Test
    void endBeforeStartReturnsInvalidPeriod() throws Exception {
        expectError(request(ReportType.WEEKLY, TO, FROM), 400, "INVALID_PERIOD");
    }

    @ParameterizedTest
    @CsvSource({"DAILY, 2026-09-01, 2026-12-01, 3", "WEEKLY, 2025-11-01, 2026-12-01, 13",
            "MONTHLY, 2025-11-01, 2026-12-01, 13"})
    void rangeLongerThanAllowedReturnsRangeTooLarge(ReportType type, String from, String to, int months)
            throws Exception {
        performAs(user, request(type, from, to))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("RANGE_TOO_LARGE"))
                .andExpect(jsonPath("$.message").value(
                        "The date range of a " + type + " report must not be longer than " + months + " months."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"merchantId", "type", "from", "to"})
    void missingRequiredParameterReturnsBadRequest(String missing) throws Exception {
        expectError(weeklyWith(missing, null), 400, "BAD_REQUEST");
    }

    @ParameterizedTest
    @CsvSource({"type, YEARLY", "from, 2026-13-01", "to, 26.11.2026", "outletIds, abc", "merchantId, abc"})
    void invalidParameterValueReturnsBadRequest(String name, String value) throws Exception {
        expectError(weeklyWith(name, value), 400, "BAD_REQUEST");
    }

    @Test
    void merchantOfAnotherOrganisationReturnsNotFound() throws Exception {
        long foreignMerchant = merchants.merchant(fixtures.organisation(), "Foreign merchant");
        transactions.add(sale(terminalIn(merchants.outlet(foreignMerchant)), "2026-11-10T12:00", "10.00"));

        expectError(request(ReportType.WEEKLY, FROM, TO, foreignMerchant), 404, "NOT_FOUND");
        expectError(request(ReportType.WEEKLY, FROM, TO, Long.MAX_VALUE), 404, "NOT_FOUND");
    }

    @Test
    void outletOfAnotherMerchantReturnsNotFound() throws Exception {
        long sameOrganisationOutlet = merchants.outlet(merchants.merchant(organisationId, "Other merchant"));
        long foreignOutlet = merchants.outlet(merchants.merchant(fixtures.organisation(), "Foreign merchant"));

        for (long outletId : List.of(sameOrganisationOutlet, foreignOutlet, Long.MAX_VALUE)) {
            performAs(user, weekly().param("outletIds", alpha + "," + outletId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                    .andExpect(jsonPath("$.message").value("Outlet with id " + outletId + " was not found."));
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void outletIdsFilterIncludesOnlyThoseOutlets(boolean commaSeparated) throws Exception {
        MockHttpServletRequestBuilder request = commaSeparated
                ? weekly().param("outletIds", beta + "," + beta)
                : weekly().param("outletIds", String.valueOf(beta)).param("outletIds", String.valueOf(beta));

        ReportResponse report = report(request);

        assertThat(report.header().outlets()).containsExactly(outlet(beta, "Beta"));
        assertThat(report.rows()).extracting(ReportRowResponse::outlet).containsOnly(outlet(beta, "Beta"));
        assertThat(report.totals().transactionCount()).isEqualTo(2);
        assertThat(report.totals().gross()).isEqualTo(amount("60.00"));
        assertThat(report.transactions().items()).extracting(TransactionResponse::outletName).containsOnly("Beta");
        assertThat(report.transactions().total()).isEqualTo(3);
    }

    @Test
    void outletFilterWithoutTransactionsReturnsNoData() throws Exception {
        long gamma = merchants.outlet(merchantId, "Gamma", MerchantFixtures.sourceId(), "Osijek", "ACTIVE");
        terminalIn(gamma);

        expectError(weekly().param("outletIds", String.valueOf(gamma)), 404, "NO_DATA");
    }

    @Test
    void severalOutletIdsAreListedByNameAndCountedTogether() throws Exception {
        ReportResponse all = report(weekly());

        ReportResponse report = report(weekly().param("outletIds", beta + "," + alpha));

        assertThat(report.header().outlets()).containsExactly(outlet(alpha, "Alpha"), outlet(beta, "Beta"));
        assertThat(report.rows()).isEqualTo(all.rows());
        assertThat(report.totals()).isEqualTo(new ReportTotalsResponse(5, 1, amount("150.00"), amount("5.00"), "EUR"));
        assertThat(ids(report)).containsExactlyElementsOf(listedIds);
    }

    @Test
    void otherMerchantOfTheSameOrganisationIsNotIncluded() throws Exception {
        long otherMerchant = merchants.merchant(organisationId, "Other merchant");
        transactions.add(sale(terminalIn(merchants.outlet(otherMerchant)), "2026-11-10T12:00", "999.00"));

        ReportResponse report = report(weekly());

        assertThat(report.header().outlets()).containsExactly(outlet(alpha, "Alpha"), outlet(beta, "Beta"));
        assertThat(report.totals()).isEqualTo(new ReportTotalsResponse(5, 1, amount("150.00"), amount("5.00"), "EUR"));
        assertThat(ids(report)).containsExactlyElementsOf(listedIds);
    }

    @Test
    void notCountedTransactionsAreListedButGiveNoRows() throws Exception {
        long outletId = merchants.outlet(merchants.merchant(organisationId, "Only not counted"));
        long terminalId = terminalIn(outletId);
        long merchantOnlyNotCounted = jdbc.queryForObject("select id_merchant from outlet where id_outlet = ?",
                Long.class, outletId);
        List<Long> ids = List.of(
                transactions.add(sale(terminalId, "2026-11-10T09:00", "10.00").withStatus(TransactionStatus.DECLINED)),
                transactions.add(sale(terminalId, "2026-11-10T10:00", "11.00").withStatus(TransactionStatus.CANCELLED)),
                transactions.add(sale(terminalId, "2026-11-10T11:00", "-12.00").withType(TransactionType.STORNO)
                        .withStatus(TransactionStatus.CANCELLED)),
                transactions.add(sale(terminalId, "2026-11-10T12:00", "-13.00")
                        .withType(TransactionType.TECHNICAL_REVERSAL).withStatus(TransactionStatus.CANCELLED)),
                transactions.add(sale(terminalId, "2026-11-10T13:00", "-14.00").withType(TransactionType.REFUND)
                        .withStatus(TransactionStatus.DECLINED)));

        ReportResponse report = report(request(ReportType.WEEKLY, FROM, TO, merchantOnlyNotCounted));

        assertThat(report.rows()).isEmpty();
        assertThat(report.totals()).isEqualTo(new ReportTotalsResponse(0, 0, amount("0.00"), amount("0.00"), "EUR"));
        assertThat(ids(report)).containsExactlyElementsOf(ids);
    }

    @Test
    void onlyNonEurTransactionsReturnNoData() throws Exception {
        long outletId = merchants.outlet(merchants.merchant(organisationId, "Only USD"));
        transactions.add(sale(terminalIn(outletId), "2026-11-10T12:00", "10.00").withCurrency("USD"));
        long usdMerchant = jdbc.queryForObject("select id_merchant from outlet where id_outlet = ?", Long.class,
                outletId);

        expectError(request(ReportType.WEEKLY, FROM, TO, usdMerchant), 404, "NO_DATA");
    }

    @Test
    void selectionWithoutTransactionsReturnsNoData() throws Exception {
        expectError(request(ReportType.MONTHLY, "2026-01-01", "2026-02-28"), 404, "NO_DATA");
    }

    @Test
    void headerRowsAndTotalsAreTheSameOnEveryPageAndTotalsAreTheSumOfRows() throws Exception {
        ReportResponse first = report(weekly().param("pageSize", "3"));

        for (int page = 0; page <= 3; page++) {
            ReportResponse report = report(weekly().param("pageSize", "3").param("page", String.valueOf(page)));
            assertThat(report.header()).usingRecursiveComparison().ignoringFields("generatedAt")
                    .isEqualTo(first.header());
            assertThat(report.rows()).isEqualTo(first.rows());
            assertThat(report.totals()).isEqualTo(sumOf(report.rows()));
        }
    }

    @Test
    void readingAllPagesReturnsEveryTransactionExactlyOnce() throws Exception {
        long sameTimeFirst = transactions.add(sale(alphaTerminal, "2026-11-12T12:00", "1.00"));
        long sameTimeSecond = transactions.add(sale(betaTerminal, "2026-11-12T12:00", "2.00"));
        List<Long> read = new ArrayList<>();

        for (int page = 0; page < 4; page++) {
            read.addAll(ids(report(weekly().param("pageSize", "3").param("page", String.valueOf(page)))));
        }

        assertThat(read).doesNotHaveDuplicates().hasSize(listedIds.size() + 2)
                .containsAll(listedIds).containsSubsequence(sameTimeFirst, sameTimeSecond);
        assertThat(report(weekly().param("pageSize", "3").param("page", "4")).transactions().items()).isEmpty();
    }

    @Test
    void defaultPageSizeIs100AndLargerPageSizesAreCapped() throws Exception {
        for (int i = 0; i < 100; i++) {
            transactions.add(sale(alphaTerminal, "2026-11-20T08:00", "1.00"));
        }

        assertThat(report(weekly()).transactions().items()).hasSize(100);
        assertThat(report(weekly().param("pageSize", "500")).transactions().pageSize()).isEqualTo(100);
        assertThat(report(weekly().param("pageSize", "0")).transactions().pageSize()).isEqualTo(100);
    }

    @Test
    void amountsAlwaysHaveTwoDecimals() throws Exception {
        String body = body(user, weekly());

        assertThat(body).contains("\"gross\":10.00", "\"refunds\":0.00", "\"refunds\":5.00", "\"gross\":150.00");
    }

    @Test
    void responseHasOnlyMaskedCardNumbersAndNoRawData() throws Exception {
        transactions.add(sale(alphaTerminal, "2026-11-12T09:00", "3.00").withBrand(CardBrand.MASTERCARD)
                .withMaskedPan("535522******4321"));

        String body = body(user, weekly());

        assertThat(body).doesNotContainPattern(FULL_CARD_NUMBER).doesNotContain("raw_data", "rawData");
        assertThat(report(weekly()).transactions().items())
                .allSatisfy(item -> assertThat(item.maskedPan()).matches(MASKED_PAN));
    }

    @Test
    void requestWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(weekly())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void adminAndUserCanGenerateReports(UserRole role) throws Exception {
        TestUser viewer = fixtures.user(organisationId, role, UserStatus.ACTIVE);

        ReportResponse report = jsonMapper.readValue(body(viewer, weekly()), ReportResponse.class);

        assertThat(report.totals().transactionCount()).isEqualTo(5);
    }

    @Test
    void readingTransactionsWithTheCursorReturnsEveryTransactionOnceInReportOrder() throws Exception {
        long sameTimeFirst = transactions.add(sale(alphaTerminal, "2026-11-12T12:00", "1.00"));
        long sameTimeSecond = transactions.add(sale(betaTerminal, "2026-11-12T12:00", "2.00"));
        List<Long> expected = ids(report(weekly()));
        List<Long> read = new ArrayList<>();
        Long afterId = null;
        int requests = 0;

        do {
            MockHttpServletRequestBuilder request = weeklyTransactions().param("pageSize", "3");
            if (afterId != null) {
                request.param("afterId", String.valueOf(afterId));
            }
            ReportTransactionPageResponse page = transactionPage(request);
            read.addAll(page.items().stream().map(TransactionResponse::id).toList());
            afterId = page.nextAfterId();
            requests++;
        } while (afterId != null);

        assertThat(read).containsExactlyElementsOf(expected).containsSubsequence(sameTimeFirst, sameTimeSecond);
        assertThat(requests).isEqualTo((expected.size() + 2) / 3);
    }

    @Test
    void lastCursorPageHasNoNextAfterId() throws Exception {
        List<Long> all = ids(report(weekly()));

        ReportTransactionPageResponse last = transactionPage(weeklyTransactions()
                .param("afterId", String.valueOf(all.get(all.size() - 2))));

        assertThat(last.items()).extracting(TransactionResponse::id).containsExactly(all.getLast());
        assertThat(last.nextAfterId()).isNull();
    }

    @Test
    void cursorTransactionsUseTheOutletFilterAndMaskCardNumbers() throws Exception {
        ReportTransactionPageResponse page = transactionPage(weeklyTransactions()
                .param("outletIds", String.valueOf(beta)));

        assertThat(page.items()).hasSize(3)
                .allSatisfy(item -> assertThat(item.outletName()).isEqualTo("Beta"))
                .allSatisfy(item -> assertThat(item.maskedPan()).matches(MASKED_PAN));
    }

    @Test
    void cursorOfAnotherMerchantGivesAnEmptyPage() throws Exception {
        long otherMerchant = merchants.merchant(fixtures.organisation(), "Foreign merchant");
        long foreignTransaction = transactions.add(sale(terminalIn(merchants.outlet(otherMerchant)),
                "2026-11-01T00:00", "10.00"));

        ReportTransactionPageResponse page = transactionPage(weeklyTransactions()
                .param("afterId", String.valueOf(foreignTransaction)));

        assertThat(page.items()).isEmpty();
        assertThat(page.nextAfterId()).isNull();
    }

    @Test
    void cursorEndpointValidatesTheSelectionLikeTheReport() throws Exception {
        long foreignMerchant = merchants.merchant(fixtures.organisation(), "Foreign merchant");

        expectError(get(TRANSACTIONS_URL).param("merchantId", String.valueOf(foreignMerchant))
                .param("type", "WEEKLY").param("from", FROM).param("to", TO), 404, "NOT_FOUND");
        expectError(weeklyTransactions().param("outletIds", String.valueOf(Long.MAX_VALUE)), 404, "NOT_FOUND");
        expectError(get(TRANSACTIONS_URL).param("merchantId", String.valueOf(merchantId))
                .param("type", "WEEKLY").param("from", TO).param("to", FROM), 400, "INVALID_PERIOD");
    }

    @Test
    void emptyCursorSelectionIsAnEmptyPageNotNoData() throws Exception {
        ReportTransactionPageResponse page = transactionPage(get(TRANSACTIONS_URL)
                .param("merchantId", String.valueOf(merchantId)).param("type", "MONTHLY")
                .param("from", "2026-01-01").param("to", "2026-02-28"));

        assertThat(page.items()).isEmpty();
        assertThat(page.nextAfterId()).isNull();
    }

    @Test
    void cursorRequestWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(weeklyTransactions())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    private MockHttpServletRequestBuilder weeklyTransactions() {
        return get(TRANSACTIONS_URL).param("merchantId", String.valueOf(merchantId)).param("type", "WEEKLY")
                .param("from", FROM).param("to", TO);
    }

    private ReportTransactionPageResponse transactionPage(MockHttpServletRequestBuilder request) throws Exception {
        return jsonMapper.readValue(body(user, request), ReportTransactionPageResponse.class);
    }

    private void addFourWeeksOfTransactions() {
        transactions.add(sale(alphaTerminal, "2026-11-01T23:30", "100.00"));
        listed(sale(alphaTerminal, "2026-11-02T00:30", "10.00"));
        listed(sale(betaTerminal, "2026-11-05T12:00", "20.00"));
        listed(sale(alphaTerminal, "2026-11-10T12:00", "30.00"));
        transactions.add(sale(alphaTerminal, "2026-11-10T13:00", "99.00").withCurrency("USD"));
        listed(sale(alphaTerminal, "2026-11-11T12:00", "-5.00").withType(TransactionType.REFUND)
                .withStatus(TransactionStatus.REFUNDED));
        listed(sale(alphaTerminal, "2026-11-17T12:00", "7.00").withStatus(TransactionStatus.DECLINED));
        listed(sale(betaTerminal, "2026-11-18T12:00", "40.00").withType(TransactionType.SALE_WITH_INSTALLMENTS));
        listed(sale(betaTerminal, "2026-11-25T12:00", "-20.00").withType(TransactionType.STORNO)
                .withStatus(TransactionStatus.CANCELLED));
        listed(sale(alphaTerminal, "2026-11-29T23:30", "50.00"));
        transactions.add(sale(alphaTerminal, "2026-11-30T00:30", "100.00"));
    }

    private void listed(TestTransaction transaction) {
        listedIds.add(transactions.add(transaction));
    }

    private TestTransaction sale(long terminalId, String zagrebTime, String amount) {
        Instant at = LocalDateTime.parse(zagrebTime).atZone(ZAGREB).toInstant();
        return TestTransaction.approvedEurSale(terminalId, acquirer, at, amount);
    }

    private long terminalIn(long outletId) {
        merchants.terminal(outletId);
        return jdbc.queryForObject("select max(id_terminal) from terminal where id_outlet = ?", Long.class, outletId);
    }

    private MockHttpServletRequestBuilder weekly() {
        return request(ReportType.WEEKLY, FROM, TO);
    }

    private MockHttpServletRequestBuilder weeklyWith(String name, String value) {
        Map<String, String> params = new LinkedHashMap<>(Map.of("merchantId", String.valueOf(merchantId),
                "type", ReportType.WEEKLY.name(), "from", FROM, "to", TO));
        params.remove(name);
        if (value != null) {
            params.put(name, value);
        }
        MockHttpServletRequestBuilder request = get(URL);
        params.forEach(request::param);
        return request;
    }

    private MockHttpServletRequestBuilder request(ReportType type, String from, String to) {
        return request(type, from, to, merchantId);
    }

    private static MockHttpServletRequestBuilder request(ReportType type, String from, String to, long merchant) {
        return get(URL).param("merchantId", String.valueOf(merchant)).param("type", type.name())
                .param("from", from).param("to", to);
    }

    private ReportResponse report(MockHttpServletRequestBuilder request) throws Exception {
        return jsonMapper.readValue(body(user, request), ReportResponse.class);
    }

    private String body(TestUser viewer, MockHttpServletRequestBuilder request) throws Exception {
        return performAs(viewer, request).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private void expectError(MockHttpServletRequestBuilder request, int httpStatus, String code) throws Exception {
        performAs(user, request)
                .andExpect(status().is(httpStatus))
                .andExpect(jsonPath("$.code").value(code));
    }

    private static List<Long> ids(ReportResponse report) {
        return report.transactions().items().stream().map(TransactionResponse::id).toList();
    }

    private static ReportTotalsResponse sumOf(List<ReportRowResponse> rows) {
        return new ReportTotalsResponse(
                rows.stream().mapToLong(ReportRowResponse::transactionCount).sum(),
                rows.stream().mapToLong(ReportRowResponse::refundCount).sum(),
                rows.stream().map(ReportRowResponse::gross).reduce(amount("0.00"), BigDecimal::add),
                rows.stream().map(ReportRowResponse::refunds).reduce(amount("0.00"), BigDecimal::add),
                "EUR");
    }

    private static ReportOutletResponse outlet(long id, String name) {
        return new ReportOutletResponse(id, name);
    }

    private static ReportRowResponse row(String start, String end, ReportOutletResponse outlet, long count,
                                         long refundCount, String gross, String refunds) {
        return new ReportRowResponse(LocalDate.parse(start), LocalDate.parse(end), outlet, count, refundCount,
                amount(gross), amount(refunds));
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }
}

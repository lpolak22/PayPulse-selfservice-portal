package com.example.paypulse.repository.report;

import com.example.paypulse.repository.transaction.TransactionRowMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportSqlTest {

    private static final ReportWhereClause ALL_OUTLETS = where(List.of());
    private static final ReportWhereClause SOME_OUTLETS = where(List.of(3L, 5L));

    @Test
    void allQueriesShareScopeRangeAndEurConditions() {
        assertThat(allQueries(ALL_OUTLETS)).allSatisfy(sql -> assertThat(sql).contains(
                "WHERE m.id_organisation = :organisationId",
                "AND o.id_merchant = :merchantId",
                "t.transaction_at >= :start",
                "t.transaction_at < :end",
                "AND (" + ReportRules.LISTED_TRANSACTION + ")"));
    }

    @Test
    void allQueriesUseStoredTransactionAtNotTxTime() {
        assertThat(allQueries(ALL_OUTLETS)).allSatisfy(sql -> assertThat(sql).doesNotContain("tx_time"));
    }

    @Test
    void outletFilterIsAddedToAllQueriesBeforeGroupingAndOrdering() {
        assertThat(ReportSql.rows(SOME_OUTLETS)).contains(SOME_OUTLETS.sql() + " GROUP BY ");
        assertThat(ReportSql.count(SOME_OUTLETS)).endsWith(SOME_OUTLETS.sql());
        assertThat(ReportSql.page(SOME_OUTLETS)).contains(SOME_OUTLETS.sql() + " ORDER BY ");
    }

    @Test
    void rowsGroupByZagrebPeriodAndOutlet() {
        assertThat(ReportSql.rows(ALL_OUTLETS))
                .contains("date_trunc(CAST(:unit AS text), t.transaction_at AT TIME ZONE CAST(:zone AS text))"
                        + " AS period_start")
                .contains(" GROUP BY period_start, o.id_outlet, o.name");
    }

    @Test
    void rowsUseCountedAndRefundRules() {
        assertThat(ReportSql.rows(ALL_OUTLETS))
                .contains("COUNT(*) FILTER (WHERE (" + ReportRules.COUNTED_TRANSACTION + ")) AS transaction_count")
                .contains("SUM(t.amount) FILTER (WHERE (" + ReportRules.COUNTED_TRANSACTION + "))")
                .contains("COUNT(*) FILTER (WHERE (" + ReportRules.REFUND_TRANSACTION + ")) AS refund_count")
                .contains("SUM(ABS(t.amount)) FILTER (WHERE (" + ReportRules.REFUND_TRANSACTION + "))");
    }

    @Test
    void refundsAreRefundedRefundTransactionsInEur() {
        assertThat(ReportRules.REFUND_TRANSACTION)
                .contains("t.status = 'REFUNDED'", "t.raw_data ->> 'type' = 'REFUND'", "t.currency = 'EUR'");
    }

    @Test
    void rowsSkipPairsWithoutCountedOrRefundData() {
        assertThat(ReportSql.rows(ALL_OUTLETS)).contains(" HAVING COUNT(*) FILTER (WHERE ("
                + ReportRules.COUNTED_TRANSACTION + ") OR (" + ReportRules.REFUND_TRANSACTION + ")) > 0");
    }

    @Test
    void rowsAreOrderedByPeriodThenOutletNameAndId() {
        assertThat(ReportSql.rows(ALL_OUTLETS)).endsWith(" ORDER BY period_start, o.name, o.id_outlet");
    }

    @Test
    void countHasNoOrderOrLimit() {
        assertThat(ReportSql.count(ALL_OUTLETS)).startsWith("SELECT COUNT(*)")
                .doesNotContain("ORDER BY", "LIMIT", "OFFSET", "GROUP BY");
    }

    @Test
    void pageOrdersByTimeThenIdAscending() {
        assertThat(ReportSql.page(ALL_OUTLETS))
                .endsWith(" ORDER BY t.transaction_at ASC, t.id_transaction ASC LIMIT :limit OFFSET :offset");
    }

    @Test
    void pageSelectsTheTransactionSearchColumnsAndNeverWholeRawData() {
        String sql = ReportSql.page(ALL_OUTLETS);
        String selectList = sql.substring(0, sql.indexOf(" FROM "));

        assertThat(sql).startsWith(TransactionRowMapper.SELECT_COLUMNS);
        assertThat(selectList).contains("t.raw_data ->> 'masked_pan' AS masked_pan")
                .doesNotContainPattern("t\\.raw_data\\s+AS")
                .doesNotContainPattern("t\\.raw_data\\s*,")
                .doesNotContain("'pan'", "card_number");
    }

    @Test
    void transactionsAfterCursorContinueAfterTheCursorTransactionOfTheMerchant() {
        assertThat(ReportSql.transactionsAfter(SOME_OUTLETS, true))
                .startsWith(TransactionRowMapper.SELECT_COLUMNS)
                .contains(SOME_OUTLETS.sql() + " AND (t.transaction_at, t.id_transaction) > (")
                .contains("WHERE c.id_transaction = :afterId", "AND co.id_merchant = :merchantId")
                .endsWith(" ORDER BY t.transaction_at ASC, t.id_transaction ASC LIMIT :limit")
                .doesNotContain("OFFSET", "GROUP BY");
    }

    @Test
    void transactionsWithoutCursorStartAtTheOldest() {
        assertThat(ReportSql.transactionsAfter(ALL_OUTLETS, false))
                .doesNotContain(":afterId")
                .endsWith(" ORDER BY t.transaction_at ASC, t.id_transaction ASC LIMIT :limit");
    }

    private static List<String> allQueries(ReportWhereClause where) {
        return List.of(ReportSql.rows(where), ReportSql.count(where), ReportSql.page(where),
                ReportSql.transactionsAfter(where, true), ReportSql.transactionsAfter(where, false));
    }

    private static ReportWhereClause where(List<Long> outletIds) {
        return ReportWhereClause.of(new ReportQuery(1L, 2L, outletIds, "week", ReportRules.ZONE,
                Instant.EPOCH, Instant.EPOCH.plusSeconds(60), 100, 0));
    }
}

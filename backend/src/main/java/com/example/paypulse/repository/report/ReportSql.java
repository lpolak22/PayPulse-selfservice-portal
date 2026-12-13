package com.example.paypulse.repository.report;

import com.example.paypulse.repository.transaction.TransactionRowMapper;

final class ReportSql {

    private static final String COUNTED = "(" + ReportRules.COUNTED_TRANSACTION + ")";
    private static final String REFUND = "(" + ReportRules.REFUND_TRANSACTION + ")";

    private static final String SELECT_ROWS = """
            SELECT date_trunc(CAST(:unit AS text), t.transaction_at AT TIME ZONE CAST(:zone AS text)) AS period_start,
                   o.id_outlet AS outlet_id,
                   o.name AS outlet_name,
                   COUNT(*) FILTER (WHERE %1$s) AS transaction_count,
                   COALESCE(SUM(t.amount) FILTER (WHERE %1$s), 0) AS gross,
                   COUNT(*) FILTER (WHERE %2$s) AS refund_count,
                   COALESCE(SUM(ABS(t.amount)) FILTER (WHERE %2$s), 0) AS refunds
            """.formatted(COUNTED, REFUND);

    private static final String SELECT_COUNT = "SELECT COUNT(*)";

    private static final String MERCHANT_TRANSACTIONS_IN_RANGE = """
             FROM transaction t
             JOIN terminal te ON te.id_terminal = t.id_terminal
             JOIN outlet o ON o.id_outlet = te.id_outlet
             JOIN merchant m ON m.id_merchant = o.id_merchant
             WHERE m.id_organisation = :organisationId
               AND o.id_merchant = :merchantId
               AND t.transaction_at >= :start
               AND t.transaction_at < :end
               AND (%s)
            """.formatted(ReportRules.LISTED_TRANSACTION);

    private static final String AFTER_CURSOR = """
             AND (t.transaction_at, t.id_transaction) > (
                 SELECT c.transaction_at, c.id_transaction
                   FROM transaction c
                   JOIN terminal ct ON ct.id_terminal = c.id_terminal
                   JOIN outlet co ON co.id_outlet = ct.id_outlet
                  WHERE c.id_transaction = :afterId
                    AND co.id_merchant = :merchantId)
            """;

    private static final String IN_TIME_ORDER = " ORDER BY t.transaction_at ASC, t.id_transaction ASC";

    private ReportSql() {
    }

    static String rows(ReportWhereClause where) {
        return SELECT_ROWS + MERCHANT_TRANSACTIONS_IN_RANGE + where.sql()
                + " GROUP BY period_start, o.id_outlet, o.name"
                + " HAVING COUNT(*) FILTER (WHERE " + COUNTED + " OR " + REFUND + ") > 0"
                + " ORDER BY period_start, o.name, o.id_outlet";
    }

    static String count(ReportWhereClause where) {
        return SELECT_COUNT + MERCHANT_TRANSACTIONS_IN_RANGE + where.sql();
    }

    static String page(ReportWhereClause where) {
        return TransactionRowMapper.SELECT_COLUMNS + MERCHANT_TRANSACTIONS_IN_RANGE + where.sql()
                + IN_TIME_ORDER
                + " LIMIT :limit OFFSET :offset";
    }

    static String transactionsAfter(ReportWhereClause where, boolean afterCursor) {
        return TransactionRowMapper.SELECT_COLUMNS + MERCHANT_TRANSACTIONS_IN_RANGE + where.sql()
                + (afterCursor ? AFTER_CURSOR : "")
                + IN_TIME_ORDER
                + " LIMIT :limit";
    }
}

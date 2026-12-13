package com.example.paypulse.repository.report;

import com.example.paypulse.repository.transaction.TransactionRow;
import com.example.paypulse.repository.transaction.TransactionRowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class JdbcReportRepository implements ReportRepository {

    private static final TransactionRowMapper TRANSACTION_ROW_MAPPER = new TransactionRowMapper();

    private final JdbcClient jdbcClient;

    public JdbcReportRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<ReportRowData> findRows(ReportQuery query) {
        ReportWhereClause where = ReportWhereClause.of(query);
        return jdbcClient.sql(ReportSql.rows(where))
                .params(where.params())
                .param("unit", query.unit())
                .param("zone", query.zone().getId())
                .query((rs, rowNum) -> toRowData(rs))
                .list();
    }

    @Override
    public long countTransactions(ReportQuery query) {
        ReportWhereClause where = ReportWhereClause.of(query);
        return jdbcClient.sql(ReportSql.count(where))
                .params(where.params())
                .query(Long.class)
                .single();
    }

    @Override
    public List<TransactionRow> findTransactionPage(ReportQuery query) {
        ReportWhereClause where = ReportWhereClause.of(query);
        return jdbcClient.sql(ReportSql.page(where))
                .params(where.params())
                .param("limit", query.limit())
                .param("offset", query.offset())
                .query(TRANSACTION_ROW_MAPPER)
                .list();
    }

    @Override
    public List<TransactionRow> findTransactionsAfter(ReportQuery query, Long afterId) {
        ReportWhereClause where = ReportWhereClause.of(query);
        JdbcClient.StatementSpec statement = jdbcClient.sql(ReportSql.transactionsAfter(where, afterId != null))
                .params(where.params())
                .param("limit", query.limit());
        if (afterId != null) {
            statement = statement.param("afterId", afterId);
        }
        return statement.query(TRANSACTION_ROW_MAPPER).list();
    }

    private static ReportRowData toRowData(ResultSet rs) throws SQLException {
        return new ReportRowData(
                rs.getObject("period_start", LocalDateTime.class).toLocalDate(),
                rs.getLong("outlet_id"),
                rs.getString("outlet_name"),
                rs.getLong("transaction_count"),
                rs.getBigDecimal("gross"),
                rs.getLong("refund_count"),
                rs.getBigDecimal("refunds")
        );
    }
}

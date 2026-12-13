package com.example.paypulse.repository.transaction;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcTransactionSearchRepository implements TransactionSearchRepository {

    private static final TransactionRowMapper ROW_MAPPER = new TransactionRowMapper();

    private final JdbcClient jdbcClient;

    public JdbcTransactionSearchRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<TransactionRow> findPage(TransactionSearchQuery query) {
        TransactionWhereClause where = TransactionWhereClause.of(query);
        return jdbcClient.sql(TransactionSearchSql.page(where, query.sortField(), query.direction()))
                .params(where.params())
                .param("limit", query.limit())
                .param("offset", query.offset())
                .query(ROW_MAPPER)
                .list();
    }

    @Override
    public long count(TransactionSearchQuery query) {
        TransactionWhereClause where = TransactionWhereClause.of(query);
        return jdbcClient.sql(TransactionSearchSql.count(where))
                .params(where.params())
                .query(Long.class)
                .single();
    }
}

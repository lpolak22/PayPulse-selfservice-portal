package com.example.paypulse.repository.transaction;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;

public final class TransactionRowMapper implements RowMapper<TransactionRow> {

    public static final String SELECT_COLUMNS = """
            SELECT t.id_transaction AS id,
                   t.transaction_at AS transaction_at,
                   t.amount AS amount,
                   t.currency AS currency,
                   t.status AS status,
                   t.raw_data ->> 'type' AS type,
                   t.raw_data ->> 'card_brand' AS card_brand,
                   t.raw_data ->> 'masked_pan' AS masked_pan,
                   t.raw_data ->> 'sales_channel' AS sales_channel,
                   o.name AS outlet_name,
                   te.terminal_id AS terminal_id,
                   t.raw_data ->> 'auth_code' AS auth_code,
                   t.raw_data ->> 'rrn' AS rrn
            """;

    @Override
    public TransactionRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new TransactionRow(
                rs.getLong("id"),
                rs.getObject("transaction_at", OffsetDateTime.class).toInstant(),
                rs.getBigDecimal("amount"),
                rs.getString("currency"),
                rs.getString("status"),
                rs.getString("type"),
                rs.getString("card_brand"),
                rs.getString("masked_pan"),
                rs.getString("sales_channel"),
                rs.getString("outlet_name"),
                rs.getString("terminal_id"),
                rs.getString("auth_code"),
                rs.getString("rrn")
        );
    }
}

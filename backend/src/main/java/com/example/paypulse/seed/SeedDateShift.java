package com.example.paypulse.seed;

import com.example.paypulse.seed.generator.TransactionFactory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class SeedDateShift {

    private static final String SHIFT_SEED_TRANSACTIONS = """
            WITH shift AS (
                SELECT make_interval(secs => floor(extract(epoch FROM CAST(? AS timestamptz))
                                                   - extract(epoch FROM max(transaction_at)))) AS distance
                FROM transaction
                WHERE source_id LIKE ?
            ),
            moved AS (
                SELECT t.id_transaction, (t.transaction_at + s.distance) AT TIME ZONE 'Europe/Zagreb' AS local_time,
                       (t.transaction_at + s.distance) AT TIME ZONE 'UTC' AS utc_time
                FROM transaction t, shift s
                WHERE t.source_id LIKE ? AND s.distance > INTERVAL '0'
            )
            UPDATE transaction t
            SET raw_data = jsonb_set(t.raw_data, '{transaction_at}', to_jsonb(
                    to_char(m.local_time, 'YYYY-MM-DD"T"HH24:MI:SS') || to_char(m.local_time - m.utc_time, '"+"HH24:MI')))
            FROM moved m
            WHERE t.id_transaction = m.id_transaction
            """;

    private final JdbcOperations jdbc;

    public SeedDateShift(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    public int moveNewestTo(Instant now) {
        String seedSourceIds = TransactionFactory.SOURCE_ID_PREFIX + "%";
        return jdbc.update(SHIFT_SEED_TRANSACTIONS, OffsetDateTime.ofInstant(now, ZoneOffset.UTC),
                seedSourceIds, seedSourceIds);
    }

    public static void main(String[] args) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                env("SPRING_DATASOURCE_URL", "jdbc:postgresql://localhost:5432/paypulse_db"),
                env("SPRING_DATASOURCE_USERNAME", "postgres"),
                env("SPRING_DATASOURCE_PASSWORD", ""));
        int moved = new SeedDateShift(new JdbcTemplate(dataSource)).moveNewestTo(Instant.now());
        System.out.println(moved == 0
                ? "Seed transactions are already up to date."
                : "Moved " + moved + " seed transactions, the newest one is now.");
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}

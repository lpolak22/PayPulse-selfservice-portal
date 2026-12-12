package com.example.paypulse.seed;

import com.example.paypulse.support.ApiIntegrationTest;
import com.example.paypulse.support.TransactionFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SeedDateShiftApiTest extends ApiIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-12-15T07:30:00Z");

    private long terminalId;
    private long acquirerId;

    @BeforeEach
    void createTerminal() {
        TransactionFixtures transactions = new TransactionFixtures(jdbc);
        terminalId = transactions.terminal(fixtures.organisation());
        acquirerId = transactions.acquirer();
        jdbc.update("delete from transaction where source_id like 'SEED-TXN-%'");
    }

    @Test
    void newestSeedTransactionMovesToNowAndTheOthersKeepTheirDistance() {
        insert("SEED-TXN-1", "2026-12-10T08:00:00+01:00");
        insert("SEED-TXN-2", "2026-12-09T08:00:00+01:00");

        int moved = new SeedDateShift(jdbc).moveNewestTo(NOW);

        assertThat(moved).isEqualTo(2);
        assertThat(rawTime("SEED-TXN-1")).isEqualTo("2026-12-15T08:30:00+01:00");
        assertThat(rawTime("SEED-TXN-2")).isEqualTo("2026-12-14T08:30:00+01:00");
        assertThat(storedTime("SEED-TXN-1")).isEqualTo(NOW);
    }

    @Test
    void summerTransactionsKeepTheSummerOffset() {
        insert("SEED-TXN-1", "2026-12-10T08:00:00+01:00");
        insert("SEED-TXN-2", "2026-06-05T08:00:00+02:00");

        new SeedDateShift(jdbc).moveNewestTo(NOW);

        assertThat(rawTime("SEED-TXN-2")).isEqualTo("2026-06-10T08:30:00+02:00");
    }

    @Test
    void transactionsFromSevenPayStayWhereTheyAre() {
        insert("SEED-TXN-1", "2026-12-10T08:00:00+01:00");
        insert("7PAY-42", "2026-12-10T08:00:00+01:00");

        new SeedDateShift(jdbc).moveNewestTo(NOW);

        assertThat(rawTime("7PAY-42")).isEqualTo("2026-12-10T08:00:00+01:00");
    }

    @Test
    void upToDateSeedIsNotMoved() {
        insert("SEED-TXN-1", "2026-12-15T08:30:00+01:00");

        assertThat(new SeedDateShift(jdbc).moveNewestTo(NOW)).isZero();
        assertThat(rawTime("SEED-TXN-1")).isEqualTo("2026-12-15T08:30:00+01:00");
    }

    private void insert(String sourceId, String transactionAt) {
        jdbc.update("""
                insert into transaction (id_terminal, id_acquirer, source_id, amount, currency, status, raw_data)
                values (?, ?, ?, 10.00, 'EUR', 'APPROVED', jsonb_build_object(
                    'transaction_at', cast(? as text), 'type', 'SALE', 'card_brand', 'VISA',
                    'sales_channel', 'POS', 'masked_pan', '411111******1111'))
                """, terminalId, acquirerId, sourceId, transactionAt);
    }

    private String rawTime(String sourceId) {
        return jdbc.queryForObject("select raw_data ->> 'transaction_at' from transaction where source_id = ?",
                String.class, sourceId);
    }

    private Instant storedTime(String sourceId) {
        return jdbc.queryForObject("select transaction_at from transaction where source_id = ?",
                OffsetDateTime.class, sourceId).toInstant();
    }
}

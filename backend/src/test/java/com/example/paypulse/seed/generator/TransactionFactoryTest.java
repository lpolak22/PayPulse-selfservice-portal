package com.example.paypulse.seed.generator;

import com.example.paypulse.model.Acquirer;
import com.example.paypulse.model.Terminal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionFactoryTest {

    private final TransactionFactory factory = new TransactionFactory();

    private SeedTransaction createdAt(LocalDateTime time) {
        Terminal terminal = new Terminal();
        terminal.setIdTerminal(11L);
        Acquirer acquirer = new Acquirer();
        acquirer.setIdAcquirer(22L);
        return factory.create(new Random(1), 5, List.of(terminal), List.of(acquirer), time, time);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-01-15T10:00, 2026-01-15T10:00:00+01:00",
            "2026-07-15T10:00, 2026-07-15T10:00:00+02:00"
    })
    void transactionTimeIsWrittenWithTheZagrebOffset(LocalDateTime time, String expected) {
        assertThat(createdAt(time).rawData()).containsEntry("transaction_at", expected);
    }

    @Test
    void transactionUsesTheGivenTerminalAcquirerAndSequence() {
        SeedTransaction transaction = createdAt(LocalDateTime.of(2026, 3, 1, 12, 0));

        assertThat(transaction.terminalId()).isEqualTo(11L);
        assertThat(transaction.acquirerId()).isEqualTo(22L);
        assertThat(transaction.sourceId()).isEqualTo(TransactionFactory.SOURCE_ID_PREFIX + 5);
        assertThat(transaction.currency()).isEqualTo("EUR");
    }

    @Test
    void transactionTimeStaysInsideTheRange() {
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 0, 0);
        LocalDateTime end = start.plusDays(7);
        Terminal terminal = new Terminal();
        terminal.setIdTerminal(1L);
        Acquirer acquirer = new Acquirer();
        acquirer.setIdAcquirer(1L);
        Random random = new Random(42);

        for (int i = 0; i < 50; i++) {
            SeedTransaction transaction = factory.create(random, i, List.of(terminal), List.of(acquirer), start, end);
            String at = (String) transaction.rawData().get("transaction_at");
            LocalDateTime time = LocalDateTime.parse(at.substring(0, 19));
            assertThat(time).isBetween(start, end);
        }
    }

    @ParameterizedTest
    @CsvSource({"0, SALE", "79, SALE", "80, SALE_WITH_INSTALLMENTS", "87, SALE_WITH_INSTALLMENTS", "88, REFUND",
            "93, REFUND", "94, STORNO", "97, STORNO", "98, TECHNICAL_REVERSAL", "99, TECHNICAL_REVERSAL"})
    void typeFollowsTheSharesOfARealTerminal(int percentile, String expected) {
        assertThat(TransactionFactory.typeFor(percentile)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"SALE, 0, APPROVED", "SALE, 85, APPROVED", "SALE, 86, DECLINED",
            "SALE_WITH_INSTALLMENTS, 10, APPROVED", "SALE_WITH_INSTALLMENTS, 99, DECLINED",
            "REFUND, 0, REFUNDED", "STORNO, 0, CANCELLED", "TECHNICAL_REVERSAL, 99, CANCELLED"})
    void statusMatchesTheTransactionType(String type, int percentile, String expected) {
        assertThat(TransactionFactory.statusFor(type, percentile)).isEqualTo(expected);
    }

    @Test
    void mostSalesAreApprovedLikeOnTheDashboard() {
        Map<String, Integer> statuses = new HashMap<>();
        Random random = new Random(7);
        LocalDateTime start = LocalDateTime.of(2026, 3, 1, 0, 0);
        Terminal terminal = new Terminal();
        terminal.setIdTerminal(1L);
        Acquirer acquirer = new Acquirer();
        acquirer.setIdAcquirer(1L);

        for (int i = 0; i < 10_000; i++) {
            SeedTransaction transaction = factory.create(random, i, List.of(terminal), List.of(acquirer),
                    start, start.plusDays(30));
            statuses.merge(transaction.status(), 1, Integer::sum);
        }

        double approved = statuses.getOrDefault("APPROVED", 0);
        double successRate = approved / (approved + statuses.getOrDefault("DECLINED", 0));
        assertThat(successRate).isBetween(0.83, 0.89);
        assertThat(approved / 10_000).isBetween(0.72, 0.80);
    }
}

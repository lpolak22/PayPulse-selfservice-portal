package com.example.paypulse.repository.report;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

class ReportWhereClauseTest {

    private static final long ORGANISATION_ID = 42L;
    private static final long MERCHANT_ID = 7L;
    private static final Instant START = Instant.parse("2026-11-01T23:00:00Z");
    private static final Instant END = Instant.parse("2026-11-29T23:00:00Z");

    @Test
    void withoutOutletIdsOnlyScopeAndRangeAreBound() {
        ReportWhereClause where = ReportWhereClause.of(query(List.of()));

        assertThat(where.sql()).isEmpty();
        assertThat(where.params()).containsOnly(
                entry("organisationId", ORGANISATION_ID),
                entry("merchantId", MERCHANT_ID),
                entry("start", OffsetDateTime.parse("2026-11-01T23:00:00Z")),
                entry("end", OffsetDateTime.parse("2026-11-29T23:00:00Z")));
        assertThat(((OffsetDateTime) where.params().get("start")).getOffset()).isEqualTo(ZoneOffset.UTC);
    }

    @Test
    void outletIdsUseInListWithoutDuplicates() {
        ReportWhereClause where = ReportWhereClause.of(query(List.of(3L, 5L, 3L)));

        assertThat(where.sql()).isEqualTo(" AND o.id_outlet IN (:outletIds)");
        assertThat(where.params()).containsEntry("outletIds", List.of(3L, 5L));
    }

    private static ReportQuery query(List<Long> outletIds) {
        return new ReportQuery(ORGANISATION_ID, MERCHANT_ID, outletIds, "week", ReportRules.ZONE, START, END, 100, 0);
    }
}

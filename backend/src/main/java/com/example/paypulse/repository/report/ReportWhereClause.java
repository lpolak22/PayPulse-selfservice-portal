package com.example.paypulse.repository.report;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

final class ReportWhereClause {

    private static final String OUTLET_FILTER = " AND o.id_outlet IN (:outletIds)";

    private final String sql;
    private final Map<String, Object> params;

    private ReportWhereClause(String sql, Map<String, Object> params) {
        this.sql = sql;
        this.params = Map.copyOf(params);
    }

    static ReportWhereClause of(ReportQuery query) {
        Map<String, Object> params = new HashMap<>();
        params.put("organisationId", query.organisationId());
        params.put("merchantId", query.merchantId());
        params.put("start", utc(query.start()));
        params.put("end", utc(query.end()));
        if (query.outletIds().isEmpty()) {
            return new ReportWhereClause("", params);
        }
        params.put("outletIds", query.outletIds());
        return new ReportWhereClause(OUTLET_FILTER, params);
    }

    String sql() {
        return sql;
    }

    Map<String, Object> params() {
        return params;
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}

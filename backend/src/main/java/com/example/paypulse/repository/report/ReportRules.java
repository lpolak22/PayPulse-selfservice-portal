package com.example.paypulse.repository.report;

import com.example.paypulse.repository.dashboard.DashboardRules;

import java.time.ZoneId;

public final class ReportRules {

    public static final ZoneId ZONE = ZoneId.of("Europe/Zagreb");
    public static final String CURRENCY = "EUR";
    public static final int DEFAULT_PAGE_SIZE = 100;
    public static final int AMOUNT_SCALE = 2;

    public static final int MAX_MONTHS_DAILY = 3;
    public static final int MAX_MONTHS_WEEKLY = 13;
    public static final int MAX_MONTHS_MONTHLY = 13;

    private static final String APPROVED_REFUND = "t.status = 'REFUNDED' AND t.raw_data ->> 'type' = 'REFUND'";

    public static final String LISTED_TRANSACTION = DashboardRules.EUR_TRANSACTION;
    public static final String COUNTED_TRANSACTION = DashboardRules.COUNTED_TRANSACTION;
    public static final String REFUND_TRANSACTION = "(" + APPROVED_REFUND + ") AND " + DashboardRules.EUR_TRANSACTION;

    private ReportRules() {
    }
}

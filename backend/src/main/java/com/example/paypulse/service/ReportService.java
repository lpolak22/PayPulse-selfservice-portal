package com.example.paypulse.service;

import com.example.paypulse.dto.common.PageQuery;
import com.example.paypulse.dto.report.ReportCriteria;
import com.example.paypulse.dto.report.ReportResponse;
import com.example.paypulse.dto.report.ReportTransactionPageResponse;

public interface ReportService {

    ReportResponse getReport(ReportCriteria criteria, PageQuery pageQuery);

    ReportTransactionPageResponse getTransactions(ReportCriteria criteria, Long afterId, int pageSize);
}

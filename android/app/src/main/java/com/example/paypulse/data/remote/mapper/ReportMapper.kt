package com.example.paypulse.data.remote.mapper

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportAmounts
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportHeader
import com.example.paypulse.core.report.ReportMerchant
import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportRow
import com.example.paypulse.core.report.ReportTotals
import com.example.paypulse.core.report.ReportTransaction
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.data.remote.dto.ReportHeaderDto
import com.example.paypulse.data.remote.dto.ReportOutletDto
import com.example.paypulse.data.remote.dto.ReportResponseDto
import com.example.paypulse.data.remote.dto.ReportRowDto
import com.example.paypulse.data.remote.dto.ReportTotalsDto
import com.example.paypulse.data.remote.dto.TransactionDto
import java.time.Instant
import java.time.LocalDate

fun ReportResponseDto.toReport(filter: ReportFilter, transactions: List<TransactionDto>): Report = Report(
    header = header.toReportHeader(filter),
    rows = rows.map { it.toReportRow() },
    totals = totals.toReportTotals(),
    transactions = transactions.map { it.toReportTransaction() }
)

private fun ReportHeaderDto.toReportHeader(filter: ReportFilter): ReportHeader = ReportHeader(
    type = ReportType.valueOf(type),
    merchant = ReportMerchant(id = merchant.id, name = merchant.name),
    period = ReportPeriod(LocalDate.parse(period.from), LocalDate.parse(period.to)),
    outlets = if (filter.allOutlets) emptyList() else outlets.map { it.toReportOutlet() },
    generatedAt = Instant.parse(generatedAt)
)

private fun ReportOutletDto.toReportOutlet(): ReportOutlet = ReportOutlet(id = id, name = name)

private fun ReportRowDto.toReportRow(): ReportRow = ReportRow(
    period = ReportPeriod(LocalDate.parse(periodStart), LocalDate.parse(periodEnd)),
    outlet = outlet.toReportOutlet(),
    amounts = ReportAmounts(
        saleCount = transactionCount.toInt(),
        refundCount = refundCount.toInt(),
        gross = gross,
        refunds = refunds
    )
)

private fun ReportTotalsDto.toReportTotals(): ReportTotals = ReportTotals(
    amounts = ReportAmounts(
        saleCount = transactionCount.toInt(),
        refundCount = refundCount.toInt(),
        gross = gross,
        refunds = refunds
    ),
    currency = currency
)

private fun TransactionDto.toReportTransaction(): ReportTransaction = ReportTransaction(
    id = id,
    transactionAt = Instant.parse(transactionAt),
    outletName = outletName.orEmpty(),
    terminalId = terminalId,
    cardBrand = cardBrand.orEmpty(),
    maskedPan = maskedPan,
    type = type.orEmpty(),
    status = status.orEmpty(),
    amount = amount,
    currency = currency.orEmpty(),
    authCode = authCode,
    rrn = rrn
)

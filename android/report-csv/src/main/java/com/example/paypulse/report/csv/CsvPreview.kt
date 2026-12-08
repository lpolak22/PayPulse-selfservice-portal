package com.example.paypulse.report.csv

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.paypulse.core.report.Report

private const val MAX_PREVIEW_ROWS = 50
private val CELL_WIDTH = 132.dp

@Composable
internal fun CsvPreview(report: Report, modifier: Modifier = Modifier) {
    val transactions = remember(report) { CsvTables.transactions(report) }
    val summary = remember(report) { CsvTables.summary(report) }
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle(stringResource(R.string.csv_preview_transactions, transactions.rows.size))
        TransactionsTable(transactions)
        SectionTitle(stringResource(R.string.csv_preview_summary))
        CsvTableView(summary)
    }
}

@Composable
private fun TransactionsTable(table: CsvTable) {
    if (table.rows.isEmpty()) {
        Text(stringResource(R.string.csv_preview_no_transactions), style = MaterialTheme.typography.bodyMedium)
        return
    }
    CsvTableView(table.firstRows(MAX_PREVIEW_ROWS))
    if (table.rows.size > MAX_PREVIEW_ROWS) {
        Text(
            text = stringResource(R.string.csv_preview_more, MAX_PREVIEW_ROWS, table.rows.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
}

@Composable
private fun CsvTableView(table: CsvTable) {
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        CsvRow(table.header, isHeader = true)
        table.rows.forEach { cells ->
            HorizontalDivider(Modifier.width(CELL_WIDTH * cells.size), color = MaterialTheme.colorScheme.outlineVariant)
            CsvRow(cells, isHeader = false)
        }
    }
}

@Composable
private fun CsvRow(cells: List<String>, isHeader: Boolean) {
    val background = if (isHeader) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
    Row(Modifier.background(background)) {
        cells.forEach { cell ->
            Text(
                text = cell,
                modifier = Modifier.width(CELL_WIDTH).padding(horizontal = 8.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isHeader) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 600)
@Composable
private fun CsvPreviewPreview() {
    MaterialTheme {
        CsvPreview(CsvPreviewSample.report)
    }
}

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paypulse.ui.reports

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.domain.dashboard.DateRange
import com.example.paypulse.domain.report.ReportPeriodType
import com.example.paypulse.ui.components.UpToToday
import com.example.paypulse.ui.components.toPickerDate
import com.example.paypulse.ui.components.toPickerMillis
import java.time.LocalDate

private const val SELECTABLE_YEARS_BACK = 2

@Composable
fun ReportPeriodField(
    type: ReportPeriodType,
    period: DateRange,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(isPressed) { if (isPressed) showPicker = true }
    OutlinedTextField(
        value = periodText(type, period),
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(text = stringResource(R.string.reports_period_label)) },
        trailingIcon = { PickerButton(onClick = { showPicker = true }) },
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth()
    )
    if (showPicker) {
        PeriodDatePickerDialog(
            selected = period.from,
            today = today,
            onConfirm = { onDateSelected(it); showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun PickerButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.ic_calendar_today),
            contentDescription = stringResource(R.string.reports_period_pick)
        )
    }
}

@Composable
private fun PeriodDatePickerDialog(
    selected: LocalDate,
    today: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = minOf(selected, today).toPickerMillis(),
        yearRange = (today.year - SELECTABLE_YEARS_BACK)..today.year,
        selectableDates = UpToToday(today)
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onConfirm(it.toPickerDate()) } },
                enabled = state.selectedDateMillis != null
            ) { Text(stringResource(R.string.reports_picker_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.reports_picker_cancel)) }
        }
    ) {
        DatePicker(state = state, title = { PickerTitle() })
    }
}

@Composable
private fun PickerTitle() {
    Text(
        text = stringResource(R.string.reports_period_picker_title),
        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
    )
}

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paypulse.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import java.time.LocalDate

class UpToToday(today: LocalDate) : SelectableDates {
    private val lastSelectableMillis = today.toPickerMillis()
    private val lastSelectableYear = today.year

    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= lastSelectableMillis

    override fun isSelectableYear(year: Int): Boolean = year <= lastSelectableYear
}

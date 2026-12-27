package com.example.koperasiku.ui1

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val apiDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

fun millisToIsoDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(apiDateFormatter)

fun isoDateToMillisOrNull(isoDate: String): Long? =
    runCatching {
        LocalDate.parse(isoDate.trim(), apiDateFormatter)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }.getOrNull()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    allowClear: Boolean = false,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates
) {
    var showDialog by remember { mutableStateOf(false) }
    val hasClearButton = allowClear && value.isNotBlank()

    Column(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (value.isBlank()) "" else FinanceCalculator.formatTanggal(value),
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                placeholder = { Text("dd MMM yyyy") },
                isError = errorMessage != null,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih tanggal"
                    )
                },
                trailingIcon = {
                    if (hasClearButton) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Hapus tanggal"
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = if (hasClearButton) 48.dp else 0.dp)
                    .clickable(
                        onClickLabel = "Pilih tanggal",
                        onClick = { showDialog = true }
                    )
            )
        }

        FieldErrorText(errorMessage)
    }

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillisOrNull(value),
            selectableDates = selectableDates
        )

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onValueChange(millisToIsoDate(millis))
                        }
                        showDialog = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
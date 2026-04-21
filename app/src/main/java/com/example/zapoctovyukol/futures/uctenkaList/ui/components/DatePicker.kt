package com.example.zapoctovyukol.futures.uctenkaList.ui.components


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    selectedDate: Long?,
    onDateSelected: (Long?) -> Unit
) {
    var showModal by remember { mutableStateOf(false) }


    val dateText = selectedDate?.let {
        SimpleDateFormat("dd. MM. yyyy", Locale.getDefault()).format(Date(it))
    } ?: ""


    OutlinedTextField(
        value = dateText,
        onValueChange = { },
        label = { Text(label) },
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showModal = true },
        trailingIcon = {
            IconButton(onClick = { showModal = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Vybrat datum")
            }
        },
        enabled = true
    )


    if (showModal) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )

        DatePickerDialog(
            onDismissRequest = { showModal = false },
            confirmButton = {
                TextButton(onClick = {
                    onDateSelected(datePickerState.selectedDateMillis)
                    showModal = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showModal = false }) {
                    Text("Zrušit")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DatePickerFieldPreview() {

    var myDate by remember { mutableStateOf<Long?>(null) }

    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            DatePickerField(
                label = "Datum narození",
                selectedDate = myDate,
                onDateSelected = { newDate ->
                    myDate = newDate
                }
            )
        }
    }
}
package com.example.zapoctovyukol.futures.uctenkaList.ui.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zapoctovyukol.futures.uctenkaList.ui.UctenkaListViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FilterButtonGroup(
    options: List<Int>,
    viewModel: UctenkaListViewModel
) {
    val selectedIndex by viewModel.selectedCategoryId.collectAsState()

    FlowRow(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = androidx.compose.ui.Alignment.CenterHorizontally
        )
    ) {
        options.forEach { index ->
            val categoryName by viewModel.getCategoryName(index)
                .observeAsState("Načítání...")

            FilterChip(
                selected = selectedIndex == index,
                onClick = { viewModel.selectedCategoryId.value = index },
                label = { Text(text = categoryName ?: "") }
            )
        }
    }
}
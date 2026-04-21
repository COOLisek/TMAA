package com.example.zapoctovyukol.futures.uctenkaList.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zapoctovyukol.futures.uctenkaList.ui.components.AddReceiptBottomSheet
import com.example.zapoctovyukol.futures.uctenkaList.ui.components.FilterButtonGroup
import com.example.zapoctovyukol.futures.uctenkaList.ui.components.ReceiptDetailBottomSheet
import com.example.zapoctovyukol.futures.uctenkaList.ui.components.UctenkaLink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UctenkyListScreen(
    viewModel: UctenkaListViewModel, modifier: Modifier = Modifier
) {
    val uctenky by viewModel.uctenky.collectAsState()
    val isAddSheetVisible by viewModel.isAddSheetVisible.collectAsState()
    val selectedUctenka by viewModel.selectedUctenka.collectAsState()


    Scaffold(
        modifier = modifier, floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onShowAddSheet() },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add, contentDescription = "Přidat účtenku"
                )
            }
        }) { _ ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                FilterButtonGroup(viewModel.filterOptions.collectAsState().value, viewModel)
            }
            items(items = uctenky, key = { it.id }) { uctenka ->
                UctenkaLink(
                    nazev = uctenka.name,
                    datum = viewModel.getFormattedDate(uctenka.date),
                    vZaruce = viewModel.isWarrantyValid(uctenka.date),
                    ikona = Icons.Outlined.Person,
                    modifier = Modifier.animateItem(),
                    onClick = { viewModel.onSelectUctenka(uctenka) })
            }
        }
    }

    if (isAddSheetVisible) {
        AddReceiptBottomSheet(
            onDismissRequest = { viewModel.onDismissAddSheet() }, viewModel = viewModel
        )
    }

    selectedUctenka?.let { uctenka ->
        val categoryName by viewModel.getCategoryName(uctenka.category).observeAsState("Načítání...")
        val quote by viewModel.quoteResponse.collectAsState()

        ReceiptDetailBottomSheet(
            onDismissRequest = { viewModel.onDismissDetailSheet() },
            receiptName = uctenka.name,
            receiptDate = viewModel.getFormattedDate(uctenka.date),
            receiptCategory = categoryName ?: "Neznámá kategorie",
            imageUrl = uctenka.img,
            quote = quote,
            remove = { viewModel.deleteItem(uctenka) })
    }
}

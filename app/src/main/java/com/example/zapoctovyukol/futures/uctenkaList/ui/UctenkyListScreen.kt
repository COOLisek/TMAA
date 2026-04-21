package com.example.zapoctovyukol.futures.uctenkaList.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.zapoctovyukol.core.NotificationHandler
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

    val context = LocalContext.current
    val notificationHandler = remember { NotificationHandler(context) }
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()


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
                    ikona = Icons.Outlined.ShoppingCart,
                    modifier = Modifier.animateItem(),
                    onClick = { viewModel.onSelectUctenka(uctenka) })
            }

            if (selectedCategoryId == 0) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(onClick = {
                            val total = uctenky.size
                            val inWarranty = uctenky.count { viewModel.isWarrantyValid(it.date) }
                            val outOfWarranty = total - inWarranty

                            notificationHandler.vypisNotifikaci(
                                Title = "Statistika účtenek",
                                Text = "Účtenek celkem: $total | V záruce: $inWarranty | Po záruce: $outOfWarranty"
                            )
                        }) {
                            Text("Poslat statistiku do notifikací")
                        }
                    }
                }
            }
        }
    }

    if (isAddSheetVisible) {
        AddReceiptBottomSheet(
            onDismissRequest = { viewModel.onDismissAddSheet() }, viewModel = viewModel
        )
    }

    selectedUctenka?.let { uctenka ->
        val categoryName by viewModel.getCategoryName(uctenka.category)
            .observeAsState("Načítání...")
        val quote by viewModel.citace.collectAsState()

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

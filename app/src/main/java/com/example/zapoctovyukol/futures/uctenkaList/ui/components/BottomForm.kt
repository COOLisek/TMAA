package com.example.zapoctovyukol.futures.uctenkaList.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.zapoctovyukol.futures.uctenkaList.ui.UctenkaListViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReceiptBottomSheet(
    onDismissRequest: () -> Unit,
    viewModel: UctenkaListViewModel
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val isUploading by viewModel.isUploading.collectAsState()
    val selectedDate by viewModel.formSelectedDate.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    // capturedUriString drží URI pouze úspěšně vyfoceného obrázku
    var capturedUriString by rememberSaveable { mutableStateOf<String?>(null) }
    // tempUriString drží URI rozpracovaného focení
    var tempUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }

    val capturedUri = capturedUriString?.let { Uri.parse(it) }
    val categoriesList by viewModel.categories.collectAsState()

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Až teď, když víme, že se fotka uložila, ji zobrazíme
            capturedUriString = tempUriString
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = createTempImageUri(context)
            tempUriString = uri.toString()
            cameraLauncher.launch(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(scrollState)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nová účtenka",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Název") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (capturedUri != null) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .padding(8.dp)
                        .background(Color.LightGray, shape = MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = capturedUri,
                        contentDescription = "Náhled účtenky",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val permissionCheck =
                        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                        val uri = createTempImageUri(context)
                        tempUriString = uri.toString()
                        cameraLauncher.launch(uri)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (capturedUri == null) "Vyfotit" else "Vyfotit znovu")
            }

            Spacer(modifier = Modifier.height(16.dp))

            DatePickerField(
                label = "Datum",
                selectedDate = selectedDate,
                onDateSelected = { newDate ->
                    viewModel.onDateChanged(newDate)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownMenu(
                label = "Kategorie",
                options = categoriesList,
                viewModel = viewModel,
                onCategorySelected = { id ->
                    selectedCategoryId = id
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isUploading) {
                CircularProgressIndicator()
                Text("Ukládám...")
            } else {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank() && capturedUri != null && selectedCategoryId != null,
                    onClick = {
                        viewModel.addReceipt(
                            name = name,
                            date = selectedDate ?: System.currentTimeMillis(),
                            category = selectedCategoryId ?: 0,
                            imageUri = capturedUri!!,
                            onComplete = {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    onDismissRequest()
                                }
                            }
                        )
                    }
                ) {
                    Text("Uložit")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun createTempImageUri(context: Context): Uri {
    // createTempFile už soubor vytvoří, není třeba volat createNewFile()
    val tempFile = File.createTempFile("uctenka_", ".jpg", context.cacheDir)
    
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        tempFile
    )
}

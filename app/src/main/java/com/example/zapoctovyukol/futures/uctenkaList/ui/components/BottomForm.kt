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

    val isUploading by viewModel.isUploading.collectAsState()
    val name by viewModel.name.collectAsState()
    val selectedDate by viewModel.formSelectedDate.collectAsState()
    val selectedCategoryId by viewModel.formSelectedCategoryId.collectAsState()
    val capturedUri by viewModel.formImageUri.collectAsState()
    val categoriesList by viewModel.categories.collectAsState()

    var tempUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempUriString != null) {
            viewModel.onImageCaptured(Uri.parse(tempUriString))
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
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nová účtenka",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Název účteky - text field
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.onNameChange(it) },
                label = { Text("Název") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Zobrazení vyfoceného obrázku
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

            // Tlačtítko pro zapnutí fotoaparátu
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

            // Datum účtenky - date picker
            DatePickerField(
                label = "Datum",
                selectedDate = selectedDate,
                onDateSelected = { newDate ->
                    viewModel.onDateChanged(newDate)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Kategorie účtenky - dropdown
            DropdownMenu(
                label = "Kategorie",
                options = categoriesList,
                viewModel = viewModel,
                onCategorySelected = { id ->
                    viewModel.onCategoryChanged(id)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tlačtítko pro uložení účtenky (když se narhává tak je tam loading)
            if (isUploading) {
                CircularProgressIndicator()
                Text("Ukládám...")
            } else {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank() && capturedUri != null && selectedCategoryId != 0,
                    onClick = {
                        viewModel.addReceipt()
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
    val tempFile = File.createTempFile("uctenka_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        tempFile
    )
}

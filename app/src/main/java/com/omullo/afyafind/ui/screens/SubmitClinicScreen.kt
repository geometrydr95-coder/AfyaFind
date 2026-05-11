package com.omullo.afyafind.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.omullo.afyafind.R
import com.omullo.afyafind.data.repository.ClinicRepository
import com.omullo.afyafind.data.repository.CloudinaryRepository
import com.omullo.afyafind.viewmodel.SubmitUiState
import com.omullo.afyafind.viewmodel.SubmitClinicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitClinicScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: SubmitClinicViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return SubmitClinicViewModel(
                    ClinicRepository(),
                    CloudinaryRepository(context)
                ) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var name by remember { mutableStateOf("") }
    var county by remember { mutableStateOf("") }
    var town by remember { mutableStateOf("") }
    val selectedServices = remember { mutableStateListOf<String>() }
    var minCost by remember { mutableStateOf("") }
    var maxCost by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val serviceOptions = listOf("General", "Dental", "Maternity", "Eye", "Pharmacy", "Laboratory", "X-Ray", "Physiotherapy")
    val counties = listOf("Nairobi", "Mombasa", "Kisumu", "Nakuru", "Uasin Gishu", "Kiambu", "Machakos", "Kajiado", "Kilifi", "Kwale")

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(uiState) {
        if (uiState is SubmitUiState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.submit_clinic_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = stringResource(R.string.submit_clinic_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.submit_name_hint)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = uiState !is SubmitUiState.Loading
            )
            Spacer(modifier = Modifier.height(16.dp))

            var countyExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = countyExpanded,
                onExpandedChange = { if (uiState !is SubmitUiState.Loading) countyExpanded = !countyExpanded }
            ) {
                OutlinedTextField(
                    value = county,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.submit_county_hint)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countyExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState !is SubmitUiState.Loading
                )
                ExposedDropdownMenu(
                    expanded = countyExpanded,
                    onDismissRequest = { countyExpanded = false }
                ) {
                    counties.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                county = c
                                countyExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = town,
                onValueChange = { town = it },
                label = { Text(stringResource(R.string.submit_town_hint)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = uiState !is SubmitUiState.Loading
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.submit_services_hint),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                serviceOptions.forEach { service ->
                    val isSelected = selectedServices.contains(service)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (uiState !is SubmitUiState.Loading) {
                                if (isSelected) selectedServices.remove(service)
                                else selectedServices.add(service)
                            }
                        },
                        label = { Text(service) },
                        enabled = uiState !is SubmitUiState.Loading
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = minCost,
                    onValueChange = { minCost = it },
                    label = { Text(stringResource(R.string.submit_min_cost_hint)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState !is SubmitUiState.Loading,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedTextField(
                    value = maxCost,
                    onValueChange = { maxCost = it },
                    label = { Text(stringResource(R.string.submit_max_cost_hint)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState !is SubmitUiState.Loading,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(R.string.submit_phone_hint)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = uiState !is SubmitUiState.Loading,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                )
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = hours,
                onValueChange = { hours = it },
                label = { Text(stringResource(R.string.submit_hours_hint)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = uiState !is SubmitUiState.Loading
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.submit_desc_hint)) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4,
                enabled = uiState !is SubmitUiState.Loading
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Image Picker with Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable(enabled = uiState !is SubmitUiState.Loading) { launcher.launch("image/*") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.AddAPhoto, 
                            contentDescription = null, 
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            stringResource(R.string.submit_upload_photo), 
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.submitClinic(
                        name, county, town, selectedServices,
                        minCost, maxCost, phone, hours, description, imageUri
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)),
                enabled = uiState !is SubmitUiState.Loading
            ) {
                if (uiState is SubmitUiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Inatuma... / Submitting...")
                } else {
                    Text(stringResource(R.string.submit_btn), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            if (uiState is SubmitUiState.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (uiState as SubmitUiState.Error).message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = horizontalArrangement,
        content = content
    )
}

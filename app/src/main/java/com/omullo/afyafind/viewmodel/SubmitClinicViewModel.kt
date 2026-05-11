package com.omullo.afyafind.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.omullo.afyafind.data.model.Clinic
import com.omullo.afyafind.data.repository.ClinicRepository
import com.omullo.afyafind.data.repository.CloudinaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SubmitUiState {
    object Idle : SubmitUiState()
    object Loading : SubmitUiState()
    object Success : SubmitUiState()
    data class Error(val message: String) : SubmitUiState()
}

class SubmitClinicViewModel(
    private val repository: ClinicRepository,
    private val cloudinaryRepository: CloudinaryRepository
) : ViewModel() {

    private val tag = "SubmitClinicViewModel"
    private val _uiState = MutableStateFlow<SubmitUiState>(SubmitUiState.Idle)
    val uiState: StateFlow<SubmitUiState> = _uiState.asStateFlow()

    fun submitClinic(
        name: String,
        county: String,
        town: String,
        services: List<String>,
        minCost: String,
        maxCost: String,
        phone: String,
        hours: String,
        description: String,
        imageUri: Uri?
    ) {
        // Enhanced Validation
        if (name.isBlank() || county.isBlank() || town.isBlank() || services.isEmpty() || phone.isBlank()) {
            _uiState.value = SubmitUiState.Error("Tafadhali jaza sehemu zote zinazohitajika / Please fill all required fields")
            return
        }

        if (imageUri == null) {
            _uiState.value = SubmitUiState.Error("Picha ya kliniki inahitajika / Clinic image is required")
            return
        }

        val minCostInt = minCost.toIntOrNull() ?: 0
        val maxCostInt = maxCost.toIntOrNull() ?: 0
        if (minCostInt > maxCostInt) {
            _uiState.value = SubmitUiState.Error("Gharama ya chini haiwezi kuzidi ya juu / Min cost cannot be greater than max cost")
            return
        }

        // Kenyan Phone Validation (Simple check)
        if (!phone.startsWith("0") && !phone.startsWith("+254") && !phone.startsWith("254")) {
             _uiState.value = SubmitUiState.Error("Nambari ya simu si sahihi / Invalid Kenyan phone number")
             return
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            _uiState.value = SubmitUiState.Error("Lazima uingie ili kuwasilisha / You must be logged in to submit")
            return
        }

        viewModelScope.launch {
            _uiState.value = SubmitUiState.Loading
            
            try {
                Log.d(tag, "Starting image upload to Cloudinary...")
                val imageUrl = cloudinaryRepository.uploadImage(imageUri)
                
                if (imageUrl == null) {
                    _uiState.value = SubmitUiState.Error("Imeshindwa kupakia picha / Image upload failed")
                    return@launch
                }

                val clinic = Clinic(
                    name = name,
                    county = county,
                    town = town,
                    services = services,
                    costMin = minCostInt,
                    costMax = maxCostInt,
                    phone = phone,
                    hours = hours,
                    description = description,
                    imageUrl = imageUrl,
                    submittedBy = currentUser.uid,
                    status = "pending"
                )

                Log.d(tag, "Saving clinic to Firestore...")
                repository.submitClinic(clinic)
                    .onSuccess {
                        Log.d(tag, "Clinic submitted successfully")
                        _uiState.value = SubmitUiState.Success
                    }
                    .onFailure {
                        Log.e(tag, "Firestore save failed", it)
                        _uiState.value = SubmitUiState.Error(it.message ?: "Submission failed")
                    }
            } catch (e: Exception) {
                Log.e(tag, "Unexpected error during submission", e)
                _uiState.value = SubmitUiState.Error("Hitilafu isiyotarajiwa / An unexpected error occurred")
            }
        }
    }

    fun resetState() {
        _uiState.value = SubmitUiState.Idle
    }
}

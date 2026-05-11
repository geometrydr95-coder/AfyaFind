package com.omullo.afyafind.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omullo.afyafind.data.model.Clinic
import com.omullo.afyafind.data.repository.ClinicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClinicDetailViewModel(private val repository: ClinicRepository = ClinicRepository()) : ViewModel() {

    private val _clinic = MutableStateFlow<Clinic?>(null)
    val clinic: StateFlow<Clinic?> = _clinic

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadClinic(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _clinic.value = repository.getClinicById(id)
            _isLoading.value = false
        }
    }
}

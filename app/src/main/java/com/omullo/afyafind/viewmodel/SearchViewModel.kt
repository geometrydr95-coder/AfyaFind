package com.omullo.afyafind.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omullo.afyafind.data.model.Clinic
import com.omullo.afyafind.data.repository.ClinicRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val results: List<Clinic>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

class SearchViewModel(private val repository: ClinicRepository = ClinicRepository()) : ViewModel() {

    private val tag = "SearchViewModel"

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _allVerifiedClinics = MutableStateFlow<List<Clinic>>(emptyList())

    init {
        fetchAllClinics()
    }

    private fun fetchAllClinics() {
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            try {
                repository.getClinic()
                    .catch { e ->
                        Log.e(tag, "Search fetch error", e)
                        _uiState.value = SearchUiState.Error(e.message ?: "Failed to load clinics")
                    }
                    .collect { clinics ->
                        val verified = clinics.filter { it.status.equals("verified", ignoreCase = true) }
                        _allVerifiedClinics.value = verified
                        Log.d(tag, "Search ready with ${verified.size} verified clinics")
                        
                        // Reactively filter
                        _searchQuery.onEach { query ->
                            if (query.isBlank()) {
                                _uiState.value = SearchUiState.Success(emptyList())
                            } else {
                                val results = verified.filter { clinic ->
                                    clinic.name.contains(query, ignoreCase = true) ||
                                    clinic.town.contains(query, ignoreCase = true) ||
                                    clinic.county.contains(query, ignoreCase = true) ||
                                    clinic.services.any { it.contains(query, ignoreCase = true) }
                                }
                                _uiState.value = SearchUiState.Success(results)
                            }
                        }.launchIn(viewModelScope)
                    }
            } catch (e: Exception) {
                Log.e(tag, "Unexpected error in SearchViewModel", e)
                _uiState.value = SearchUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }
}

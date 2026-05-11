package com.omullo.afyafind.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omullo.afyafind.data.model.Clinic
import com.omullo.afyafind.data.repository.ClinicRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    object Empty : HomeUiState()
    data class Success(val clinics: List<Clinic>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val repository: ClinicRepository = ClinicRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _allClinics = MutableStateFlow<List<Clinic>>(emptyList())

    val uiState: StateFlow<HomeUiState> = combine(
        _allClinics,
        _searchQuery,
        _selectedFilter
    ) { clinics, query, filter ->
        val filtered = clinics.filter { clinic ->
            val matchesQuery = query.isBlank() ||
                    clinic.name.contains(query, ignoreCase = true) ||
                    clinic.town.contains(query, ignoreCase = true) ||
                    clinic.county.contains(query, ignoreCase = true) ||
                    clinic.services.any { it.contains(query, ignoreCase = true) }

            val matchesFilter = filter == "All" ||
                    clinic.services.any { it.equals(filter, ignoreCase = true) }

            matchesQuery && matchesFilter
        }
        if (filtered.isEmpty()) HomeUiState.Empty
        else HomeUiState.Success(filtered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState.Loading
    )

    init {
        fetchClinics()
    }

    fun fetchClinics() {
        viewModelScope.launch {
            repository.getClinic()
                .catch { e ->
                    _allClinics.value = emptyList()
                }
                .collect { clinics ->
                    _allClinics.value = clinics
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: String) {
        _selectedFilter.value = filter
    }
}
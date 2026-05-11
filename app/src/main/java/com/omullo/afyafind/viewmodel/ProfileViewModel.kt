package com.omullo.afyafind.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.omullo.afyafind.data.model.Clinic
import com.omullo.afyafind.data.model.User
import com.omullo.afyafind.data.repository.AuthRepository
import com.omullo.afyafind.data.repository.ClinicRepository
import com.omullo.afyafind.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserProfileState(
    val name: String = "",
    val email: String = "",
    val submittedCount: Int = 0,
    val verifiedCount: Int = 0,
    val pendingCount: Int = 0,
    val submissions: List<Clinic> = emptyList(),
    val isLoading: Boolean = false
)

class ProfileViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val clinicRepo: ClinicRepository = ClinicRepository(),
    private val userRepo: UserRepository = UserRepository()
) : ViewModel() {

    private val tag = "ProfileViewModel"
    private val _uiState = MutableStateFlow(UserProfileState())
    val uiState: StateFlow<UserProfileState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.e(tag, "No logged in user found")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Get data from Auth
                val authName = currentUser.displayName
                val authEmail = currentUser.email ?: ""
                
                // Get data from Firestore
                val firestoreUser = userRepo.getUser(currentUser.uid)
                
                val finalName = when {
                    !authName.isNullOrBlank() -> authName
                    firestoreUser != null && firestoreUser.name.isNotBlank() -> firestoreUser.name
                    authEmail.isNotBlank() -> authEmail.substringBefore("@")
                    else -> "User"
                }

                // Collect clinics
                clinicRepo.getUserClinic(currentUser.uid).collect { clinics ->
                    _uiState.update { state ->
                        state.copy(
                            name = finalName,
                            email = authEmail,
                            submissions = clinics,
                            submittedCount = clinics.size,
                            verifiedCount = clinics.count { it.status.equals("verified", ignoreCase = true) },
                            pendingCount = clinics.count { it.status.equals("pending", ignoreCase = true) },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Error loading profile", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun logout() {
        authRepo.logout()
    }
}

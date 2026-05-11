package com.omullo.afyafind.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.omullo.afyafind.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val tag = "AuthViewModel"
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill all fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(email, pass)
                .onSuccess { 
                    Log.d(tag, "Login successful")
                    _uiState.value = AuthUiState.Success 
                }
                .onFailure { 
                    Log.e(tag, "Login failed", it)
                    _uiState.value = AuthUiState.Error(it.message ?: "Login failed") 
                }
        }
    }

    fun register(name: String, email: String, pass: String, confirmPass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill all fields")
            return
        }
        if (pass != confirmPass) {
            _uiState.value = AuthUiState.Error("Passwords do not match")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.register(name, email, pass)
                .onSuccess { firebaseUser ->
                    try {
                        // Update Firebase Auth Display Name
                        val profileUpdates = userProfileChangeRequest {
                            displayName = name
                        }
                        firebaseUser.updateProfile(profileUpdates).await()
                        Log.d(tag, "Registration and profile update successful")
                        _uiState.value = AuthUiState.Success
                    } catch (e: Exception) {
                        Log.e(tag, "Failed to update profile name", e)
                        // Still success since account was created
                        _uiState.value = AuthUiState.Success
                    }
                }
                .onFailure { 
                    Log.e(tag, "Registration failed", it)
                    _uiState.value = AuthUiState.Error(it.message ?: "Registration failed") 
                }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) return
        viewModelScope.launch {
            repository.resetPassword(email)
                .onSuccess { 
                    Log.d(tag, "Password reset email sent")
                    _uiState.value = AuthUiState.Idle 
                }
                .onFailure { 
                    Log.e(tag, "Password reset failed", it)
                    _uiState.value = AuthUiState.Error(it.message ?: "Reset failed") 
                }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

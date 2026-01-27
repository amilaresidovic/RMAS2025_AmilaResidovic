package com.example.zavrsniprojekat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ForgotPasswordViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _forgotPasswordState.value = ForgotPasswordState.Loading
            try {
                auth.sendPasswordResetEmail(email).await()
                _forgotPasswordState.value = ForgotPasswordState.Success
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("network", ignoreCase = true) == true ->
                        "Nema internet konekcije!"
                    e.message?.contains("no user record", ignoreCase = true) == true ||
                            e.message?.contains("user not found", ignoreCase = true) == true ->
                        "Korisnik sa ovim emailom ne postoji!"
                    e.message?.contains("email address is badly formatted", ignoreCase = true) == true ->
                        "Neispravna email adresa!"
                    else -> "Greška: ${e.message}"
                }
                _forgotPasswordState.value = ForgotPasswordState.Error(errorMessage)
            }
        }
    }

    fun resetState() {
        _forgotPasswordState.value = ForgotPasswordState.Idle
    }
}

sealed class ForgotPasswordState {
    object Idle : ForgotPasswordState()
    object Loading : ForgotPasswordState()
    object Success : ForgotPasswordState()
    data class Error(val message: String) : ForgotPasswordState()
}
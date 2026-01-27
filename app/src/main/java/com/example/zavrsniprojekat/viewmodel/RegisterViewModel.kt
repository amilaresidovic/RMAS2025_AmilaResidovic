package com.example.zavrsniprojekat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RegisterViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        address: String,
        customerNumber: String,
        userDataViewModel: UserDataViewModel
    ) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                userDataViewModel.saveUserData(
                    email = email,
                    firstName = firstName,
                    lastName = lastName,
                    phone = phone,
                    address = address,
                    customerNumber = customerNumber
                )
                _registerState.value = RegisterState.Success
            } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("email address is already in use", ignoreCase = true) == true ->
                    "Email već postoji!"
                e.message?.contains("email address is badly formatted", ignoreCase = true) == true ->
                    "Neispravna email adresa!"
                e.message?.contains("password", ignoreCase = true) == true ->
                    "Lozinka mora imati najmanje 6 karaktera!"
                e.message?.contains("network", ignoreCase = true) == true ->
                    "Nema internet konekcije!"
                else -> "Greška pri registraciji"
            }
            _registerState.value = RegisterState.Error(errorMessage)
        }
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}
package com.example.zavrsniprojekat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirebaseAuthViewModel: ViewModel(){
    private val auth = FirebaseAuth.getInstance()

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch{
            _loginState.value = LoginState.Loading
            try{
                auth.signInWithEmailAndPassword(email, password).await()
                _loginState.value = LoginState.Success
            } catch (e: Exception){
                val errorMessage = if (e.message?.contains("network", ignoreCase = true) == true) {
                    "Nema internet konekcije!"
                } else {
                    "Neispravan unos!"
                }
                _loginState.value = LoginState.Error(errorMessage)
            }
        }
    }

    fun logout(){
        auth.signOut()
        _loginState.value = LoginState.Idle
    }

    fun resetState(){
        _loginState.value = LoginState.Idle
    }
}

sealed class LoginState{
    object Idle: LoginState()
    object Loading: LoginState()
    object Success: LoginState()
    data class Error(val message: String): LoginState()
}
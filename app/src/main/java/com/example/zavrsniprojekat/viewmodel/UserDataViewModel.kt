package com.example.zavrsniprojekat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class UserData(
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val address: String = "",
    val customerNumber: String = ""
)

class UserDataViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    private val _userData = MutableStateFlow<UserData?>(null)
    val userData: StateFlow<UserData?> = _userData

    private val _userDataState = MutableStateFlow<UserDataState>(UserDataState.Idle)
    val userDataState: StateFlow<UserDataState> = _userDataState

    fun saveUserData(
        email: String,
        firstName: String,
        lastName: String,
        phone: String,
        address: String,
        customerNumber: String
    ) {
        viewModelScope.launch {
            _userDataState.value = UserDataState.Loading
            try {
                val userData = hashMapOf(
                    "email" to email,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "phone" to phone,
                    "address" to address,
                    "customerNumber" to customerNumber
                )

                usersCollection.document(email).set(userData).await()

                _userData.value = UserData(
                    email = email,
                    firstName = firstName,
                    lastName = lastName,
                    phone = phone,
                    address = address,
                    customerNumber = customerNumber
                )
                _userDataState.value = UserDataState.Success
            } catch (e: Exception) {
                _userDataState.value = UserDataState.Error(e.message ?: "Greška pri spremanju podataka")
            }
        }
    }

    fun loadUserData(email: String) {
        viewModelScope.launch {
            _userDataState.value = UserDataState.Loading
            try {
                val document = usersCollection.document(email).get().await()
                if (document.exists()) {
                    _userData.value = UserData(
                        email = document.getString("email") ?: "",
                        firstName = document.getString("firstName") ?: "",
                        lastName = document.getString("lastName") ?: "",
                        phone = document.getString("phone") ?: "",
                        address = document.getString("address") ?: "",
                        customerNumber = document.getString("customerNumber") ?: ""
                    )
                    _userDataState.value = UserDataState.Success
                } else {
                    _userDataState.value = UserDataState.Error("Korisnik ne postoji")
                }
            } catch (e: Exception) {
                _userDataState.value = UserDataState.Error(e.message ?: "Greška pri učitavanju podataka")
            }
        }
    }

    fun resetState() {
        _userDataState.value = UserDataState.Idle
    }

}

sealed class UserDataState {
    object Idle : UserDataState()
    object Loading : UserDataState()
    object Success : UserDataState()
    data class Error(val message: String) : UserDataState()
}
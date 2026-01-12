package com.example.zavrsniprojekat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.*

class FirestoreViewModel: ViewModel(){
    private val db = FirebaseFirestore.getInstance()
    private val readingsCollection = db.collection("readings")
    private val _insertState = MutableStateFlow<InsertState>(InsertState.Idle)
    val insertState: StateFlow<InsertState> = _insertState

    fun insertReading(userEmail: String, customerNumber: String, reading: String, imagePath: String = "") {
        viewModelScope.launch {
            _insertState.value = InsertState.Loading
            try {
                val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                val currentDate = dateFormat.format(Date())
                val timestamp = System.currentTimeMillis()
                val documentId = "${customerNumber}_${timestamp}"

                val readingData = hashMapOf(
                    "userEmail" to userEmail,
                    "customerNumber" to customerNumber,
                    "reading" to reading,
                    "date" to currentDate,
                    "imagePath" to imagePath
                )

                val result = withTimeoutOrNull(5000L) {
                    readingsCollection.document(documentId).set(readingData).await()
                    true
                }

                if (result == null) {
                    _insertState.value = InsertState.Error("Nema internet konekcije!")
                } else {
                    _insertState.value = InsertState.Success
                }

            } catch (e: Exception){
                _insertState.value = InsertState.Error("Nema internet konekcije!")
            }
        }
    }

    fun resetInsertState(){
        _insertState.value = InsertState.Idle
    }
}

sealed class InsertState{
    object Idle: InsertState()
    object Loading: InsertState()
    object Success: InsertState()
    data class Error(val message: String): InsertState()
}
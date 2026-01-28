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
import com.example.zavrsniprojekat.models.Reading

class FirestoreViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val readingsCollection = db.collection("readings")

    private val _insertState = MutableStateFlow<InsertState>(InsertState.Idle)
    val insertState: StateFlow<InsertState> = _insertState

    private val _readings = MutableStateFlow<List<Reading>>(emptyList())
    val readings: StateFlow<List<Reading>> = _readings

    private val _loadingState = MutableStateFlow(false)
    val loadingState: StateFlow<Boolean> = _loadingState

    private val _deleteState = MutableStateFlow<DeleteState>(DeleteState.Idle)
    val deleteState: StateFlow<DeleteState> = _deleteState

    private val _hasReadingThisMonth = MutableStateFlow(false)
    val hasReadingThisMonth: StateFlow<Boolean> = _hasReadingThisMonth

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState

    fun insertReading(userEmail: String, reading: String) {
        viewModelScope.launch {
            _insertState.value = InsertState.Loading
            try {
                val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                val currentDate = dateFormat.format(Date())
                val timestamp = System.currentTimeMillis()


                val readingData = hashMapOf(
                    "userEmail" to userEmail,
                    "reading" to reading,
                    "date" to currentDate,
                    "timestamp" to timestamp
                )

                val result = withTimeoutOrNull(5000L) {
                    readingsCollection.add(readingData).await()
                    true
                }

                if (result == null) {
                    _insertState.value = InsertState.Error("Nema internet konekcije!")
                } else {
                    _insertState.value = InsertState.Success
                    loadReadings(userEmail)
                    checkReadingThisMonth(userEmail)
                }

            } catch (e: Exception) {
                _insertState.value = InsertState.Error("Greška: ${e.message}")
            }
        }
    }

    fun loadReadings(userEmail: String){
        viewModelScope.launch{
            _loadingState.value = true
            try{
                val result = readingsCollection
                    .whereEqualTo("userEmail", userEmail)
                    .get()
                    .await()

                val readingsList = result.documents.mapNotNull {doc ->
                    val timestamp = doc.getLong("timestamp") ?: return@mapNotNull null
                    Reading(
                        id = doc.id,
                        date = doc.getString("date") ?: "",
                        reading = doc.getString("reading") ?: "",
                        timestamp = timestamp,
                        oldReading = doc.getString("oldReading") ?: "",
                        oldDate = doc.getString("oldDate") ?: ""
                    )
                }.sortedByDescending {it.timestamp}

                _readings.value = readingsList
            } catch (_: Exception) {
                _readings.value = emptyList()
            } finally{
                _loadingState.value = false
            }
        }
    }

    fun deleteReading(readingId: String, userEmail: String) {
        viewModelScope.launch{
            _deleteState.value = DeleteState.Loading
            try {
                readingsCollection.document(readingId).delete().await()
                _deleteState.value = DeleteState.Success
                loadReadings(userEmail)
                checkReadingThisMonth(userEmail)
            } catch (_: Exception) {
                _deleteState.value = DeleteState.Error("Greška pri brisanju")
            }
        }
    }

    fun updateReading(readingId: String, newReading: String, userEmail: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading
            try {
                val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                val currentDate = dateFormat.format(Date())

                val oldDoc = readingsCollection.document(readingId).get().await()
                val oldReading = oldDoc.getString("reading") ?: ""
                val oldDate = oldDoc.getString("date") ?: ""

                val updates = hashMapOf<String, Any>(
                    "reading" to newReading,
                    "date" to currentDate,
                    "timestamp" to System.currentTimeMillis(),
                    "oldReading" to oldReading,
                    "oldDate" to oldDate
                )

                readingsCollection.document(readingId).update(updates).await()
                _updateState.value = UpdateState.Success
                loadReadings(userEmail)

            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("Greška: ${e.message}")
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }

    fun checkReadingThisMonth(userEmail: String) {
        viewModelScope.launch {
            try {
                val today = Calendar.getInstance()
                val currentMonth = today.get(Calendar.MONTH) + 1
                val currentYear = today.get(Calendar.YEAR)

                val result = readingsCollection
                    .whereEqualTo("userEmail", userEmail)
                    .get()
                    .await()

                _hasReadingThisMonth.value = result.documents.any {doc ->
                    val date = doc.getString("date") ?: return@any false
                    val parts = date.split(".")
                    parts.size == 3 &&
                            parts[1].toIntOrNull() == currentMonth &&
                            parts[2].toIntOrNull() == currentYear
                }
            } catch (_: Exception) {
                _hasReadingThisMonth.value = false
            }
        }
    }

    fun resetInsertState() {
        _insertState.value = InsertState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = DeleteState.Idle
    }
}

sealed class InsertState {
    object Idle : InsertState()
    object Loading : InsertState()
    object Success : InsertState()
    data class Error(val message: String) : InsertState()
}

sealed class DeleteState {
    object Idle : DeleteState()
    object Loading : DeleteState()
    object Success : DeleteState()
    data class Error(val message: String) : DeleteState()
}

sealed class UpdateState {
    object Idle : UpdateState()
    object Loading : UpdateState()
    object Success : UpdateState()
    data class Error(val message: String) : UpdateState()
}
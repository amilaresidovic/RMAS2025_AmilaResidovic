package com.example.zavrsniprojekat.worker

import android.content.Context
import androidx.core.content.edit
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.zavrsniprojekat.utils.Notif
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

class CheckWorker(context: Context, params: WorkerParameters)
    : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val email = FirebaseAuth.getInstance().currentUser?.email ?: return Result.success()

        val prefs = applicationContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val lastDate = prefs.getString("last_notif", "")
        val today = "${Calendar.getInstance().get(Calendar.DAY_OF_MONTH)}.${Calendar.getInstance().get(Calendar.MONTH) + 1}"

        if (lastDate == today) return Result.success()

        val hasSent = hasReadingThisMonth(email)

        val message = when {
            day == 1 -> "Period za očitanje je aktivan. Pošaljite očitanje do 10."
            day == 9 && !hasSent -> "Sutra je posljednji dan!"
            day == 10 && !hasSent -> "Posljednji dan za očitanje!"
            day == 11 && !hasSent -> "Niste poslali očitanje ovaj mjesec!"
            else -> null
        }

        if (message != null) {
            Notif.send(applicationContext, message)
            prefs.edit {
                putString("last_notif", today)
            }
        }

        return Result.success()
    }

    private suspend fun hasReadingThisMonth(email: String): Boolean {
        return try {
            val month = Calendar.getInstance().get(Calendar.MONTH) + 1
            val year = Calendar.getInstance().get(Calendar.YEAR)

            val docs = FirebaseFirestore.getInstance()
                .collection("readings")
                .whereEqualTo("userEmail", email)
                .get()
                .await()

            docs.documents.any {
                val date = it.getString("date") ?: return@any false
                val parts = date.split(".")
                parts.size == 3 &&
                        parts[1].toIntOrNull() == month &&
                        parts[2].toIntOrNull() == year
            }
        } catch (_: Exception) {
            false
        }
    }
}
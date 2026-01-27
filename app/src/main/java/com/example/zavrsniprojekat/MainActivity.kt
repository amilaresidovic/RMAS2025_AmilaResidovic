package com.example.zavrsniprojekat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import com.example.zavrsniprojekat.navigation.NavGraph
import com.example.zavrsniprojekat.ui.theme.ZavrsniProjekatTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.example.zavrsniprojekat.utils.Notif
import com.example.zavrsniprojekat.worker.CheckWorker
import androidx.work.*
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        Notif.setup(this)

        val work = OneTimeWorkRequestBuilder<CheckWorker>()
            .setInitialDelay(2, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "CheckPeriod",
            ExistingWorkPolicy.KEEP,
            work
        )

        setContent {
            ZavrsniProjekatTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val currentUser = FirebaseAuth.getInstance().currentUser

                    val startDestination = if (currentUser != null) {
                        "home"
                    } else {
                        "welcome"
                    }

                    NavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
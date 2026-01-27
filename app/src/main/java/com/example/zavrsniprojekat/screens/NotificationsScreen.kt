package com.example.zavrsniprojekat.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.*

@Composable
fun NotificationsScreen(
    navController: NavController,
    firestoreViewModel: FirestoreViewModel,
    userDataViewModel: UserDataViewModel,
    periodViewModel: PeriodViewModel
) {
    val userData by userDataViewModel.userData.collectAsState()
    val userEmail = userData?.email ?: ""

    val isInPeriod by periodViewModel.isInPeriod
    val deadline by periodViewModel.deadline
    val hasReadingThisMonth by firestoreViewModel.hasReadingThisMonth.collectAsState()

    LaunchedEffect(userEmail){
        if (userEmail.isNotEmpty()){
            firestoreViewModel.checkReadingThisMonth(userEmail)
        }
    }
    val (title, message) = remember(isInPeriod, hasReadingThisMonth, deadline) {
        when {
            hasReadingThisMonth -> Pair(
                "Očitanje uspješno poslano",
                "Očitanje za ovaj mjesec je zabilježeno"
            )
            isInPeriod -> Pair(
                "Period za očitanje je aktivan",
                "Pošaljite očitanje do $deadline"
            )
            else -> Pair(
                "Niste poslali očitanje ovaj mjesec",
                "Period je istekao $deadline"
            )
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                modifier = Modifier.height(56.dp)
            ) {
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Filled.Notifications,
                            contentDescription = "Notifikacije",
                            tint = Color(0xFF678AB6)
                        )
                    },
                    selected = true,
                    onClick = {
                        navController.navigate(Screen.Notifications.route) {
                            popUpTo(Screen.Notifications.route) {inclusive = true}
                        }
                    }
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Filled.Home,
                            contentDescription = "Pocetna",
                            tint = Color(0xFF9E9E9E)
                        )
                    },
                    selected = false,
                    onClick = {
                        navController.navigate(Screen.Home.route){
                            popUpTo(Screen.Home.route) {inclusive = true}
                        }
                    }
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profil",
                            tint = Color(0xFF9E9E9E)
                        )
                    },
                    selected = false,
                    onClick = {navController.navigate(Screen.Profile.route)}
                )
            }
        }
    ) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EAED))
                .padding(paddingValues)
        ){
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF678AB6),
                shadowElevation = 4.dp
            ){
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Obavještenja",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Obavještenja",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ){
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ){
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ){
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = message,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
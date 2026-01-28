package com.example.zavrsniprojekat.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.R
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.UserDataViewModel
import com.example.zavrsniprojekat.viewmodel.PeriodViewModel
import com.google.firebase.auth.FirebaseAuth
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.zavrsniprojekat.CameraActivity
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
@Composable
fun HomeScreen(
    navController: NavController,
    userDataViewModel: UserDataViewModel,
    periodViewModel: PeriodViewModel
) {
    val userData by userDataViewModel.userData.collectAsState()
    val isInPeriod by periodViewModel.isInPeriod
    val context = LocalContext.current
    val currentUserEmail = FirebaseAuth.getInstance().currentUser?.email

    LaunchedEffect(Unit) {
        currentUserEmail?.let {email ->
            userDataViewModel.loadUserData(email)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imagePath = result.data?.getStringExtra("imagePath")
            val extractedText = result.data?.getStringExtra("extractedText")

            if (imagePath != null) {
                val encodedPath = URLEncoder.encode(imagePath, StandardCharsets.UTF_8.toString())
                val encodedText = URLEncoder.encode(extractedText ?: "", StandardCharsets.UTF_8.toString())

                navController.navigate("${Screen.NewReading.route}/$encodedPath/$encodedText") {
                    popUpTo(Screen.Home.route)
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = "home",
                onNotificationsClick = {navController.navigate(Screen.Notifications.route)},
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {inclusive = true}
                    }
                },
                onProfileClick = {navController.navigate(Screen.Profile.route)}
            )
        }
    ) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EAED))
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF678AB6)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFF678AB6),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "${userData?.firstName ?: ""} ${userData?.lastName ?: ""}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            userData?.customerNumber ?: "",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Image(
                        painterResource(R.drawable.download_removebg_preview__2_),
                        "kamera",
                        Modifier.size(95.dp)
                    )
                    Text(
                        if (isInPeriod) "Očitaj kalorimetar" else "Period za očitanje istekao",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = if (isInPeriod) Color(0xFF424242) else Color(0xFF9E9E9E)
                    )
                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = { val intent = Intent(context,
                            CameraActivity::class.java)
                            cameraLauncher.launch(intent)},
                        enabled = isInPeriod,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isInPeriod) Color(0xFFD32F2F) else Color(0xFFBDBDBD),
                            disabledContainerColor = Color(0xFFBDBDBD)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            if (isInPeriod) "Otvori kameru" else "Trenutno nije dostupno",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                        .clickable {navController.navigate(Screen.History.route)},
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            color = Color(0xFFE3F2FD)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Refresh,
                                    "Historija",
                                    tint = Color(0xFF678AB6),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Prethodna\nočitanja",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                        .clickable { navController.navigate(Screen.Period.route) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.DateRange,
                                    "Period",
                                    tint = Color(0xFFFFA726),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Period za\nočitanje",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    selectedItem: String = "home",
    onNotificationsClick: () -> Unit,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
){
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.height(56.dp)
    ){
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Notifications,
                    null,
                    modifier = Modifier.size(24.dp),
                    tint = if (selectedItem == "notifications") Color(0xFF678AB6) else Color(0xFF9E9E9E)
                )
            },
            selected = selectedItem == "notifications",
            onClick = onNotificationsClick
        )
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Home,
                    null,
                    modifier = Modifier.size(24.dp),
                    tint = if (selectedItem == "home") Color(0xFF678AB6) else Color(0xFF9E9E9E)
                )
            },
            selected = selectedItem == "home",
            onClick = onHomeClick
        )
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Person,
                    null,
                    modifier = Modifier.size(24.dp),
                    tint = if (selectedItem == "profile") Color(0xFF678AB6) else Color(0xFF9E9E9E)
                )
            },
            selected = selectedItem == "profile",
            onClick = onProfileClick
        )
    }
}
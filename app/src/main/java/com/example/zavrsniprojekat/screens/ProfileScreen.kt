package com.example.zavrsniprojekat.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.FirebaseAuthViewModel
import com.example.zavrsniprojekat.viewmodel.UserDataViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    userDataViewModel: UserDataViewModel,
    authViewModel: FirebaseAuthViewModel
) {
    val userData by userDataViewModel.userData.collectAsState()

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
                            tint = Color(0xFF9E9E9E)
                        )
                    },
                    selected = false,
                    onClick = {navController.navigate(Screen.Notifications.route)}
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
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) {inclusive = true}
                        }
                    }
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profil",
                            tint = Color(0xFF678AB6)
                        )
                    },
                    selected = true,
                    onClick = {
                        navController.navigate(Screen.Profile.route){
                            popUpTo(Screen.Profile.route) {inclusive = true}
                        }
                    }
                )
            }
        }
    ) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EAED))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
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
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profil",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Profil",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(40.dp),
                        color = Color(0xFF678AB6)
                    ){
                        Box(contentAlignment = Alignment.Center){
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "${userData?.firstName ?: ""} ${userData?.lastName ?: ""}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userData?.customerNumber ?: "",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ){
                ProfileInfoCard(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = userData?.email ?: ""
                )

                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoCard(
                    icon = Icons.Default.Phone,
                    label = "Telefon",
                    value = userData?.phone ?: ""
                )

                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoCard(
                    icon = Icons.Default.Home,
                    label = "Adresa",
                    value = userData?.address ?: ""
                )

                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoCard(
                    icon = Icons.Default.Star,
                    label = "Korisnički broj",
                    value = userData?.customerNumber ?: ""
                )

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            authViewModel.logout()
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(0) {inclusive = true}
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Odjavi se",
                            modifier = Modifier.size(24.dp),
                            tint = Color(0xFFE53935)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Odjavi se",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE53935)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ProfileInfoCard(icon: ImageVector, label: String, value: String){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = Color(0xFF678AB6)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column{
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
    }
}
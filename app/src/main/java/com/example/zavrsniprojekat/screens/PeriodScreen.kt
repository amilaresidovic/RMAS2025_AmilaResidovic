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
import com.example.zavrsniprojekat.viewmodel.PeriodViewModel

@Composable
fun PeriodScreen(
    navController: NavController,
    periodViewModel: PeriodViewModel
) {
    val isInPeriod by periodViewModel.isInPeriod
    val currentDate by periodViewModel.currentDate
    val deadline by periodViewModel.deadline
    val periodRange = periodViewModel.getPeriodRange()

    Scaffold(
        bottomBar = {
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
                            tint = Color(0xFF9E9E9E)
                        )
                    },
                    selected = false,
                    onClick = {navController.navigate(Screen.Notifications.route)}
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            null,
                            modifier = Modifier.size(24.dp),
                            tint = Color(0xFF9E9E9E)
                        )
                    },
                    selected = false,
                    onClick = {navController.popBackStack(Screen.Home.route, inclusive = false)}
                )
                NavigationBarItem(
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            null,
                            modifier = Modifier.size(24.dp),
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
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF678AB6),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Period",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Period za očitanje",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isInPeriod) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ){
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ){
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Icon(
                                imageVector = if (isInPeriod) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isInPeriod) Color(0xFF4CAF50) else Color(0xFFE53935),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isInPeriod) "Period aktivan" else "Period istekao",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isInPeriod) Color(0xFF4CAF50) else Color(0xFFE53935)
                                )
                                Text(
                                    text = if (isInPeriod)
                                        "Možete izvršiti očitanje kalorimetra"
                                    else
                                        "Očitavanje trenutno nije moguće",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ){
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ){
                        Text(
                            "Informacije",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = Color(0xFFE0E0E0)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        InfoRow("Aktivni period", periodRange)
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow("Današnji datum", currentDate)
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow("Rok za slanje", deadline)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Color.Black){
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}
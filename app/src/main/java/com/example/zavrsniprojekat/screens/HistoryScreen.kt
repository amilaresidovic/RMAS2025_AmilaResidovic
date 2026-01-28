package com.example.zavrsniprojekat.screens

import android.view.Gravity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.DeleteState
import com.example.zavrsniprojekat.viewmodel.FirestoreViewModel
import com.example.zavrsniprojekat.models.Reading
import com.example.zavrsniprojekat.viewmodel.UpdateState
import com.example.zavrsniprojekat.viewmodel.UserDataViewModel

@Composable
fun HistoryScreen(
    navController: NavController,
    firestoreViewModel: FirestoreViewModel,
    userDataViewModel: UserDataViewModel
) {
    val userData by userDataViewModel.userData.collectAsState()
    val userEmail = userData?.email ?: ""

    val readings by firestoreViewModel.readings.collectAsState()
    val isLoading by firestoreViewModel.loadingState.collectAsState()
    val deleteState by firestoreViewModel.deleteState.collectAsState()
    val updateState by firestoreViewModel.updateState.collectAsState()

    val context = LocalContext.current

    var showEditDialog by remember {mutableStateOf(false)}
    var readingToEdit by remember {mutableStateOf<Reading?>(null)}
    var editValue by remember {mutableStateOf("")}

    LaunchedEffect(userEmail){
        if (userEmail.isNotEmpty()){
            firestoreViewModel.loadReadings(userEmail)
        }
    }

    LaunchedEffect(deleteState){
        when (deleteState){
            is DeleteState.Success -> {
                Toast.makeText(context, "Očitanje obrisano!", Toast.LENGTH_SHORT).show()
                firestoreViewModel.resetDeleteState()
            }
            is DeleteState.Error -> {
                Toast.makeText(
                    context,
                    (deleteState as DeleteState.Error).message,
                    Toast.LENGTH_SHORT
                ).show()
                firestoreViewModel.resetDeleteState()
            }
            else -> {}
        }
    }

    LaunchedEffect(updateState){
        when (updateState){
            is UpdateState.Success -> {
                val toast = Toast.makeText(context, "Uspješno ažurirano!", Toast.LENGTH_SHORT)
                toast.setGravity(Gravity.BOTTOM, 0, 200)
                toast.show()

                firestoreViewModel.resetUpdateState()
                showEditDialog = false
            }
            is UpdateState.Error -> {
                val toast = Toast.makeText(
                    context,
                    (updateState as UpdateState.Error).message,
                    Toast.LENGTH_SHORT
                )
                toast.setGravity(Gravity.BOTTOM, 0, 200)
                toast.show()
            }
            else -> {}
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
                            Icons.Default.Notifications,
                            null,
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
                            tint = Color(0xFF678AB6)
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
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Historija",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Prethodna očitanja",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (isLoading){
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF678AB6))
                }
            } else if (readings.isEmpty()){
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally){
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color(0xFFBDBDBD)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Nema sačuvanih očitanja",
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(readings) {reading ->
                        ReadingCard(
                            reading = reading,
                            onEditClick = {
                                readingToEdit = reading
                                editValue = reading.reading
                                showEditDialog = true
                            },
                            onDeleteClick = {
                                firestoreViewModel.deleteReading(reading.id, userEmail)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog && readingToEdit != null) {
        AlertDialog(
            onDismissRequest = {showEditDialog = false},
            title = {
                Text(
                    "Uredi očitanje",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column {
                    Text(
                        "Datum: ${readingToEdit?.date}",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = editValue,
                        onValueChange = {editValue = it},
                        label = {Text("Nova vrijednost")},
                        placeholder = {Text("Unesite novo stanje")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        firestoreViewModel.updateReading(
                            readingId = readingToEdit?.id ?: "",
                            newReading = editValue,
                            userEmail = userEmail
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF678AB6)
                    ),
                    enabled = editValue.isNotEmpty() &&
                            editValue != readingToEdit?.reading &&
                            updateState !is UpdateState.Loading
                ) {
                    if (updateState is UpdateState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text("Sačuvaj")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {showEditDialog = false}){
                    Text("Odustani", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun ReadingCard(
    reading: Reading,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(36.dp)
                ){
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Uredi",
                        tint = Color(0xFF678AB6),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        reading.date,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Očitano: ${reading.reading} kWh",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    if (reading.oldReading.isNotEmpty() && reading.oldDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = Color(0xFFE0E0E0)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Staro očitanje: ${reading.oldDate} - ${reading.oldReading} kWh",
                            fontSize = 13.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(36.dp)
            ){
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Obriši",
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
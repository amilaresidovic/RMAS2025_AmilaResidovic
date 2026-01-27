package com.example.zavrsniprojekat.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.FirestoreViewModel
import com.example.zavrsniprojekat.viewmodel.InsertState
import com.example.zavrsniprojekat.viewmodel.UserDataViewModel
import java.io.File
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AddReadingScreen(
    navController: NavController,
    viewModel: FirestoreViewModel,
    userDataViewModel: UserDataViewModel,
    capturedImagePath: String? = null,
    extractedText: String? = null
){
    val decodedImagePath = capturedImagePath?.let {
        try {
            URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
        } catch (_: Exception) {
            null
        }
    }

    val decodedExtractedText = extractedText?.let {
        try {
            URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
        } catch (_: Exception) {
            ""
        }
    }

    val userData by userDataViewModel.userData.collectAsState()
    val userEmail = userData?.email ?: ""

    var meterReading by remember {mutableStateOf(decodedExtractedText ?: "")}

    val context = LocalContext.current
    val insertState by viewModel.insertState.collectAsState()

    LaunchedEffect(decodedExtractedText){
        if (!decodedExtractedText.isNullOrEmpty()){
            meterReading = decodedExtractedText
        }
    }

    LaunchedEffect(insertState){
        if (insertState is InsertState.Success){
            Toast.makeText(context, "Uspješno poslano!", Toast.LENGTH_LONG).show()
            viewModel.resetInsertState()
            navController.popBackStack(Screen.Home.route, inclusive = false)
        }
    }

    LaunchedEffect(insertState){
        if (insertState is InsertState.Error){
            Toast.makeText(context, (insertState as InsertState.Error).message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                modifier = Modifier.height(70.dp)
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
                        imageVector = Icons.Default.Add,
                        contentDescription = "Novo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Novo očitanje",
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
            ){
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ){
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (decodedImagePath != null && File(decodedImagePath).exists()) {
                            Image(
                                painter = rememberAsyncImagePainter(File(decodedImagePath)),
                                contentDescription = "Slika kalorimetra",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Stanje potrošnje",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = meterReading,
                    onValueChange = {meterReading = it},
                    placeholder = {Text("Unesite stanje sa kalorimetra")},
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF678AB6),
                        unfocusedBorderColor = Color(0xFFBDBDBD)
                    ),
                    enabled = insertState !is InsertState.Loading,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        viewModel.insertReading(
                            userEmail = userEmail,
                            reading = meterReading
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF678AB6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = meterReading.isNotEmpty() && insertState !is InsertState.Loading
                ){
                    if (insertState is InsertState.Loading){
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            "Potvrdi očitanje",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {navController.popBackStack(Screen.Home.route, inclusive = false)},
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF678AB6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = insertState !is InsertState.Loading
                ) {
                    Text(
                        "Otkaži",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
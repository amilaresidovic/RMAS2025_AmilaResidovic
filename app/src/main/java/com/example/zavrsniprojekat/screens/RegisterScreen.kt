package com.example.zavrsniprojekat.screens

import android.widget.Toast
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.*

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    userDataViewModel: UserDataViewModel
) {
    var fullName by remember {mutableStateOf("")}
    var email by remember {mutableStateOf("")}
    var password by remember {mutableStateOf("")}
    var phone by remember {mutableStateOf("")}
    var address by remember {mutableStateOf("")}
    var customerNumber by remember {mutableStateOf("")}

    val context = LocalContext.current
    val registerState by viewModel.registerState.collectAsState()
    val userDataState by userDataViewModel.userDataState.collectAsState()

    LaunchedEffect(registerState, userDataState){
        if (registerState is RegisterState.Success && userDataState is UserDataState.Success){
            Toast.makeText(context, "Registracija uspješna!", Toast.LENGTH_SHORT).show()
            viewModel.resetState()
            userDataViewModel.resetState()
            navController.navigate(Screen.Home.route){
                popUpTo(0) {inclusive = true}
            }
        }
    }

    LaunchedEffect(registerState){
        if (registerState is RegisterState.Error){
            Toast.makeText(
                context, (registerState as RegisterState.Error).message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF678AB6))
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Spacer(modifier = Modifier.height(50.dp))

            Surface(
                modifier = Modifier.size(75.dp),
                shape = RoundedCornerShape(37.5.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ){
                Box(contentAlignment = Alignment.Center){
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Logo",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF678AB6)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Registracija",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Popunite sve podatke",
                fontSize = 15.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ){
                    RegisterTextField(
                        value = fullName,
                        onValueChange = {fullName = it},
                        label = "Ime i prezime",
                        icon = Icons.Default.Person
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegisterTextField(
                        value = email,
                        onValueChange = {email = it},
                        label = "Email",
                        icon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegisterTextField(
                        value = password,
                        onValueChange = {password = it},
                        label = "Lozinka",
                        icon = Icons.Default.Lock,
                        isPassword = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegisterTextField(
                        value = phone,
                        onValueChange = {phone = it},
                        label = "Telefon",
                        icon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegisterTextField(
                        value = address,
                        onValueChange = {address = it},
                        label = "Adresa",
                        icon = Icons.Default.Home
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    RegisterTextField(
                        value = customerNumber,
                        onValueChange = {customerNumber = it},
                        label = "Korisnički broj",
                        icon = Icons.Default.Star
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            val nameParts = fullName.trim().split(" ")
                            val firstName = nameParts.firstOrNull() ?: ""
                            val lastName = if (nameParts.size > 1) {
                                nameParts.drop(1).joinToString(" ")
                            } else ""

                            viewModel.register(
                                email = email,
                                password = password,
                                firstName = firstName,
                                lastName = lastName,
                                phone = phone,
                                address = address,
                                customerNumber = customerNumber,
                                userDataViewModel = userDataViewModel
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF678AB6),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = fullName.isNotEmpty() &&
                                email.isNotEmpty() && password.isNotEmpty() &&
                                phone.isNotEmpty() && address.isNotEmpty() &&
                                customerNumber.isNotEmpty() &&
                                registerState !is RegisterState.Loading,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        if (registerState is RegisterState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text("Registruj se", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ){
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Text(
                                text = "Već imaš nalog?",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            TextButton(
                                onClick = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Welcome.route)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ){
                                Text(
                                    text = "Prijavi se",
                                    fontSize = 14.sp,
                                    color = Color(0xFF678AB6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {Text(label, fontSize = 14.sp)},
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF678AB6),
                modifier = Modifier.size(24.dp)
            )
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        textStyle = TextStyle(fontSize = 14.sp),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF678AB6),
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedLabelColor = Color(0xFF678AB6),
            cursorColor = Color(0xFF678AB6)
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}
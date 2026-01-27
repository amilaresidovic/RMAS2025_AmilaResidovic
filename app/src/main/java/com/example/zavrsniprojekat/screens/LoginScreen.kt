package com.example.zavrsniprojekat.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.example.zavrsniprojekat.viewmodel.FirebaseAuthViewModel
import com.example.zavrsniprojekat.viewmodel.LoginState
import com.example.zavrsniprojekat.viewmodel.UserDataViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: FirebaseAuthViewModel,
    userDataViewModel: UserDataViewModel
) {
    var email by remember {mutableStateOf("")}
    var password by remember {mutableStateOf("")}
    val context = LocalContext.current

    val loginState by viewModel.loginState.collectAsState()

    val userDataState by userDataViewModel.userDataState.collectAsState()

    LaunchedEffect(loginState){
        if (loginState is LoginState.Success){
            userDataViewModel.loadUserData(email)
        } else if (loginState is LoginState.Error){
            Toast.makeText(
                context, (loginState as LoginState.Error).message, Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(userDataState){
        if (loginState is LoginState.Success &&
            userDataState is com.example.zavrsniprojekat.viewmodel.UserDataState.Success) {
            navController.navigate(Screen.Home.route) {
                popUpTo(0) {inclusive = true}
            }
            viewModel.resetState()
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Spacer(modifier = Modifier.height(70.dp))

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
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Prijava",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Unesite vase podatke",
                fontSize = 15.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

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
                    OutlinedTextField(
                        value = email,
                        onValueChange = {email = it},
                        label = {Text("Email", fontSize = 14.sp)},
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = Color(0xFF678AB6),
                                modifier = Modifier.size(24.dp)
                            )
                        },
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
                        enabled = loginState !is LoginState.Loading
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {password = it},
                        label = {Text("Lozinka", fontSize = 14.sp)},
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFF678AB6),
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        textStyle = TextStyle(fontSize = 14.sp),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF678AB6),
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedLabelColor = Color(0xFF678AB6),
                            cursorColor = Color(0xFF678AB6)
                        ),
                        enabled = loginState !is LoginState.Loading
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        TextButton(
                            onClick = {
                                navController.navigate(Screen.ForgotPassword.route)
                            },
                            enabled = loginState !is LoginState.Loading
                        ) {
                            Text(
                                text = "Zaboravili ste lozinku?",
                                fontSize = 13.sp,
                                color = Color(0xFFE53935),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {viewModel.login(email, password)},
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF678AB6),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = email.isNotEmpty() && password.isNotEmpty() &&
                                loginState !is LoginState.Loading &&
                                userDataState !is com.example.zavrsniprojekat.viewmodel.UserDataState.Loading
                    ) {
                        if (loginState is LoginState.Loading ||
                            userDataState is com.example.zavrsniprojekat.viewmodel.UserDataState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text(
                                "Prijavi se",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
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
                                text = "Nemate nalog?",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            TextButton(
                                onClick = {
                                    navController.navigate(Screen.Register.route) {
                                        popUpTo(Screen.Welcome.route)
                                    }
                                },
                                enabled = loginState !is LoginState.Loading,
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ){
                                Text(
                                    text = "Registrujte se",
                                    fontSize = 14.sp,
                                    color = Color(0xFF678AB6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
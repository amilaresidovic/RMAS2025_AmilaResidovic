package com.example.zavrsniprojekat.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zavrsniprojekat.viewmodel.ForgotPasswordViewModel
import com.example.zavrsniprojekat.viewmodel.ForgotPasswordState

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    viewModel: ForgotPasswordViewModel
) {
    var email by remember {mutableStateOf("")}
    val context = LocalContext.current

    val forgotPasswordState by viewModel.forgotPasswordState.collectAsState()

    LaunchedEffect(forgotPasswordState){
        when (forgotPasswordState) {
            is ForgotPasswordState.Success -> {
                Toast.makeText(
                    context,
                    "Link za resetovanje lozinke poslat na email!",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetState()
                navController.popBackStack()
            }
            is ForgotPasswordState.Error -> {
                Toast.makeText(
                    context,
                    (forgotPasswordState as ForgotPasswordState.Error).message,
                    Toast.LENGTH_LONG
                ).show()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF678AB6))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            Surface(
                modifier = Modifier.size(75.dp),
                shape = RoundedCornerShape(37.5.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF678AB6)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Zaboravili ste lozinku?",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Unesite email za resetovanje",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {email = it},
                        label = {Text("Email", fontSize = 14.sp)},
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                null,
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
                        enabled = forgotPasswordState !is ForgotPasswordState.Loading
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            viewModel.sendPasswordResetEmail(email)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF678AB6)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = email.isNotEmpty() && forgotPasswordState !is ForgotPasswordState.Loading,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        if (forgotPasswordState is ForgotPasswordState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text("Pošalji link", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { navController.popBackStack() },
                            enabled = forgotPasswordState !is ForgotPasswordState.Loading,
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(
                                "Nazad na prijavu",
                                color = Color(0xFF678AB6),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
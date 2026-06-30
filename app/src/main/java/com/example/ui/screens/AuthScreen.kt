package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGuestSignIn: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MarbleWhite)
    ) {
        // Hero Background Graphic
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Header Image/Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDQ1g_gg52B4gLErePQheslH-hcrcOTXQGmP2uD2HOImhRGxKfNQe_MqELKbTPbt5Mw46HatsgK52e5wCyL1tpbKSsz4am0Zgwllani9O60gzynEAGTvj3zmiEle8yGX_7-IJAcDVBwb8ht03pdE8xKKFr9eP2335EV4T0Q6v8e_o6UT89X1nbbuK-Wt-8-UppOzdEazYla0rsoby2c4WEuSDfX2oE79DLdHmdLcx1UVH6U60mARccFt_1DqyqDWfoE1BwwM3fwE68",
                    contentDescription = "Pantheon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dark gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DeepRoyalBlue.copy(alpha = 0.9f))
                            )
                        )
                )

                // App Title Overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PALADIN CHRONICLES",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLeafFixed,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Your History & Progress, Synced to the Cloud",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Auth Input Card
            Card(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-16).dp)
                    .padding(horizontal = 16.dp)
                    .border(
                        1.dp,
                        OutlineVariant.copy(alpha = 0.3f),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Sign In / Register Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceMedium, shape = RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { isRegisterMode = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isRegisterMode) DeepRoyalBlue else Color.Transparent,
                                contentColor = if (!isRegisterMode) Color.White else OnSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sign In", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { isRegisterMode = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRegisterMode) DeepRoyalBlue else Color.Transparent,
                                contentColor = if (isRegisterMode) Color.White else OnSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Register", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = if (isRegisterMode) "Create Your Chronicle Account" else "Welcome Back, Archivist",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepRoyalBlue,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Text(
                        text = if (isRegisterMode) "Save your progress and participate in global rankings" else "Log in to synchronize your local stats and unlocked figures",
                        fontSize = 12.sp,
                        color = OnSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 4.dp, bottom = 24.dp)
                    )

                    // Error message
                    if (errorMessage != null) {
                        Surface(
                            color = Terracotta.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .border(1.dp, Terracotta.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = Terracotta,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage,
                                    color = Terracotta,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Fields
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display Name / Hero Alias") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = DeepRoyalBlue) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepRoyalBlue,
                                focusedLabelColor = DeepRoyalBlue
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .testTag("display_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = DeepRoyalBlue) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepRoyalBlue,
                            focusedLabelColor = DeepRoyalBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DeepRoyalBlue) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                    tint = DeepRoyalBlue
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepRoyalBlue,
                            focusedLabelColor = DeepRoyalBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .testTag("password_input")
                    )

                    // Action Button
                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                onSignUp(email.trim(), password.trim(), displayName.trim())
                            } else {
                                onSignIn(email.trim(), password.trim())
                            }
                        },
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank() && (!isRegisterMode || displayName.isNotBlank()),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepRoyalBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_action_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = if (isRegisterMode) "CONFIRM REGISTRATION" else "ENTER CHRONICLES",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "OR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariant.copy(alpha = 0.5f),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Guest / Skip Mode Action
                    OutlinedButton(
                        onClick = onGuestSignIn,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepRoyalBlue),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("guest_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = DeepRoyalBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PLAY AS GUEST (OFFLINE-FIRST)",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Historical Wisdom Quote Footer
                    Text(
                        text = "\"A book of history is a path to greatness.\"",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = OnSurfaceVariant,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

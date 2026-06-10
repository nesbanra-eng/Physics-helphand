package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.PhysicsViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpOnboardingScreen(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    // Input Fields
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    
    // Admin Fields
    var adminEmailInput by remember { mutableStateOf("") }
    var adminPinInput by remember { mutableStateOf("") }

    // Validation Errors
    var validationError by remember { mutableStateOf<String?>(null) }
    
    // Modes: 0 = Register, 1 = Login, 2 = Admin
    var authMode by remember { mutableStateOf(0) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val isOtpMode = viewModel.currentOtp.isNotEmpty()

    // Particles Orbit animation
    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_orbits")
    val angleRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * java.lang.Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Slate950),
        contentAlignment = Alignment.Center
    ) {
        // Decorative Animated Physics Ambient Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 3.8f)
            drawCircle(
                color = Indigo500.copy(alpha = 0.1f),
                radius = 110.dp.toPx(),
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Sky500.copy(alpha = 0.06f),
                radius = 160.dp.toPx(),
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.8.dp.toPx())
            )

            // Indigo Particle
            val o1X = center.x + 110.dp.toPx() * cos(angleRad)
            val o1Y = center.y + 110.dp.toPx() * sin(angleRad)
            drawCircle(
                color = Indigo400.copy(alpha = 0.8f),
                radius = 6.dp.toPx(),
                center = Offset(o1X, o1Y)
            )

            // Sky Particle
            val o2X = center.x + 160.dp.toPx() * cos(angleRad + 2.5f)
            val o2Y = center.y + 160.dp.toPx() * sin(angleRad + 2.5f)
            drawCircle(
                color = Sky400.copy(alpha = 0.6f),
                radius = 4.dp.toPx(),
                center = Offset(o2X, o2Y)
            )
        }

        // Main Scrollable Panel
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Academy Brand Logotype
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        Brush.linearGradient(listOf(Indigo500, Sky500)),
                        CircleShape
                    )
                    .shadow(16.dp, CircleShape)
                    .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle Brand Text
            Text(
                text = "ARNAB'S PHYSICS LABORATORY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Sky400,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isOtpMode) "Enter OTP" else if (authMode == 2) "Admin Login" else "Welcome Explorer",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isOtpMode) 
                    "We have dispatched an email containing your administrative log OTP."
                    else if (authMode == 2) "Access laboratory administration dashboards." 
                    else "Experience visual experiments, virtual simulation dashboards, and AI mentor dialogues.",
                fontSize = 13.sp,
                color = Slate400,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // OTP INBOX SIMULATOR EMBED
            if (isOtpMode && viewModel.currentOtp.isNotEmpty() && viewModel.pendingUserAccount != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B).copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                            )
                            Text(
                                text = "SIMULATED EMAIL INBOX (TESTER ASSISTANT)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399),
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To: ${viewModel.pendingUserAccount?.email}",
                            fontSize = 12.sp,
                            color = Color(0xFFA7F3D0),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Subject: Your Physics Lab Verification Code",
                            fontSize = 12.sp,
                            color = Color(0xFFA7F3D0).copy(alpha = 0.82f)
                        )
                        Divider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.25f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "One-Time Password (OTP) Code:",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD1FAE5)
                                )
                                Text(
                                    text = viewModel.currentOtp,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 2.sp
                                )
                            }
                            Button(
                                onClick = {
                                    otpInput = viewModel.currentOtp
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF047857)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Auto Fill", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Input UI Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    
                    // Show switchable controls when not in OTP verification phase
                    if (!isOtpMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate950, RoundedCornerShape(12.dp))
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (authMode == 0) Indigo500 else Color.Transparent)
                                    .clickable {
                                        authMode = 0
                                        validationError = null
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign Up",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (authMode == 0) Color.White else Slate400
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (authMode == 1) Indigo500 else Color.Transparent)
                                    .clickable {
                                        authMode = 1
                                        validationError = null
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign In",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (authMode == 1) Color.White else Slate400
                                )
                            }
                        }
                    }

                    // OTP MODE DISPLAY
                    if (isOtpMode) {
                        Text(
                            text = "SECURITY VERIFICATION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo400,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = "Please enter the 6-digit verification code sent to ${viewModel.pendingUserAccount?.email} below.",
                            fontSize = 13.sp,
                            color = Slate200
                        )

                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = {
                                if (it.length <= 6) {
                                    otpInput = it.filter { char -> char.isDigit() }
                                }
                            },
                            label = { Text("6-Digit OTP") },
                            placeholder = { Text("e.g. 123456") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Indigo400
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Indigo400,
                                unfocusedLabelColor = Slate400
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    if (otpInput.length != 6) {
                                        validationError = "OTP must be exactly 6 digits."
                                    } else {
                                        val succeeded = viewModel.verifyOtpAndLogin(otpInput)
                                        if (!succeeded) {
                                            validationError = "Incorrect code. Please try again."
                                        } else {
                                            validationError = null
                                        }
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.cancelOtpVerification()
                                    otpInput = ""
                                    validationError = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Slate700),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Slate200
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    if (otpInput.length != 6) {
                                        validationError = "OTP must be exactly 6 digits."
                                    } else {
                                        val succeeded = viewModel.verifyOtpAndLogin(otpInput)
                                        if (!succeeded) {
                                            validationError = "Incorrect code. Please try again."
                                        } else {
                                            validationError = null
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Indigo500
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Verify & Enter", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                    } else if (authMode == 0) {
                        // SIGN UP MODE (Name, Email, Phone)
                        Text(
                            text = "STUDENT ACCOUNT CREATION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo400,
                            letterSpacing = 1.sp
                        )

                        // Student Name
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Rahul Sharma") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Indigo400
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Indigo400,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Student Email
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("e.g. rahul@example.com") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Indigo400
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Indigo400,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Student Phone
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone Number") },
                            placeholder = { Text("e.g. 9876543210") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Indigo400
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Indigo400,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                if (nameInput.trim().isBlank() || emailInput.trim().isBlank() || phoneInput.trim().isBlank()) {
                                    validationError = "All registration credentials are required."
                                } else if (!emailInput.contains("@") || !emailInput.contains(".")) {
                                    validationError = "Please enter a valid academic email ID."
                                } else if (phoneInput.trim().length < 8) {
                                    validationError = "Please enter a valid contact phone number."
                                } else {
                                    validationError = null
                                    viewModel.initiateRegistration(nameInput, emailInput, phoneInput)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text("Sign Up", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                    } else if (authMode == 1) {
                        // SIGN IN MODE (Email)
                        Text(
                            text = "EXISTING STUDENT ACCOUNT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo400,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Registered Email Address") },
                            placeholder = { Text("e.g. student@gmail.com") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Indigo400
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Indigo500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Indigo400,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                if (emailInput.trim().isBlank()) {
                                    validationError = "Registered email is required to sign in."
                                } else if (!emailInput.contains("@")) {
                                    validationError = "Please enter a valid format email ID."
                                } else {
                                    validationError = null
                                    viewModel.initiateEmailLogin(emailInput)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text("Send Verification OTP", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                    } else {
                        // ADMIN PANEL LOGIN
                        Text(
                            text = "ADMINISTRATOR PRIVILEGES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber500,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = adminEmailInput,
                            onValueChange = { adminEmailInput = it },
                            label = { Text("Admin Email") },
                            placeholder = { Text("e.g. arnabsi2@gmail.com") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Amber500
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Amber500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Amber500,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = adminPinInput,
                            onValueChange = { adminPinInput = it },
                            label = { Text("Admin PIN / Password") },
                            placeholder = { Text("e.g. admin123") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Amber500
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Amber500,
                                unfocusedBorderColor = Slate700,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Amber500,
                                unfocusedLabelColor = Slate400
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate950.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "ADMIN CREDENTIALS FOR TESTING:",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber500,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Email: arnabsi2@gmail.com\nPIN / Password: admin123",
                                fontSize = 11.sp,
                                color = Slate400,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                if (adminEmailInput.trim().isBlank() || adminPinInput.trim().isBlank()) {
                                    validationError = "Both email and PIN are required."
                                } else {
                                    val Succeeded = viewModel.loginAsAdmin(adminEmailInput, adminPinInput)
                                    if (!Succeeded) {
                                        validationError = "Access Denied. Incorrect admin details."
                                    } else {
                                        validationError = null
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text("Secure Sign In", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Slate950)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Admin Toggle Button / Portal Switch
            if (!isOtpMode) {
                Text(
                    text = if (authMode == 2) "Return to Student Portal" else "Access Admin Workspace Portal",
                    fontSize = 13.sp,
                    color = if (authMode == 2) Sky400 else Amber500,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            authMode = if (authMode == 2) 0 else 2
                            validationError = null
                        }
                        .padding(8.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.VoxViewModel
import com.example.ui.theme.*

@Composable
fun WelcomeScreen(
    viewModel: VoxViewModel,
    onNavigateToOnboarding: () -> Unit
) {
    var showEmailForm by remember { mutableStateOf(false) }
    var emailMode by remember { mutableStateOf("login") } // "login" or "signup"
    
    // Auth input states
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val isAuthenticated by viewModel.isAuthenticated.collectAsState()

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .drawBehind {
                // Top-right soft pink glow
                drawCircle(
                    color = PrimaryNeonPink.copy(alpha = 0.15f),
                    radius = 350.dp.toPx(),
                    center = Offset(size.width * 0.9f, 0f)
                )
                // Bottom-left soft cyan glow
                drawCircle(
                    color = TertiaryCyan.copy(alpha = 0.1f),
                    radius = 400.dp.toPx(),
                    center = Offset(0f, size.height * 0.9f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (showEmailForm) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            if (!showEmailForm) {
                // --- TOP: BRAND IDENTITY ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(2.dp, PrimaryNeonPink, CircleShape)
                            .background(DarkSurface.copy(alpha = 0.6f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MicExternalOn,
                                contentDescription = "Logo",
                                tint = PrimaryNeonPink,
                                modifier = Modifier.size(48.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                repeat(5) { index ->
                                    val height = when (index) {
                                        0 -> 10.dp
                                        1 -> 18.dp
                                        2 -> 24.dp
                                        3 -> 14.dp
                                        else -> 8.dp
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(height)
                                            .background(
                                                if (index % 2 == 0) TertiaryCyan else PrimaryNeonPink,
                                                RoundedCornerShape(1.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "VOX NIGHTS",
                        style = MaterialTheme.typography.displayMedium,
                        color = PrimaryNeonPink,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Talk. Connect. Discover.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                // --- MIDDLE: OAUTH STACK ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Google Button
                    Button(
                        onClick = { viewModel.loginWithGoogle() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_google),
                                contentDescription = "Google",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Continue with Google",
                                style = MaterialTheme.typography.titleMedium,
                                color = DarkBackground,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Apple Button
                    Button(
                        onClick = { viewModel.loginWithApple() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OutlineColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_apple),
                                contentDescription = "Apple",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Continue with Apple",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Email Button
                    Button(
                        onClick = { showEmailForm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(PrimaryNeonPink, SecondaryNeonPurple)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mail,
                                contentDescription = "Email",
                                tint = OnBackground,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Continue with Email",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnBackground,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Enter Anonymous Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = TertiaryCyan,
                        modifier = Modifier
                            .clickable {
                                viewModel.handleEmailAuth("anonymous@voxnights.app", "Anonymous Night", false)
                            }
                            .padding(8.dp),
                        textDecoration = TextDecoration.Underline
                    )
                }

                // --- BOTTOM: LEGAL FOOTER ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Terms of Service",
                            style = MaterialTheme.typography.labelMedium,
                            color = GrayText,
                            modifier = Modifier.clickable { }
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(4.dp)
                                .background(OutlineColor, CircleShape)
                        )
                        Text(
                            text = "Privacy Policy",
                            style = MaterialTheme.typography.labelMedium,
                            color = GrayText,
                            modifier = Modifier.clickable { }
                        )
                    }
                }
            } else {
                // --- EMAIL FORM OVERLAY ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Back button row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(
                            onClick = { showEmailForm = false },
                            modifier = Modifier
                                .background(SurfaceContainer, CircleShape)
                                .border(1.dp, OutlineColor.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = OnBackground
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = if (emailMode == "login") "Welcome Back" else "Join the Pack",
                        style = MaterialTheme.typography.displayMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (emailMode == "login") "Enter your details to tune back in." else "Create your profile to start socializing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Mode Toggle Slider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(DarkSurface, RoundedCornerShape(25.dp))
                            .border(1.dp, OutlineColor.copy(alpha = 0.5f), RoundedCornerShape(25.dp))
                            .padding(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(if (emailMode == "login") PrimaryNeonPink else Color.Transparent)
                                    .clickable { emailMode = "login" },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "LOG IN",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (emailMode == "login") OnBackground else OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(if (emailMode == "signup") PrimaryNeonPink else Color.Transparent)
                                    .clickable { emailMode = "signup" },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "SIGN UP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (emailMode == "signup") OnBackground else OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Inputs Block
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (emailMode == "signup") {
                            // Display Name Input
                            CustomTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = "Display Name",
                                placeholder = "Your nickname",
                                icon = Icons.Default.Person
                            )
                        }

                        // Email Input
                        CustomTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email Address",
                            placeholder = "night@vox.app",
                            icon = Icons.Default.Mail,
                            keyboardType = KeyboardType.Email
                        )

                        // Password Input
                        Column {
                            CustomTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                placeholder = "Min 6 characters",
                                icon = Icons.Default.Lock,
                                keyboardType = KeyboardType.Password,
                                isPassword = true,
                                passwordVisible = passwordVisible,
                                onPasswordVisibleToggle = { passwordVisible = !passwordVisible }
                            )

                            if (emailMode == "login") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = "Forgot password?",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TertiaryCyan,
                                        modifier = Modifier.clickable {
                                            errorMessage = "Password reset link sent to $email (Simulated)"
                                        }
                                    )
                                }
                            }
                        }

                        if (emailMode == "signup") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = termsAccepted,
                                    onCheckedChange = { termsAccepted = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PrimaryNeonPink,
                                        uncheckedColor = OutlineColor
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "I accept the Terms and Privacy Policy",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = if (errorMessage.contains("sent")) TertiaryCyan else Color.Red,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 16.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            if (email.isEmpty() || !email.contains("@")) {
                                errorMessage = "Please enter a valid email address."
                            } else if (password.length < 6) {
                                errorMessage = "Password must be at least 6 characters."
                            } else if (emailMode == "signup" && !termsAccepted) {
                                errorMessage = "You must agree to the Terms of Service."
                            } else {
                                errorMessage = ""
                                viewModel.handleEmailAuth(email, displayName, emailMode == "signup")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeonPink),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = if (emailMode == "login") "LOG IN" else "CREATE ACCOUNT",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibleToggle: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = SecondaryAccent,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = GrayText.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = OnSurfaceVariant) },
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = onPasswordVisibleToggle) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Visibility",
                            tint = OnSurfaceVariant
                        )
                    }
                }
            },
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = OnSurface,
                unfocusedTextColor = OnSurface,
                focusedContainerColor = DarkSurface.copy(alpha = 0.8f),
                unfocusedContainerColor = DarkSurface.copy(alpha = 0.6f),
                focusedBorderColor = TertiaryCyan,
                unfocusedBorderColor = OutlineColor.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

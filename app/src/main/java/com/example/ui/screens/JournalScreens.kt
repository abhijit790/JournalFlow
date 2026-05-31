package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.data.Customer
import com.example.data.JournalEntry
import com.example.ui.AuthViewModel
import com.example.ui.JournalViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// --- SCREEN 1: SPLASH SCREEN (Awesome Animated Icon & Loading Animation) ---
@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()
    
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "SplashRotation")
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )
    
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    LaunchedEffect(Unit) {
        delay(2600) // Cinematic app-icon entry transition
        if (isLoggedIn) {
            navController.navigate("dashboard") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)), // Sophisticated deep dark background
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Custom App Icon Circle
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scalePulse),
                contentAlignment = Alignment.Center
            ) {
                // Background rotating ring gradient representational canvas
                Canvas(modifier = Modifier.fillMaxSize().rotate(rotationAngle)) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF38BDF8), // Sky Blue Accent
                                Color(0xFF818CF8), // Indigo
                                Color(0xFFF472B6), // Soft Pink
                                Color(0xFF38BDF8)
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx())
                    )
                }

                // Centered JournalFlow Icon Emblem Card
                Card(
                    modifier = Modifier
                        .size(126.dp)
                        .testTag("animated_splash_icon"),
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "JournalFlow Logo",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Flow",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // App Name with visual gradient headings
            Text(
                text = "JournalFlow",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Secure Ledger & Customer Journals",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Seamless loading progress indicator
            LinearProgressIndicator(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .testTag("app_loader_progress"),
                color = Color(0xFF38BDF8),
                trackColor = Color(0xFF1E293B)
            )
        }
    }
}

// --- SCREEN 2: SECURE BIOMETRIC LOCK SCREEN LAYER ---
@Composable
fun BiometricLockOverlay(
    authViewModel: AuthViewModel,
    onSuccessUnlock: () -> Unit
) {
    val context = LocalContext.current
    val statusMessage by authViewModel.biometricStatusMessage.collectAsStateWithLifecycle()

    var showPinFallback by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .clickable(enabled = true) { /* Consume clicks to prevent accessing background elements */ },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Secured Vault Lock",
                tint = Color(0xFFF43F5E),
                modifier = Modifier
                    .size(80.dp)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "JournalFlow Locked",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Biometric protection is enabled for your customers' privacy. Verify identity to unlock ledger details.",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Primary Auth Trigger Button
            Button(
                onClick = {
                    authViewModel.authenticateBiometrics(context) { success ->
                        if (success) {
                            onSuccessUnlock()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp)
                    .testTag("biometric_auth_trigger_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = "Scan",
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Scan Fingerprint", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fallback Security PIN Selector UI
            TextButton(
                onClick = { showPinFallback = !showPinFallback },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF38BDF8))
            ) {
                Text(if (showPinFallback) "Hide Fallback Method" else "Use Security PIN Fallback")
            }

            if (showPinFallback) {
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pinValue,
                    onValueChange = {
                        pinValue = it
                        if (it == "1234") { // Simulation master PIN bypass
                            authViewModel.unlockApp()
                            onSuccessUnlock()
                        }
                    },
                    label = { Text("Enter 4-Digit PIN (Default: 1234)", color = Color(0xFF94A3B8)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .testTag("pin_fallback_input")
                )

                if (pinValue.length >= 4 && pinValue != "1234") {
                    Text(
                        text = "Incorrect security code bypass.",
                        color = Color(0xFFF43F5E),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (statusMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = statusMessage,
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// --- SCREEN 3: AUTHENTICATION SCREEN ---
@Composable
fun AuthScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Google Account Picker Dialogue Configuration
    var showGoogleAccountPicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Emblem Header accent
            Card(
                modifier = Modifier.size(72.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = "Journal logo accent",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isSignUp) "Create Account" else "Welcome Back",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = if (isSignUp) "Start logging customers ledger today" else "Sign in to resume tracking customers",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            if (errorMessage.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE4E6)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFE11D48),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_signup_name")
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = ""
                },
                label = { Text("Email Address", color = Color(0xFF94A3B8)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color(0xFF334155)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_signin_email")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                label = { Text("Password", color = Color(0xFF94A3B8)) },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle password view",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color(0xFF334155)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_signin_password")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        errorMessage = "Please provide a valid email format."
                    } else if (password.length < 6) {
                        errorMessage = "Password must be at least 6 characters long."
                    } else {
                        authViewModel.loginWithEmail(email, name)
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_auth_button")
            ) {
                Text(
                    text = if (isSignUp) "Register" else "Sign In",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Google OAuth integration button
            OutlinedButton(
                onClick = { showGoogleAccountPicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_oauth_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155))))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Google Emblem",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Continue with Google OAuth", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Navigation Toggle link
            Row {
                Text(
                    text = if (isSignUp) "Already have an account? " else "Need a customer ledger space? ",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
                Text(
                    text = if (isSignUp) "Sign In" else "Create",
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {
                        isSignUp = !isSignUp
                        errorMessage = ""
                    }
                )
            }
        }
    }

    // --- Google Account Picker OAuth Screen Dialogue Representation ---
    if (showGoogleAccountPicker) {
        Dialog(onDismissRequest = { showGoogleAccountPicker = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Google Security Verification",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sign in with Google OAuth",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Choose an account to continue validation safely.",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    HorizontalDivider(color = Color(0xFF334155))

                    // Account list simulation item
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showGoogleAccountPicker = false
                                authViewModel.loginWithGoogle("abhijiteditz171@gmail.com", "Abhijit Roy")
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color(0xFF0EA5E9)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("AR", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Abhijit Roy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("abhijiteditz171@gmail.com", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF334155))

                    // Dynamic simulation backup account
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showGoogleAccountPicker = false
                                authViewModel.loginWithGoogle("guest.journal@gmail.com", "JournalFlow Guest")
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color(0xFF6366F1)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("JG", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("JournalFlow Guest", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("guest.journal@gmail.com", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = { showGoogleAccountPicker = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFF43F5E))
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

// --- SCREEN 4: CUSTOMERS LIST DASHBOARD ---
@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    journalViewModel: JournalViewModel
) {
    val customers by journalViewModel.customers.collectAsStateWithLifecycle()
    val searchQuery by journalViewModel.customerSearchQuery.collectAsStateWithLifecycle()
    val isDarkMode by journalViewModel.isDarkMode.collectAsStateWithLifecycle()
    val isSyncing by journalViewModel.isCloudSyncing.collectAsStateWithLifecycle()
    val lastSyncTime by journalViewModel.lastCloudSyncTimestamp.collectAsStateWithLifecycle()

    val userEmail by authViewModel.userEmail.collectAsStateWithLifecycle()
    val isBiometricsEnabled by authViewModel.isBiometricEnabled.collectAsStateWithLifecycle()

    var showAddCustomerSheet by remember { mutableStateOf(false) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }

    Scaffold(
        topBar = {
            Surface(
                color = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "JournalFlow",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0369A1)
                            )
                            userEmail?.let {
                                Text(
                                    text = "Ledger: $it",
                                    fontSize = 11.sp,
                                    color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF475569)
                                )
                            }
                        }

                        // Toolbar Action Toggles Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Cloud Sync Animation indicator configuration
                            val syncAngle by if (isSyncing) {
                                val infiniteTransition = rememberInfiniteTransition(label = "SyncTransition")
                                infiniteTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 360f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1200, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "syncRotation"
                                )
                            } else {
                                remember { mutableStateOf(0f) }
                            }

                            IconButton(
                                onClick = { journalViewModel.syncWithCloud() },
                                modifier = Modifier.testTag("toolbar_sync_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Trigger cloud database synchronization",
                                    tint = if (isSyncing) Color(0xFF34D399) else (if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)),
                                    modifier = Modifier.rotate(syncAngle)
                                )
                            }

                            // Dynamic Light/Dark Day-Night Toggle
                            IconButton(
                                onClick = { journalViewModel.toggleTheme() },
                                modifier = Modifier.testTag("theme_day_night_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle color scheme options",
                                    tint = if (isDarkMode) Color(0xFFFBBF24) else Color(0xFF1E293B)
                                )
                            }

                            // Secure App manually / Lock Configuration state
                            IconButton(onClick = {
                                authViewModel.lockApp()
                            }) {
                                Icon(
                                    imageVector = if (isBiometricsEnabled) Icons.Default.Security else Icons.Default.LockOpen,
                                    contentDescription = "Self lock privacy configuration state",
                                    tint = if (isBiometricsEnabled) Color(0xFF38BDF8) else (if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8))
                                )
                            }

                            // Log Out Option
                            IconButton(onClick = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Log out of database profile securely",
                                    tint = Color(0xFFF43F5E)
                                )
                            }
                        }
                    }

                    // Cloud synchronization meta indicator
                    lastSyncTime?.let {
                        val minutesAgo = ((System.currentTimeMillis() - it) / 60000).coerceAtLeast(0)
                        Text(
                            text = if (isSyncing) "Syncing ledger to remote database..." else "Cloud Auto-Sync: Active • Verified $minutesAgo min(s) ago",
                            fontSize = 10.sp,
                            color = if (isSyncing) Color(0xFF34D399) else (if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8)),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCustomerSheet = true },
                containerColor = Color(0xFF38BDF8),
                contentColor = Color.Black,
                modifier = Modifier
                    .navigationBarsPadding() // Avoid system gesture bar conflicts on device
                    .testTag("fab_add_customer")
            ) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Customer")
            }
        },
        containerColor = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Default Indian Rupee currency highlight banner
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFF38BDF8),
                        shape = CircleShape,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("₹", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Primary Currency Setup Status",
                            color = if (isDarkMode) Color.White else Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Ledgers default to INR. Real-time balance calculations enabled.",
                            color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Customer Quick Search Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { journalViewModel.setCustomerSearchQuery(it) },
                placeholder = {
                    Text(
                        "Search customer ID, name, or phone...",
                        color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Customers Log",
                        tint = Color(0xFF38BDF8)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { journalViewModel.setCustomerSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear seek query", tint = Color(0xFF64748B))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                    unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_search_field")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic Biometrics Enrollment Switch Component
            Surface(
                color = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Privacy Shield Option",
                            tint = if (isBiometricsEnabled) Color(0xFF38BDF8) else Color(0xFF64748B),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Biometric Shield Lock",
                                color = if (isDarkMode) Color.White else Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Ask for fingerprint before viewing entries",
                                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                                fontSize = 10.sp
                            )
                        }
                    }
                    Switch(
                        checked = isBiometricsEnabled,
                        onCheckedChange = { authViewModel.setBiometricEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = Color(0xFF38BDF8)
                        ),
                        modifier = Modifier.testTag("biometric_security_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title list indicator
            Text(
                text = "Customers Ledger Records (${customers.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Customers dynamic grid scroll views
            if (customers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Empty customer ledger illustration",
                            tint = Color(0xFF334155),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "No Customers Registered" else "No search results match current query",
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (searchQuery.isBlank()) "Register a customer using the dynamic + button below to log ledger journals." else "Double check spelling or registry identification.",
                            fontSize = 12.sp,
                            color = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(customers, key = { it.id }) { customer ->
                        CustomerCard(
                            customer = customer,
                            isDarkMode = isDarkMode,
                            onClick = {
                                journalViewModel.selectCustomer(customer)
                                navController.navigate("customer_journal")
                            },
                            onDelete = {
                                customerToDelete = customer
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp)) // Avoid covering last overlay card under FAB
                    }
                }
            }
        }
    }

    // --- Bottom Sheet Dialogue: CREATE CUSTOMER ---
    if (showAddCustomerSheet) {
        var tempId by remember { mutableStateOf("") }
        var tempName by remember { mutableStateOf("") }
        var tempPhone by remember { mutableStateOf("") }
        var tempEmail by remember { mutableStateOf("") }
        var tempError by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddCustomerSheet = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Add New Customer",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color.White else Color.Black
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Set account ID and initial ledger currency parameter attributes.",
                        fontSize = 12.sp,
                        color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (tempError.isNotBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = tempError,
                                color = Color(0xFFE11D48),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    OutlinedTextField(
                        value = tempId,
                        onValueChange = {
                            tempId = it
                            tempError = ""
                        },
                        label = { Text("Customer ID (e.g. CUST-101)", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_id")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempName,
                        onValueChange = {
                            tempName = it
                            tempError = ""
                        },
                        label = { Text("Full Name", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_name")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempPhone,
                        onValueChange = {
                            tempPhone = it
                            tempError = ""
                        },
                        label = { Text("Phone Number", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_phone")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempEmail,
                        onValueChange = { tempEmail = it },
                        label = { Text("Email (Optional)", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_email")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddCustomerSheet = false }) {
                            Text("Discard", color = Color(0xFFF43F5E))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                journalViewModel.addCustomer(
                                    id = tempId,
                                    name = tempName,
                                    phoneNumber = tempPhone,
                                    email = tempEmail,
                                    onSuccess = {
                                        showAddCustomerSheet = false
                                    },
                                    onError = { er ->
                                        tempError = er
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("save_customer_button")
                        ) {
                            Text("Save Customer", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- Confirmation Dialogue: CASCADING DELETE CUSTOMER ---
    customerToDelete?.let { customer ->
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            icon = { Icon(imageVector = Icons.Default.Warning, contentDescription = "Security Delete Trigger", tint = Color(0xFFF43F5E)) },
            title = { Text("Delete Customer Ledger Logs?") },
            text = { Text("You are deleting '${customer.name}' (${customer.id}). This cascade-deletes all associated journal entries, logs, tags, and transaction record details permanently. This action is irreversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        journalViewModel.deleteCustomer(customer)
                        customerToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E))
                ) {
                    Text("Delete Permanently", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { customerToDelete = null }) {
                    Text("Cancel", color = if (isDarkMode) Color.White else Color.Black)
                }
            },
            containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White,
            titleContentColor = if (isDarkMode) Color.White else Color.Black,
            textContentColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
        )
    }
}

// --- SUBcomponent: CUSTOMER CARD UI ---
@Composable
fun CustomerCard(
    customer: Customer,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("customer_card_${customer.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Customer initial avatar
                Surface(
                    color = Color(0xFF0369A1).copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = customer.name.take(2).uppercase(),
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color(0xFF38BDF8).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = customer.id,
                                color = Color(0xFF38BDF8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = customer.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isDarkMode) Color.White else Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone Icon outline",
                            tint = if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = customer.phoneNumber,
                            fontSize = 13.sp,
                            color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                        )
                    }
                }
            }

            // Customer cascading delete button
            IconButton(
                onClick = { onDelete() },
                modifier = Modifier.testTag("customer_delete_icon_${customer.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Cascade Delete Customer",
                    tint = Color(0xFFF43F5E).copy(alpha = 0.8f)
                )
            }
        }
    }
}

// --- SCREEN 5: JOURNAL ENTRIES & CUSTOMER DETAIL LEDGER ---
@Composable
fun CustomerJournalScreen(
    navController: NavController,
    journalViewModel: JournalViewModel
) {
    val customer by journalViewModel.selectedCustomer.collectAsStateWithLifecycle()
    val entries by journalViewModel.currentCustomerEntries.collectAsStateWithLifecycle()
    val availableTags by journalViewModel.currentAvailableTags.collectAsStateWithLifecycle()
    val activeTagFilter by journalViewModel.selectedTag.collectAsStateWithLifecycle()
    val isDarkMode by journalViewModel.isDarkMode.collectAsStateWithLifecycle()
    val isSyncing by journalViewModel.isCloudSyncing.collectAsStateWithLifecycle()

    val entrySearchQuery by journalViewModel.entrySearchQuery.collectAsStateWithLifecycle()

    var showAddEntrySheet by remember { mutableStateOf(false) }

    if (customer == null) {
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
        return
    }

    val activeCustomer = customer!!

    // Calculate dynamic currency amounts
    val loggedBillCount = entries.filter { it.amount != null }.size
    val totalINRBalance = entries.mapNotNull { it.amount }.sum()

    Scaffold(
        topBar = {
            Surface(
                color = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("journal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return back to dashboard list",
                            tint = if (isDarkMode) Color.White else Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeCustomer.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkMode) Color.White else Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color(0xFF38BDF8).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = activeCustomer.id,
                                    color = Color(0xFF38BDF8),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = "Ph: ${activeCustomer.phoneNumber}",
                                fontSize = 11.sp,
                                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                            )
                        }
                    }

                    // Cloud Auto-Sync indicators
                    IconButton(onClick = { journalViewModel.syncWithCloud() }) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Manual sync trigger",
                            tint = if (isSyncing) Color(0xFF34D399) else (if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8))
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddEntrySheet = true },
                containerColor = Color(0xFF38BDF8),
                contentColor = Color.Black,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("fab_add_entry")
            ) {
                Icon(imageVector = Icons.Default.NoteAdd, contentDescription = "Add Journal Entry")
            }
        },
        containerColor = if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // --- FINANCIAL INR BALANCES LEDGER SUM CARD ---
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CUSTOMER LEDGER TOTAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹" + String.format("%,.2f", totalINRBalance),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDarkMode) Color.White else Color.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8)
                            )
                        }

                        Surface(
                            color = if (totalINRBalance > 0) Color(0xFF34D399).copy(alpha = 0.15f) else Color(0xFF475569),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "$loggedBillCount Invoiced",
                                color = if (totalINRBalance > 0) Color(0xFF34D399) else Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Logged Journals",
                                color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${entries.size} Records",
                                color = if (isDarkMode) Color.White else Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Email Contact",
                                color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                            Text(
                                text = activeCustomer.email.ifBlank { "None Listed" },
                                color = if (isDarkMode) Color.White else Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- ENTRY SEARCH COMPONENT ---
            OutlinedTextField(
                value = entrySearchQuery,
                onValueChange = { journalViewModel.setEntrySearchQuery(it) },
                placeholder = {
                    Text(
                        "Search titles, content, or tags on entries...",
                        color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Seek Entries Icon",
                        tint = Color(0xFF38BDF8)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                    unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("entry_search_field")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- HORIZONTAL TAG FILTER CHIPS ROW ---
            if (availableTags.isNotEmpty()) {
                Text(
                    text = "Filter tags dynamically:",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(availableTags) { tag ->
                        val isSelected = activeTagFilter?.lowercase() == tag.lowercase()
                        FilterChip(
                            selected = isSelected,
                            onClick = { journalViewModel.toggleTagFilter(tag) },
                            label = { Text("#$tag") },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                                selectedContainerColor = Color(0xFF38BDF8),
                                selectedLabelColor = Color.Black
                            ),
                            modifier = Modifier.testTag("chip_filter_${tag.lowercase()}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // JOURNAL ENTRY LIST BODY
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SpeakerNotes,
                            contentDescription = "Empty Entries Icon",
                            tint = Color(0xFF334155),
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (entrySearchQuery.isBlank() && activeTagFilter == null) "No Journal Entries Found" else "No entries match search filters",
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8)
                        )
                        Text(
                            text = "Log visits, payments, ledger details, or general notes for this customer ledger.",
                            fontSize = 12.sp,
                            color = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            isDarkMode = isDarkMode,
                            onDelete = {
                                journalViewModel.deleteJournalEntry(entry)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp)) // Avoid list cut off under float actions
                    }
                }
            }
        }
    }

    // --- Bottom Sheet Dialogue: CREATE JOURNAL ENTRY (Auto datetime set) ---
    if (showAddEntrySheet) {
        var tempTitle by remember { mutableStateOf("") }
        var tempContent by remember { mutableStateOf("") }
        var tempTags by remember { mutableStateOf("") }
        var tempAmount by remember { mutableStateOf("") }
        var tempError by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddEntrySheet = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "New Journal Entry",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color.White else Color.Black
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Registration date and time is set automatically on adding the record.",
                        fontSize = 12.sp,
                        color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (tempError.isNotBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = tempError,
                                color = Color(0xFFE11D48),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = {
                            tempTitle = it
                            tempError = ""
                        },
                        label = { Text("Title / Purpose (e.g. Booking Deposit)", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_entry_title")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempContent,
                        onValueChange = {
                            tempContent = it
                            tempError = ""
                        },
                        label = { Text("Detailed entry notes / comments...", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_entry_content")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempAmount,
                        onValueChange = {
                            tempAmount = it
                            tempError = ""
                        },
                        label = { Text("Amount in INR (₹) - Optional", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_entry_amount")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempTags,
                        onValueChange = { tempTags = it },
                        label = { Text("Tags (comma separated: e.g. visit, pending)", color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_entry_tags")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddEntrySheet = false }) {
                            Text("Discard", color = Color(0xFFF43F5E))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                journalViewModel.addJournalEntry(
                                    title = tempTitle,
                                    content = tempContent,
                                    tags = tempTags,
                                    amountString = tempAmount,
                                    onSuccess = {
                                        showAddEntrySheet = false
                                    },
                                    onError = { err ->
                                        tempError = err
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("save_journal_entry_button")
                        ) {
                            Text("Add Record", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- SUBcomponent: INDIVIDUAL JOURNAL RECORD CARD ---
@Composable
fun JournalEntryCard(
    entry: JournalEntry,
    isDarkMode: Boolean,
    onDelete: () -> Unit
) {
    // Exact Date presentation format
    val formattedDate = remember(entry.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(entry.timestamp))
    }

    val tagsList = remember(entry.tags) {
        entry.tags.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_entry_${entry.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Timestamps & options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = "Journal datetime marker",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formattedDate,
                        fontSize = 11.sp,
                        color = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8),
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(
                    onClick = { onDelete() },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_entry_button_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Delete entry",
                        tint = Color(0xFFF43F5E).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body Title with Ledger Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = entry.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color.White else Color.Black,
                    modifier = Modifier.weight(1f)
                )

                entry.amount?.let { amt ->
                    Text(
                        text = "₹" + String.format("%,.2f", amt),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF34D399) // Success Green for amounts representation
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Content narrative
            Text(
                text = entry.content,
                fontSize = 14.sp,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF334155),
                lineHeight = 20.sp
            )

            // Flowing layout chips tags
            if (tagsList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tagsList.forEach { tag ->
                        Surface(
                            color = Color(0xFF38BDF8).copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                color = Color(0xFF38BDF8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.stayease.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stayease.R
import com.example.stayease.data.StayEaseRepository
import com.example.stayease.data.StayEaseRepositoryProvider
import com.example.stayease.model.User
import com.example.stayease.model.UserRole
import com.example.stayease.ui.components.StayEaseLogoMark
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.DividerIvory
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OnCoralContainerLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StayCoralDeep
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.SurfaceVariantLight
import kotlinx.coroutines.launch

private val AuthTextPrimary = InkPrimary
private val AuthTextSecondary = InkSecondary
private val AuthFieldBorder = OutlineIvory
private val AuthPillBg = SurfaceVariantLight

@Composable
fun SignInScreen(
    modifier: Modifier = Modifier,
    onSignedIn: (User) -> Unit = {},
    repository: StayEaseRepository = StayEaseRepositoryProvider.repository,
) {
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    SignInScreenContent(
        authError = authError,
        onClearError = { authError = null },
        onSignIn = { email, password ->
            coroutineScope.launch {
                repository.signIn(email, password)
                    .onSuccess { user ->
                        authError = null
                        onSignedIn(user)
                    }
                    .onFailure { error ->
                        authError = error.message ?: "Unable to sign in."
                    }
            }
        },
        onRegister = { name, email, password ->
            coroutineScope.launch {
                repository.registerTraveller(name, email, password)
                    .onSuccess { user ->
                        authError = null
                        onSignedIn(user)
                    }
                    .onFailure { error ->
                        authError = error.message ?: "Unable to create account."
                    }
            }
        },
        onDemoSignIn = { role ->
            coroutineScope.launch {
                authError = null
                runCatching { repository.signInDemo(role) }
                    .onSuccess { user -> onSignedIn(user) }
                    .onFailure { error -> authError = error.message ?: "Demo sign-in unavailable." }
            }
        },
        onGoogleSignIn = {
            coroutineScope.launch {
                authError = null
                runCatching { repository.signInDemo(UserRole.TRAVELLER) }
                    .onSuccess { user -> onSignedIn(user) }
                    .onFailure { error -> authError = error.message ?: "Google sign-in unavailable." }
            }
        },
        onSendPasswordReset = { resetEmail ->
            coroutineScope.launch {
                repository.sendPasswordResetEmail(resetEmail)
            }
        },
        modifier = modifier,
    )
}

@Composable
fun SignInScreenContent(
    authError: String?,
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String) -> Unit,
    onDemoSignIn: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
    onGoogleSignIn: () -> Unit = {},
    onSendPasswordReset: (String) -> Unit = {},
) {
    var isCreateAccount by rememberSaveable { mutableStateOf(false) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val displayedError = localError ?: authError

    val clearErrors = {
        localError = null
        onClearError()
    }

    val submitAction = {
        focusManager.clearFocus()
        if (isCreateAccount) {
            when {
                fullName.isBlank() -> localError = "Please enter your full name."
                email.isBlank() -> localError = "Please enter your email address."
                password.length < 6 -> localError = "Password must be at least 6 characters."
                password != confirmPassword -> localError = "Passwords do not match."
                else -> {
                    localError = null
                    onRegister(fullName, email, password)
                }
            }
        } else {
            localError = null
            onSignIn(email, password)
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NavyPrimaryLight,
        unfocusedBorderColor = AuthFieldBorder,
        focusedLabelColor = NavyPrimaryLight,
        unfocusedLabelColor = AuthTextSecondary,
        cursorColor = NavyPrimaryLight,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xFFFAFBFD),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        // 1. Atmospheric Hospitality Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.stay_rooftop_pool),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xC814324A),
                                Color(0xDE14324A),
                                Color(0xF50C2030),
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Brand Mark Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StayEaseLogoMark(size = 40.dp)
                    StayEaseWordmark(fontSize = 22.sp, onDarkSurface = true)
                }

                // Dynamic Welcome Copy
                AnimatedContent(
                    targetState = isCreateAccount,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "heroTitle",
                ) { creating ->
                    Column(
                        modifier = Modifier.padding(bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (creating) "Create your account" else "Welcome back",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = (-0.4).sp,
                        )
                        Text(
                            text = if (creating) {
                                "Book boutique stays & earn rewards across Cambodia"
                            } else {
                                "Sign in to manage your trips and saved stays"
                            },
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.84f),
                        )
                    }
                }
            }
        }

        // 2. Clean Overlapping Auth Sheet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineIvory),
            shadowElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Smooth Pill Mode Switcher
                AuthModeSwitcher(
                    isCreateAccount = isCreateAccount,
                    onModeSelected = { create ->
                        isCreateAccount = create
                        clearErrors()
                    },
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Full Name (Sign Up only)
                AnimatedVisibility(visible = isCreateAccount) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            clearErrors()
                        },
                        label = { Text("Full Name") },
                        placeholder = { Text("Sokha Chan", color = AuthTextSecondary.copy(alpha = 0.6f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = AuthTextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Email Address
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        clearErrors()
                    },
                    label = { Text("Email Address") },
                    placeholder = { Text("you@example.com", color = AuthTextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = AuthTextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        clearErrors()
                    },
                    label = { Text("Password") },
                    placeholder = {
                        Text(
                            if (isCreateAccount) "At least 6 characters" else "Enter your password",
                            color = AuthTextSecondary.copy(alpha = 0.6f),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = AuthTextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = if (password.isNotEmpty()) {
                        {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = AuthTextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (isCreateAccount) ImeAction.Next else ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                        onDone = { submitAction() },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Confirm Password (Sign Up only)
                AnimatedVisibility(visible = isCreateAccount) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            clearErrors()
                        },
                        label = { Text("Confirm Password") },
                        placeholder = { Text("Re-enter password", color = AuthTextSecondary.copy(alpha = 0.6f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = AuthTextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailingIcon = if (confirmPassword.isNotEmpty()) {
                            {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password",
                                        tint = AuthTextSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        visualTransformation = if (confirmPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitAction() },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Forgot Password (Sign In only)
                if (!isCreateAccount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Text(
                            text = "Forgot password?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimaryLight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showForgotPasswordDialog = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

                // Inline Error Banner
                AnimatedVisibility(visible = !displayedError.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CancelledRedBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = CancelledRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = displayedError.orEmpty(),
                                fontSize = 13.sp,
                                color = CancelledRed,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                // Primary CTA Button
                Button(
                    onClick = submitAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimaryLight,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = if (isCreateAccount) "Create Account" else "Sign In",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = DividerIvory,
                    )
                    Text(
                        text = "or continue with",
                        fontSize = 12.sp,
                        color = AuthTextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = DividerIvory,
                    )
                }

                // Google Sign-In Button
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        onGoogleSignIn()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AuthFieldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = AuthTextPrimary,
                    ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_google_logo),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continue with Google",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // 3. Footer Mode Toggle + Quick Demo Access
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-8).dp)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AuthTextSecondary)) {
                        append(if (isCreateAccount) "Already have an account? " else "New to StayEase? ")
                    }
                    withStyle(SpanStyle(color = NavyPrimaryLight, fontWeight = FontWeight.Bold)) {
                        append(if (isCreateAccount) "Sign In" else "Create Account")
                    }
                },
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        isCreateAccount = !isCreateAccount
                        clearErrors()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )

            // Quick Demo Pills
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "QUICK DEMO ACCESS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AuthTextSecondary.copy(alpha = 0.8f),
                    letterSpacing = 0.8.sp,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = { onDemoSignIn(UserRole.TRAVELLER) },
                        shape = CircleShape,
                        color = NavyContainerLight.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, NavyContainerLight),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = NavyPrimaryLight,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Traveller",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimaryLight,
                            )
                        }
                    }

                    Surface(
                        onClick = { onDemoSignIn(UserRole.ADMIN) },
                        shape = CircleShape,
                        color = CoralContainerLight,
                        border = BorderStroke(1.dp, CoralContainerLight),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = StayCoralDeep,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Admin",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OnCoralContainerLight,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showForgotPasswordDialog) {
        var resetEmail by rememberSaveable { mutableStateOf(email) }
        var sent by rememberSaveable { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = if (sent) "Reset Link Sent" else "Reset Password",
                    fontWeight = FontWeight.Bold,
                    color = AuthTextPrimary,
                )
            },
            text = {
                if (sent) {
                    Text(
                        text = "If an account exists for $resetEmail, you'll receive password reset instructions shortly.",
                        fontSize = 14.sp,
                        color = AuthTextSecondary,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Enter your email address and we'll send you a reset link.",
                            fontSize = 14.sp,
                            color = AuthTextSecondary,
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            dismissButton = if (!sent) {
                {
                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                        Text("Cancel", color = AuthTextSecondary)
                    }
                }
            } else {
                null
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (sent) {
                            showForgotPasswordDialog = false
                        } else if (resetEmail.isNotBlank()) {
                            onSendPasswordReset(resetEmail.trim())
                            sent = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimaryLight),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(if (sent) "Done" else "Send Link", color = Color.White)
                }
            },
        )
    }
}

@Composable
private fun AuthModeSwitcher(
    isCreateAccount: Boolean,
    onModeSelected: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AuthPillBg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(false to "Sign In", true to "Sign Up").forEach { (mode, label) ->
                val selected = isCreateAccount == mode
                val bgColor by animateColorAsState(
                    targetValue = if (selected) Color.White else Color.Transparent,
                    label = "authTabBg",
                )
                val textColor by animateColorAsState(
                    targetValue = if (selected) NavyPrimaryLight else AuthTextSecondary,
                    label = "authTabText",
                )

                Surface(
                    onClick = { onModeSelected(mode) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    color = bgColor,
                    shadowElevation = if (selected) 2.dp else 0.dp,
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignInScreenPreview() {
    StayEaseTheme {
        SignInScreenContent(
            authError = null,
            onClearError = {},
            onSignIn = { _, _ -> },
            onRegister = { _, _, _ -> },
            onDemoSignIn = {},
        )
    }
}

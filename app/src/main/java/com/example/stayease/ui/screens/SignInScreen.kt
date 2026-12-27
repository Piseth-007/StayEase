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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.stayease.data.firebase.GoogleSignInHelper
import com.example.stayease.data.firebase.GoogleTokenResult
import com.example.stayease.model.User
import com.example.stayease.ui.components.StayEaseLogoMark
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CancelledRed
import com.example.stayease.ui.theme.CancelledRedBg
import com.example.stayease.ui.theme.InkPrimary
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyPrimaryLight
import com.example.stayease.ui.theme.OutlineIvory
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import com.example.stayease.ui.theme.SurfaceVariantLight
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onSignedIn: (User) -> Unit,
    modifier: Modifier = Modifier,
    repository: StayEaseRepository = StayEaseRepositoryProvider.repository,
    onContinueAsGuest: () -> Unit = {},
) {
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var isGoogleLoading by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    SignInScreenContent(
        authError = authError,
        isLoading = isLoading,
        isGoogleLoading = isGoogleLoading,
        onClearError = { authError = null },
        onSignIn = { email, password ->
            if (isLoading || isGoogleLoading) return@SignInScreenContent
            coroutineScope.launch {
                isLoading = true
                authError = null
                val result = repository.signIn(email, password)
                isLoading = false
                result
                    .onSuccess { user -> onSignedIn(user) }
                    .onFailure { error -> authError = formatAuthError(error) }
            }
        },
        onRegister = { name, email, password ->
            if (isLoading || isGoogleLoading) return@SignInScreenContent
            coroutineScope.launch {
                isLoading = true
                authError = null
                val result = repository.registerTraveller(name, email, password)
                isLoading = false
                result
                    .onSuccess { user -> onSignedIn(user) }
                    .onFailure { error -> authError = formatAuthError(error) }
            }
        },
        onGoogleSignIn = {
            if (isLoading || isGoogleLoading) return@SignInScreenContent
            coroutineScope.launch {
                isGoogleLoading = true
                authError = null
                when (val tokenResult = GoogleSignInHelper.requestGoogleIdToken(context)) {
                    is GoogleTokenResult.Success -> {
                        val result = repository.signInWithGoogle(tokenResult.idToken)
                        isGoogleLoading = false
                        result
                            .onSuccess { user -> onSignedIn(user) }
                            .onFailure { error -> authError = formatAuthError(error) }
                    }
                    GoogleTokenResult.Cancelled -> {
                        isGoogleLoading = false
                    }
                    is GoogleTokenResult.Error -> {
                        isGoogleLoading = false
                        authError = tokenResult.message
                    }
                }
            }
        },
        onSendPasswordReset = { resetEmail, onResult ->
            coroutineScope.launch {
                val result = repository.sendPasswordResetEmail(resetEmail)
                onResult(
                    result.isSuccess,
                    result.exceptionOrNull()?.let(::formatAuthError),
                )
            }
        },
        onContinueAsGuest = onContinueAsGuest,
        modifier = modifier,
    )
}

private fun formatAuthError(error: Throwable): String {
    val raw = error.message.orEmpty()
    val lower = raw.lowercase()
    return when {
        "invalid_login_credentials" in lower ||
            "supplied auth credential is incorrect" in lower ||
            "wrong-password" in lower ||
            "user-not-found" in lower -> "Incorrect email or password. Please try again."
        "email address is already in use" in lower ||
            "already exists" in lower -> "An account with this email already exists."
        "badly formatted" in lower -> "Please enter a valid email address."
        "at least 6 characters" in lower || "weak-password" in lower -> "Password must be at least 6 characters."
        "network error" in lower || "unable to resolve host" in lower -> "No internet connection. Please check your network."
        "too many" in lower -> "Too many attempts. Please wait a moment and try again."
        raw.isNotBlank() -> raw
        else -> "Authentication failed. Please try again."
    }
}

@Composable
fun SignInScreenContent(
    authError: String?,
    isLoading: Boolean,
    isGoogleLoading: Boolean = false,
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String) -> Unit,
    onGoogleSignIn: () -> Unit = {},
    onContinueAsGuest: () -> Unit = {},
    onSendPasswordReset: (email: String, onResult: (success: Boolean, error: String?) -> Unit) -> Unit = { _, cb -> cb(true, null) },
    modifier: Modifier = Modifier,
) {
    val isBusy = isLoading || isGoogleLoading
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
        if (!isLoading) {
            focusManager.clearFocus()
            val cleanEmail = email.trim()
            if (isCreateAccount) {
                when {
                    fullName.isBlank() -> localError = "Please enter your full name."
                    cleanEmail.isBlank() || !cleanEmail.contains("@") -> localError = "Please enter a valid email address."
                    password.length < 6 -> localError = "Password must be at least 6 characters."
                    password != confirmPassword -> localError = "Passwords do not match."
                    else -> {
                        localError = null
                        onRegister(fullName.trim(), cleanEmail, password)
                    }
                }
            } else {
                when {
                    cleanEmail.isBlank() || !cleanEmail.contains("@") -> localError = "Please enter a valid email address."
                    password.isBlank() -> localError = "Please enter your password."
                    else -> {
                        localError = null
                        onSignIn(cleanEmail, password)
                    }
                }
            }
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = StayNavy,
        unfocusedBorderColor = OutlineIvory,
        focusedLabelColor = StayNavy,
        unfocusedLabelColor = InkSecondary,
        cursorColor = StayNavy,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xFFFAF8F4),
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        // 1. Clean Brand Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp),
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
                                Color(0xCC14324A),
                                Color(0xE014324A),
                                Color(0xF50E2436),
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StayEaseLogoMark(size = 38.dp)
                        StayEaseWordmark(fontSize = 22.sp, onDarkSurface = true)
                    }

                    Surface(
                        onClick = onContinueAsGuest,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    ) {
                        Text(
                            text = "Browse",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }

                AnimatedContent(
                    targetState = isCreateAccount,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "authHeaderCopy",
                ) { creating ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(bottom = 14.dp),
                    ) {
                        Text(
                            text = if (creating) "Create account" else "Welcome back",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = (-0.4).sp,
                        )
                        Text(
                            text = if (creating) {
                                "Book boutique hotels & resorts across Cambodia"
                            } else {
                                "Sign in to manage your trips and saved stays"
                            },
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.84f),
                        )
                    }
                }
            }
        }

        // 2. Clean Elevated Auth Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-22).dp)
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, OutlineIvory),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AuthModeSwitcher(
                    isCreateAccount = isCreateAccount,
                    enabled = !isLoading,
                    onModeSelected = { selected ->
                        isCreateAccount = selected
                        clearErrors()
                    },
                )

                Spacer(modifier = Modifier.height(2.dp))

                AnimatedVisibility(visible = isCreateAccount) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            clearErrors()
                        },
                        enabled = !isLoading,
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Sokha Chan", color = InkSecondary.copy(alpha = 0.55f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = InkSecondary,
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

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        clearErrors()
                    },
                    enabled = !isLoading,
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com", color = InkSecondary.copy(alpha = 0.55f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = InkSecondary,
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

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        clearErrors()
                    },
                    enabled = !isLoading,
                    label = { Text("Password") },
                    placeholder = {
                        Text(
                            text = if (isCreateAccount) "Minimum 6 characters" else "Enter your password",
                            color = InkSecondary.copy(alpha = 0.55f),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = InkSecondary,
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
                                    tint = InkSecondary,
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

                AnimatedVisibility(visible = isCreateAccount) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            clearErrors()
                        },
                        enabled = !isLoading,
                        label = { Text("Confirm Password") },
                        placeholder = { Text("Re-enter password", color = InkSecondary.copy(alpha = 0.55f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = InkSecondary,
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
                                        tint = InkSecondary,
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
                                .clickable(enabled = !isLoading) { showForgotPasswordDialog = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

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
                                fontWeight = FontWeight.Medium,
                                color = CancelledRed,
                            )
                        }
                    }
                }

                Button(
                    onClick = submitAction,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StayCoral,
                        contentColor = Color.White,
                        disabledContainerColor = StayCoral.copy(alpha = 0.65f),
                        disabledContentColor = Color.White,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.2.dp,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isCreateAccount) "Creating Account..." else "Signing In...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text(
                            text = if (isCreateAccount) "Create Account" else "Sign In",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Subtle divider + real Google Sign-In
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = OutlineIvory,
                    )
                    Text(
                        text = "or",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = OutlineIvory,
                    )
                }

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        clearErrors()
                        onGoogleSignIn()
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OutlineIvory),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = InkPrimary,
                    ),
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = StayNavy,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Connecting Google...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                        )
                    } else {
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
                            color = InkPrimary,
                        )
                    }
                }
            }
        }

        // 3. Minimal Footer Toggle & Guest Option
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-6).dp)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = InkSecondary)) {
                        append(if (isCreateAccount) "Already have an account? " else "New to Stayease? ")
                    }
                    withStyle(SpanStyle(color = StayNavy, fontWeight = FontWeight.Bold)) {
                        append(if (isCreateAccount) "Sign In" else "Create Account")
                    }
                },
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !isLoading) {
                        isCreateAccount = !isCreateAccount
                        clearErrors()
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )

            TextButton(
                onClick = onContinueAsGuest,
                enabled = !isLoading,
            ) {
                Text(
                    text = "Continue browsing as Guest",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkSecondary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showForgotPasswordDialog) {
        var resetEmail by rememberSaveable { mutableStateOf(email) }
        var sent by rememberSaveable { mutableStateOf(false) }
        var sending by rememberSaveable { mutableStateOf(false) }
        var resetError by rememberSaveable { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!sending) showForgotPasswordDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = if (sent) "Reset Link Sent" else "Reset Password",
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
            },
            text = {
                if (sent) {
                    Text(
                        text = "If an account exists for $resetEmail, you'll receive password reset instructions shortly.",
                        fontSize = 14.sp,
                        color = InkSecondary,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Enter your email address and we'll send you a reset link.",
                            fontSize = 14.sp,
                            color = InkSecondary,
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            enabled = !sending,
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (!resetError.isNullOrBlank()) {
                            Text(
                                text = resetError.orEmpty(),
                                fontSize = 12.sp,
                                color = CancelledRed,
                            )
                        }
                    }
                }
            },
            dismissButton = if (!sent) {
                {
                    TextButton(
                        onClick = { showForgotPasswordDialog = false },
                        enabled = !sending,
                    ) {
                        Text("Cancel", color = InkSecondary)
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
                        } else {
                            val clean = resetEmail.trim()
                            if (clean.isBlank() || !clean.contains("@")) {
                                resetError = "Please enter a valid email address."
                            } else {
                                sending = true
                                resetError = null
                                onSendPasswordReset(clean) { success, err ->
                                    sending = false
                                    if (success) {
                                        sent = true
                                    } else {
                                        resetError = err ?: "Could not send reset email."
                                    }
                                }
                            }
                        }
                    },
                    enabled = !sending,
                    colors = ButtonDefaults.buttonColors(containerColor = StayNavy),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = when {
                            sending -> "Sending..."
                            sent -> "Done"
                            else -> "Send Link"
                        },
                        color = Color.White,
                    )
                }
            },
        )
    }
}

@Composable
private fun AuthModeSwitcher(
    isCreateAccount: Boolean,
    enabled: Boolean,
    onModeSelected: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceVariantLight,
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
                    targetValue = if (selected) StayNavy else InkSecondary,
                    label = "authTabText",
                )

                Surface(
                    onClick = { onModeSelected(mode) },
                    enabled = enabled,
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
            isLoading = false,
            onClearError = {},
            onSignIn = { _, _ -> },
            onRegister = { _, _, _ -> },
            onContinueAsGuest = {},
        )
    }
}

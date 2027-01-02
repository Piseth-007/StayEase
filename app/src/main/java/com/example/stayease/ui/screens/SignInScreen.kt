package com.example.stayease.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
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
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.AppSurface
import com.example.stayease.ui.theme.AppSurfaceSubtle
import com.example.stayease.ui.theme.BorderLight
import com.example.stayease.ui.theme.DividerLight
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.StatusConfirmedText
import com.example.stayease.ui.theme.StatusRejectedBg
import com.example.stayease.ui.theme.StatusRejectedText
import com.example.stayease.ui.theme.StayEaseSpacing
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextPrimary
import com.example.stayease.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onSignedIn: (User) -> Unit,
    modifier: Modifier = Modifier,
    repository: StayEaseRepository = StayEaseRepositoryProvider.repository,
    onContinueAsGuest: () -> Unit = {},
) {
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    // Not saveable: the request is cancelled on rotation, and a restored "true" would lock the form.
    var isLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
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
        "network" in lower -> "Network connection error. Please check your internet and retry."
        "too-many-requests" in lower -> "Too many attempts. Please wait a moment and try again."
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
        if (!isBusy) {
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
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = ForestGreen,
        unfocusedLabelColor = TextSecondary,
        cursorColor = ForestGreen,
        focusedContainerColor = AppSurface,
        unfocusedContainerColor = AppSurface,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Clean Natural Brand Header (No heavy dark photo overlay)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StayEaseLogoMark(size = 42.dp)
                StayEaseWordmark(fontSize = 24.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isCreateAccount) "Create your account" else "Welcome back",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = if (isCreateAccount) {
                        "Join StayEase to save rooms and track bookings across Cambodia."
                    } else {
                        "Sign in to manage your bookings and saved rooms."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        // 2. Clean Auth Form Container
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(StayEaseSpacing.cardRadius),
            color = AppSurface,
            border = BorderStroke(1.dp, BorderLight),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AuthModeSwitcher(
                    isCreateAccount = isCreateAccount,
                    enabled = !isBusy,
                    onModeSelected = { selected ->
                        isCreateAccount = selected
                        clearErrors()
                    },
                )

                AnimatedVisibility(visible = isCreateAccount) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            clearErrors()
                        },
                        enabled = !isBusy,
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Sokha Chan") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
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
                    enabled = !isBusy,
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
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
                    enabled = !isBusy,
                    label = { Text("Password") },
                    placeholder = {
                        Text(if (isCreateAccount) "Minimum 6 characters" else "Enter your password")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = if (password.isNotEmpty()) {
                        {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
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
                        enabled = !isBusy,
                        label = { Text("Confirm Password") },
                        placeholder = { Text("Re-enter password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        trailingIcon = if (confirmPassword.isNotEmpty()) {
                            {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                        colors = textFieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitAction() }),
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
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isBusy) { showForgotPasswordDialog = true }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

                AnimatedVisibility(visible = displayedError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = StatusRejectedBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = StatusRejectedText,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = displayedError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusRejectedText,
                            )
                        }
                    }
                }

                Button(
                    onClick = submitAction,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isCreateAccount) "Creating account..." else "Signing in...",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    } else {
                        Text(
                            text = if (isCreateAccount) "Create Account" else "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = DividerLight)
                    Text("or", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = DividerLight)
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
                    shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                    border = BorderStroke(1.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppSurface,
                        contentColor = TextPrimary,
                    ),
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Connecting Google...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_google_logo),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                    }
                }
            }
        }

        // 3. Footer Mode Switch & Guest Browse
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextSecondary)) {
                        append(if (isCreateAccount) "Already have an account? " else "New to StayEase? ")
                    }
                    withStyle(SpanStyle(color = ForestGreen, fontWeight = FontWeight.SemiBold)) {
                        append(if (isCreateAccount) "Sign In" else "Create Account")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !isBusy) {
                        isCreateAccount = !isCreateAccount
                        clearErrors()
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )

            TextButton(
                onClick = onContinueAsGuest,
                enabled = !isBusy,
            ) {
                Text(
                    text = "Continue browsing as Guest",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }

    if (showForgotPasswordDialog) {
        var resetEmail by remember(email) { mutableStateOf(email) }
        var resetError by remember { mutableStateOf<String?>(null) }
        var sending by remember { mutableStateOf(false) }
        var sent by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!sending) showForgotPasswordDialog = false },
            containerColor = AppSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Reset Password",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (sent) {
                        Text(
                            text = "A password reset link has been sent to $resetEmail.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusConfirmedText,
                        )
                    } else {
                        Text(
                            text = "Enter your email address and we'll send you a reset link.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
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
                            shape = RoundedCornerShape(StayEaseSpacing.inputRadius),
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (!resetError.isNullOrBlank()) {
                            Text(
                                text = resetError.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusRejectedText,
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
                        Text("Cancel", color = TextSecondary)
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
                                    if (success) sent = true
                                    else resetError = err ?: "Could not send reset email."
                                }
                            }
                        }
                    },
                    enabled = !sending,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(StayEaseSpacing.chipRadius),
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
        shape = RoundedCornerShape(12.dp),
        color = AppSurfaceSubtle,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(false to "Sign In", true to "Sign Up").forEach { (mode, label) ->
                val selected = isCreateAccount == mode
                Surface(
                    onClick = { onModeSelected(mode) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) AppSurface else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, BorderLight) else null,
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) ForestGreen else TextSecondary,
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

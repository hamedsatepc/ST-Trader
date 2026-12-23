package com.hamedsate.sttrader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private enum class AuthMethod { EMAIL, PHONE }

@Composable
internal fun AuthenticationScreen(
    onBack: () -> Unit,
    onAuthenticated: (String) -> Unit,
    onGuest: () -> Unit
) {
    var method by remember { mutableStateOf(AuthMethod.EMAIL) }
    var isRegistering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpRequested by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val configured = SupabaseAuthRepository.isConfigured

    Column(
        modifier = Modifier.fillMaxSize()
            .background(CanvasBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Navy)
            }
            Column(Modifier.weight(1f)) {
                Text("ST Trader", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("Your account", color = Muted, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.size(58.dp).background(SoftGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = GreenDark, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("Welcome to ST Trader", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Sign in or create an account to keep your trading workspace connected.",
            color = Muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )

        if (!configured) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                shape = RoundedCornerShape(17.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBlue)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Cloud sign-in is not connected yet", color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "The Supabase project URL and publishable key still need to be added to the GitHub Actions variables. Guest Mode is available now.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().background(White, RoundedCornerShape(15.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AuthMethodButton(
                title = "Email",
                selected = method == AuthMethod.EMAIL,
                modifier = Modifier.weight(1f),
                onClick = {
                    method = AuthMethod.EMAIL
                    error = null
                    message = null
                }
            )
            AuthMethodButton(
                title = "Phone",
                selected = method == AuthMethod.PHONE,
                modifier = Modifier.weight(1f),
                onClick = {
                    method = AuthMethod.PHONE
                    error = null
                    message = null
                }
            )
        }

        Spacer(Modifier.height(14.dp))
        if (method == AuthMethod.EMAIL) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    isRegistering = false
                    error = null
                    message = null
                }) {
                    Text("Sign in", color = if (!isRegistering) GreenDark else Muted, fontWeight = FontWeight.Bold)
                }
                Text("·", color = Muted)
                TextButton(onClick = {
                    isRegistering = true
                    error = null
                    message = null
                }) {
                    Text("Create account", color = if (isRegistering) GreenDark else Muted, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; error = null },
                label = { Text("Email address") },
                placeholder = { Text("name@example.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = !busy
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !busy
            )
            Spacer(Modifier.height(15.dp))
            Button(
                onClick = {
                    error = null
                    message = null
                    val cleanEmail = email.trim()
                    if (!cleanEmail.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
                        error = "Enter a valid email address."
                    } else if (password.length < 8) {
                        error = "Use a password with at least 8 characters."
                    } else if (configured) {
                        scope.launch {
                            busy = true
                            try {
                                if (isRegistering) {
                                    val hasSession = SupabaseAuthRepository.registerWithEmail(cleanEmail, password)
                                    if (hasSession) {
                                        onAuthenticated(cleanEmail)
                                    } else {
                                        message = "Your account request was accepted. Check your email to confirm the address, then sign in."
                                    }
                                } else {
                                    SupabaseAuthRepository.signInWithEmail(cleanEmail, password)
                                    onAuthenticated(cleanEmail)
                                }
                            } catch (throwable: Throwable) {
                                error = authErrorMessage(throwable)
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                enabled = configured && !busy,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = White, strokeWidth = 2.dp)
                } else {
                    Text(if (isRegistering) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it.filter { char -> char.isDigit() || char == '+' }.take(16)
                    error = null
                },
                label = { Text("Phone number") },
                placeholder = { Text("+989121234567") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                enabled = !busy && !otpRequested
            )
            Text(
                "Use the international format, including the country code (for example +98...).",
                color = Muted,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp, start = 3.dp)
            )
            if (otpRequested) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter(Char::isDigit).take(6); error = null },
                    label = { Text("6-digit verification code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !busy
                )
            }
            Spacer(Modifier.height(15.dp))
            Button(
                onClick = {
                    error = null
                    message = null
                    if (!phone.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
                        error = "Enter a valid phone number in international format."
                    } else if (otpRequested && otp.length != 6) {
                        error = "Enter the 6-digit code sent to your phone."
                    } else if (configured) {
                        scope.launch {
                            busy = true
                            try {
                                if (!otpRequested) {
                                    SupabaseAuthRepository.sendPhoneCode(phone)
                                    otpRequested = true
                                    message = "A verification code has been requested. Enter it below."
                                } else {
                                    SupabaseAuthRepository.verifyPhoneCode(phone, otp)
                                    onAuthenticated(phone)
                                }
                            } catch (throwable: Throwable) {
                                error = authErrorMessage(throwable)
                            } finally {
                                busy = false
                            }
                        }
                    }
                },
                enabled = configured && !busy,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green)
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = White, strokeWidth = 2.dp)
                } else {
                    Text(if (otpRequested) "Verify code" else "Send verification code", fontWeight = FontWeight.Bold)
                }
            }
            if (otpRequested) {
                TextButton(onClick = {
                    otpRequested = false
                    otp = ""
                    message = null
                    error = null
                }) {
                    Text("Change phone number", color = GreenDark)
                }
            }
        }

        AnimatedVisibility(visible = message != null, enter = fadeIn()) {
            message?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    color = SoftGreen,
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenDark, modifier = Modifier.size(18.dp))
                        Text(it, color = GreenDark, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
        AnimatedVisibility(visible = error != null, enter = fadeIn()) {
            error?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    color = Color(0xFFFFEEEE),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(it, color = Color(0xFFB34343), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(12.dp))
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFE1E6EC)))
            Text("  OR  ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFE1E6EC)))
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(13.dp))
        Button(
            onClick = onGuest,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) {
            Text("Continue as Guest", color = White, fontWeight = FontWeight.Bold)
        }
        Text(
            "Guest Mode does not create a cloud account. Sign in later to use your account across devices.",
            color = Muted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
        Text(
            "Created by Hamed Sate",
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
        )
    }
}

@Composable
private fun AuthMethodButton(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (selected) SoftGreen else White,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            title,
            color = if (selected) GreenDark else Muted,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )
    }
}

@Composable
internal fun AccountScreen(
    isGuest: Boolean,
    accountLabel: String,
    onAccountAction: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("My account", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Manage your ST Trader access.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(62.dp).background(SoftGreen, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(
                        if (isGuest) Icons.Default.Person else Icons.Default.Email,
                        contentDescription = null,
                        tint = GreenDark,
                        modifier = Modifier.size(29.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(if (isGuest) "Guest Mode" else "Signed-in account", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(accountLabel, color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Surface(color = if (isGuest) SoftBlue else SoftGreen, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        if (isGuest) "LOCAL GUEST SESSION" else "SUPABASE AUTHENTICATED",
                        color = if (isGuest) Navy else GreenDark,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAccountAction,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isGuest) Green else Navy)
                ) {
                    Text(if (isGuest) "Sign in or create account" else "Sign out", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            if (isGuest) {
                "You are browsing without a cloud account. Create an account to sign in on multiple devices. Guest mode currently does not upload data to Supabase."
            } else {
                "Your identity is managed by Supabase Auth. User-specific profile data is protected with Row Level Security. Trading journal and watchlist cloud sync will be added in a later milestone."
            },
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 17.sp,
            modifier = Modifier.padding(horizontal = 3.dp)
        )
    }
}

private fun authErrorMessage(throwable: Throwable): String {
    val raw = throwable.message.orEmpty()
    val normalized = raw.lowercase()
    return when {
        "invalid login credentials" in normalized -> "The email or password is incorrect."
        "email not confirmed" in normalized -> "Confirm your email address before signing in."
        "rate limit" in normalized || "too many requests" in normalized -> "Too many attempts. Please wait before trying again."
        "phone" in normalized && "provider" in normalized -> "Phone sign-in is not enabled in the Supabase project."
        raw.isBlank() -> "Authentication failed. Please try again."
        else -> raw.take(220)
    }
}

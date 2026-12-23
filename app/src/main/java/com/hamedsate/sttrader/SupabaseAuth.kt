package com.hamedsate.sttrader

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.flow.first

/**
 * Supabase Auth access for ST Trader.
 *
 * Only the project URL and publishable client key are used in the Android app.
 * Never place a service_role or secret key in a mobile application.
 */
internal object SupabaseAuthRepository {
    private val projectUrl = BuildConfig.SUPABASE_URL.trim()
    private val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()

    val isConfigured: Boolean
        get() = projectUrl.startsWith("https://") &&
            projectUrl.endsWith(".supabase.co") &&
            publishableKey.isNotBlank()

    private val client by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        check(isConfigured) { "Supabase is not configured for this build." }
        createSupabaseClient(
            supabaseUrl = projectUrl,
            supabaseKey = publishableKey
        ) {
            install(Auth) {
                autoLoadFromStorage = true
                alwaysAutoRefresh = true
            }
        }
    }

    suspend fun restoreSession(): Boolean {
        if (!isConfigured) return false
        return runCatching {
            when (val status = client.auth.sessionStatus.first {
                it !is SessionStatus.Initializing
            }) {
                is SessionStatus.Authenticated -> true
                is SessionStatus.NotAuthenticated -> false
                is SessionStatus.RefreshFailure -> false
                SessionStatus.Initializing -> false
            }
        }.getOrDefault(false)
    }

    suspend fun registerWithEmail(email: String, password: String): Boolean {
        client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        // Supabase returns no active session when email confirmation is required.
        return client.auth.currentSessionOrNull() != null
    }

    suspend fun signInWithEmail(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun sendPhoneCode(phone: String) {
        client.auth.signInWith(OTP) {
            this.phone = phone.trim()
            createUser = true
        }
    }

    suspend fun verifyPhoneCode(phone: String, code: String) {
        client.auth.verifyPhoneOtp(
            type = OtpType.Phone.SMS,
            phone = phone.trim(),
            token = code.trim()
        )
    }

    suspend fun signOut() {
        if (isConfigured) client.auth.signOut()
    }
}

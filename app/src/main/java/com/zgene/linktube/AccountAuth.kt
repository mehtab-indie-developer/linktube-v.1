package com.zgene.linktube

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.ExternalAuthAction
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.abs

internal object LinkTubeAuth {
    private const val CALLBACK_SCHEME = "linktube"
    private const val CALLBACK_HOST = "auth"

    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    val callbackError = MutableStateFlow<String?>(null)

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = CALLBACK_SCHEME
                host = CALLBACK_HOST
                // Persist the Supabase access/refresh token pair across app restarts.
                autoSaveToStorage = true
                autoLoadFromStorage = true
                // Refresh expired access tokens while the stored refresh token is valid.
                alwaysAutoRefresh = true
                defaultExternalAuthAction = ExternalAuthAction.CustomTabs()
            }
        }
    }

    fun handleAuthIntent(intent: Intent) {
        val data = intent.data ?: return
        if (data.scheme != CALLBACK_SCHEME || data.host != CALLBACK_HOST) return

        val error = data.getQueryParameter("error_description")
            ?: data.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            callbackError.value = error
            return
        }

        if (!isConfigured) {
            callbackError.value = "Supabase is not configured in this app build."
            return
        }

        runCatching { client.handleDeeplinks(intent) }
            .onFailure { callbackError.value = it.message ?: "Google sign-in could not be completed." }
    }

    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    suspend fun signUpWithGoogle() {
        client.auth.signUpWith(Google)
    }

    fun isNewAccount(user: UserInfo?, requestedMode: String): Boolean {
        val createdAt = user?.createdAt?.toEpochMilliseconds()
        val lastSignInAt = user?.lastSignInAt?.toEpochMilliseconds()
        if (createdAt != null && lastSignInAt != null) {
            return abs(lastSignInAt - createdAt) <= 30_000L
        }
        return requestedMode == "signup"
    }

    fun clearCallbackError() {
        callbackError.value = null
    }
}

@Composable
internal fun LinkTubeAccountDialog(
    authReady: Boolean,
    busy: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to LinkTube",
                    color = Color(0xFF17233D),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sign in or create your LinkTube account with Google.",
                    color = Color(0xFF69758B),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))

                if (!authReady) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(8.dp),
                        color = Color(0xFF075FEA),
                        strokeWidth = 3.dp
                    )
                    Text("Checking your account…", color = Color(0xFF69758B), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                }

                Button(
                    onClick = onLogin,
                    enabled = authReady && !busy,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075FEA))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("G", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Spacer(Modifier.padding(horizontal = 5.dp))
                        Text("Login with Google", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onCreateAccount,
                    enabled = authReady && !busy,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Spacer(Modifier.padding(horizontal = 5.dp))
                        Text("Create Account with Google", fontWeight = FontWeight.Bold)
                    }
                }

                if (busy) {
                    Spacer(Modifier.height(10.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.padding(4.dp),
                        color = Color(0xFF075FEA),
                        strokeWidth = 3.dp
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = errorMessage,
                        color = Color(0xFFB42318),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Not now", color = Color(0xFF69758B), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
internal fun LinkTubeProfileSetupPlaceholder(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Profile Setup",
                color = Color(0xFF17233D),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your Google account is connected. The profile setup fields will be added in the next step.",
                color = Color(0xFF69758B),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            TextButton(onClick = onBack) {
                Text("Back to LinkTube", color = Color(0xFF075FEA), fontWeight = FontWeight.Bold)
            }
        }
    }
}

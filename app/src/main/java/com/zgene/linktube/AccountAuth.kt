package com.zgene.linktube

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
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
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.createSupabaseClient
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.abs

internal object LinkTubeAuth {
    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Postgrest)
            install(Storage)
            install(Auth) {
                // Persist the Supabase access/refresh token pair across app restarts.
                autoSaveToStorage = true
                autoLoadFromStorage = true
                // Refresh expired access tokens while the stored refresh token remains valid.
                alwaysAutoRefresh = true
            }
        }
    }

    /**
     * Uses Android Credential Manager instead of launching a browser-based OAuth redirect.
     * The picker includes all Google accounts on the device, not only previously authorized
     * LinkTube accounts.
     */
    suspend fun signInWithGoogle(context: Context, webClientId: String) {
        require(isConfigured) { "Supabase is not configured for this build." }
        require(webClientId.isNotBlank() && webClientId.endsWith(".apps.googleusercontent.com")) {
            "Add your Google Web Client ID to GOOGLE_WEB_CLIENT_ID in local.properties."
        }

        val activity = context.findActivity()
            ?: error("Could not open the Google account picker from this screen.")

        // Supabase compares the SHA-256 hash of the raw nonce with Google's ID-token claim.
        // Therefore send the hash to Google, but keep the raw nonce for Supabase's token exchange.
        val rawNonce = createSecureNonce()
        val googleNonce = sha256Hex(rawNonce)
        val credentialManager = CredentialManager.create(activity)
        val googleOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(webClientId)
            .setNonce(googleNonce)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val response = credentialManager.getCredential(
            context = activity,
            request = request
        )

        val returnedCredential = response.credential as? CustomCredential
            ?: error("Google did not return a supported sign-in credential.")
        require(returnedCredential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Google returned an unexpected credential type."
        }

        val googleCredential = GoogleIdTokenCredential.createFrom(returnedCredential.data)
        require(googleCredential.idToken.isNotBlank()) {
            "Google did not return an ID token. Please try again."
        }

        // Supabase hashes this raw nonce server-side before comparing it with the
        // SHA-256 nonce claim included in Google's ID token.
        client.auth.signInWith(IDToken) {
            idToken = googleCredential.idToken
            provider = Google
            this.nonce = rawNonce
        }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private fun createSecureNonce(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(
            bytes,
            Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING
        )
    }

    private fun Context.findActivity(): Activity? {
        var current: Context = this
        while (true) {
            when (current) {
                is Activity -> return current
                is ContextWrapper -> current = current.baseContext
                else -> return null
            }
        }
    }

    fun isNewAccount(user: UserInfo?, requestedMode: String): Boolean {
        val createdAt = user?.createdAt?.epochSeconds
        val lastSignInAt = user?.lastSignInAt?.epochSeconds
        if (createdAt != null && lastSignInAt != null) {
            // Supabase timestamps are Instants; compare their seconds directly.
            return abs(lastSignInAt - createdAt) <= 30L
        }
        return requestedMode == "signup"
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
            color = LinkTubeAppTheme.surface,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to LinkTube",
                    color = LinkTubeAppTheme.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sign in or create your LinkTube account with Google.",
                    color = LinkTubeAppTheme.mutedText,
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
                    Text("Checking your account…", color = LinkTubeAppTheme.mutedText, fontSize = 12.sp)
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
                        Text("G", color = LinkTubeAppTheme.surface, fontWeight = FontWeight.Black, fontSize = 18.sp)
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
                    Text("Not now", color = LinkTubeAppTheme.mutedText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
internal fun LinkTubeProfileSetupPlaceholder(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = LinkTubeAppTheme.surface) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Profile Setup",
                color = LinkTubeAppTheme.text,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your Google account is connected. The profile setup fields will be added in the next step.",
                color = LinkTubeAppTheme.mutedText,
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

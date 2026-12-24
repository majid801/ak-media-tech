package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.CompanyData
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.HoloCard
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.StatusBadge
import com.example.ui.components.TechBannerImage
import com.example.ui.components.TechverseBackdrop
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite

@Composable
fun AuthScreen(
    reducedMotion: Boolean,
    onReplayIntro: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Silent auto sign-in on startup (uses GetGoogleIdOption in its own single-option request)
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { },
            scope = scope
        )
    }

    TechverseBackdrop(reducedMotion = reducedMotion) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TechBannerImage(
                    drawableRes = R.drawable.img_techverse_hero,
                    contentDescription = "AK Media Tech Techverse digital environment",
                    aspectRatio = 16f / 10f,
                    overlayContent = {
                        Column {
                            StatusBadge(label = CompanyData.SYSTEM_CODE, color = NeonCyan)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = CompanyData.COMPANY_NAME,
                                style = MaterialTheme.typography.displaySmall,
                                color = SoftWhite
                            )
                            Text(
                                text = "${CompanyData.TAGLINE}  •  ${CompanyData.SLOGAN}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                        }
                    }
                )

                Spacer(Modifier.height(20.dp))

                HoloCard(
                    accent = NeonCyan,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Text(
                        text = "Sign in to AK Media Tech",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SoftWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Access your service enquiries, quotation tracking, saved courses & projects, and Gemini-powered AI assistant securely with Google.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Protected Cloud Sync & Personal Tracking", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Live Gemini AI Customer Assistant", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Zero-Trust Google Sign-In via Credential Manager", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCrimson,
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = MidnightBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MidnightBlack,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Connecting...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text(
                                text = "Sign in with Google",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Need immediate help? Reach Khammam Desk directly:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                Spacer(Modifier.height(8.dp))
                QuickContactStrip(context = context)

                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = onReplayIntro,
                    modifier = Modifier.testTag("auth_replay_intro_button")
                ) {
                    Text("Replay Techverse Intro", color = NeonCyan)
                }
            }
        }
    }
}

package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CompanyData
import com.example.ui.components.InteractiveHoloCore
import com.example.ui.components.StatusBadge
import com.example.ui.components.TechverseBackdrop
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OutlineNavy
import com.example.ui.theme.SoftWhite

@Composable
fun IntroScreen(
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    onEnterTechverse: () -> Unit,
) {
    // Audio disabled by default per specification
    var soundEnabled by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    val toneGen = remember {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 25)
        } catch (_: Exception) {
            null
        }
    }
    DisposableEffect(Unit) {
        onDispose { toneGen?.release() }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing)
            )
            if (soundEnabled) {
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
            }
        }
    }

    val statusText = when {
        progress.value < 0.35f -> "INITIALIZING DIGITAL ENVIRONMENT..."
        progress.value < 0.72f -> "CALIBRATING IMMERSIVE MODULES..."
        progress.value < 0.99f -> "LINKING AI & CLOUD SERVICES..."
        else -> "SYSTEM READY — WELCOME TO TECHVERSE 001"
    }

    TechverseBackdrop(reducedMotion = reducedMotion) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top controls: sound (off by default), reduced motion, skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                soundEnabled = !soundEnabled
                                if (soundEnabled) toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 60)
                            },
                            modifier = Modifier.testTag("intro_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (soundEnabled) "Disable intro sound" else "Enable intro sound",
                                tint = if (soundEnabled) NeonCyan else MutedSlate
                            )
                        }
                        IconButton(
                            onClick = onToggleReducedMotion,
                            modifier = Modifier.testTag("intro_motion_toggle")
                        ) {
                            Icon(
                                imageVector = if (reducedMotion) Icons.Rounded.MotionPhotosOff else Icons.Rounded.MotionPhotosOn,
                                contentDescription = if (reducedMotion) "Enable animations" else "Reduce motion",
                                tint = if (reducedMotion) NeonPurple else MutedSlate
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onEnterTechverse,
                        modifier = Modifier.testTag("skip_intro_button")
                    ) {
                        Text("Skip Intro", color = SoftWhite)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                StatusBadge(
                    label = if (progress.value >= 1f) "ONLINE • READY" else "BOOT SEQUENCE",
                    color = if (progress.value >= 1f) EmeraldSignal else NeonCyan
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Drag-to-rotate 3D holographic wireframe core
                InteractiveHoloCore(
                    sizeDp = 210.dp,
                    reducedMotion = reducedMotion
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Drag core to rotate in 3D",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = CompanyData.COMPANY_NAME.uppercase(),
                    style = MaterialTheme.typography.displayLarge,
                    color = SoftWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = CompanyData.SYSTEM_CODE,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${CompanyData.TAGLINE}  •  ${CompanyData.SLOGAN}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                LinearProgressIndicator(
                    progress = { progress.value },
                    color = NeonCyan,
                    trackColor = OutlineNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onEnterTechverse,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = MidnightBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("enter_techverse_button")
                ) {
                    Text(
                        text = "Enter Techverse",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

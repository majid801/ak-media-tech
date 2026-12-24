package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CompanyData
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OutlineNavy
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SoftWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object NavRoutes {
    const val HOME = "home"
    const val PROFILE_COMPANY = "company_profile"
    const val SERVICES = "services"
    const val SERVICE_DETAIL = "service_detail/{serviceId}"
    const val AI_LAB = "ai_lab"
    const val IMMERSIVE_LAB = "immersive_lab"
    const val CREATIVE_STUDIO = "creative_studio"
    const val ACADEMY = "academy"
    const val PROJECTS = "projects"
    const val PORTFOLIO = "portfolio"
    const val ENQUIRY = "enquiry"
    const val AI_ASSISTANT = "ai_assistant"
    const val ACCOUNT = "account"
    const val ADMIN = "admin"

    fun serviceDetail(serviceId: String) = "service_detail/$serviceId"
}

data class CommandEntry(
    val code: String,
    val title: String,
    val subtitle: String,
    val route: String,
    val accent: Color,
)

val TECHVERSE_COMMANDS = listOf(
    CommandEntry("00", "SYSTEM HOME", "Overview & interactive core", NavRoutes.HOME, NeonCyan),
    CommandEntry("01", "COMPANY PROFILE", "About, vision, FAQ & contact", NavRoutes.PROFILE_COMPANY, ElectricBlue),
    CommandEntry("02", "SERVICE COMMAND", "Video, YouTube, Web, App & AI", NavRoutes.SERVICES, NeonPurple),
    CommandEntry("03", "AI LABORATORY", "Applied AI & Gemini Assistant", NavRoutes.AI_LAB, ElectricBlue),
    CommandEntry("04", "IMMERSIVE TECH", "AR/VR, Games, Web & Apps Labs", NavRoutes.IMMERSIVE_LAB, NeonCyan),
    CommandEntry("05", "CREATIVE STUDIO", "Media production & studio showcase", NavRoutes.CREATIVE_STUDIO, NeonPurple),
    CommandEntry("06", "LEARNING ACADEMY", "AI Video Making & Spoken English", NavRoutes.ACADEMY, AmberSignal),
    CommandEntry("07", "INNOVATION PROJECTS", "AI Robotics & Science kits", NavRoutes.PROJECTS, EmeraldSignal),
    CommandEntry("08", "PORTFOLIO ARCHIVE", "Searchable project archive", NavRoutes.PORTFOLIO, NeonCyan),
    CommandEntry("09", "COMMUNICATION TERMINAL", "Submit enquiry & track status", NavRoutes.ENQUIRY, EmeraldSignal),
)

@Composable
fun TechverseBackdrop(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val phase = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "bg_pulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_phase"
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightBlack, DeepNavy, MidnightBlack)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Subtle ambient radial glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.14f),
                    radius = w * 0.65f
                ),
                center = Offset(w * 0.85f, h * 0.14f),
                radius = w * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(w * 0.15f, h * 0.62f),
                    radius = w * 0.7f
                ),
                center = Offset(w * 0.15f, h * 0.62f),
                radius = w * 0.7f
            )
            // Subtle drifting star/node particles
            val count = 18
            for (i in 0 until count) {
                val baseX = ((i * 73 % 100) / 100f) * w
                val baseY = ((i * 41 % 100) / 100f) * h
                val driftY = if (reducedMotion) 0f else sin((phase * 2f * PI + i).toDouble()).toFloat() * 14f
                val alpha = 0.12f + (i % 4) * 0.05f
                drawCircle(
                    color = if (i % 2 == 0) NeonCyan.copy(alpha = alpha) else NeonPurple.copy(alpha = alpha),
                    radius = (1.5f + (i % 3)).dp.toPx(),
                    center = Offset(baseX, (baseY + driftY).coerceIn(0f, h))
                )
            }
        }
        content()
    }
}

@Composable
fun HoloCard(
    modifier: Modifier = Modifier,
    accent: Color = NeonCyan,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val baseModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = PanelNavy.copy(alpha = 0.88f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(accent.copy(alpha = 0.50f), OutlineNavy.copy(alpha = 0.6f))
            )
        ),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun TerminalSectionHeader(
    code: String,
    title: String,
    subtitle: String? = null,
    accent: Color = NeonCyan,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$code // TECHVERSE 001",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = SoftWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun TechBannerImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f,
    overlayContent: (@Composable () -> Unit)? = null,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(20.dp))
            .background(PanelNavy)
    ) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MidnightBlack.copy(alpha = 0.35f),
                            MidnightBlack.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        if (overlayContent != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                overlayContent()
            }
        }
    }
}

/**
 * Interactive 3D wireframe cube & orbital gyroscope rendered smoothly on Compose Canvas.
 * Drag horizontally or vertically to rotate in 3D space!
 */
@Composable
fun InteractiveHoloCore(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 180.dp,
    reducedMotion: Boolean = false,
) {
    var dragYaw by remember { mutableFloatStateOf(0f) }
    var dragPitch by remember { mutableFloatStateOf(0.45f) }

    val autoSpin = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "holo_core")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spin"
        ).value
    }

    val pulse = if (reducedMotion) {
        0.7f
    } else {
        val transition = rememberInfiniteTransition(label = "holo_pulse")
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        ).value
    }

    val vertices = remember {
        listOf(
            floatArrayOf(-1f, -1f, -1f), floatArrayOf(1f, -1f, -1f),
            floatArrayOf(1f, 1f, -1f), floatArrayOf(-1f, 1f, -1f),
            floatArrayOf(-1f, -1f, 1f), floatArrayOf(1f, -1f, 1f),
            floatArrayOf(1f, 1f, 1f), floatArrayOf(-1f, 1f, 1f),
        )
    }
    val edges = remember {
        listOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 0,
            4 to 5, 5 to 6, 6 to 7, 7 to 4,
            0 to 4, 1 to 5, 2 to 6, 3 to 7
        )
    }
    val innerVerts = remember {
        listOf(
            floatArrayOf(0f, -1.15f, 0f),
            floatArrayOf(0f, 1.15f, 0f),
            floatArrayOf(-0.9f, 0f, 0f),
            floatArrayOf(0.9f, 0f, 0f),
            floatArrayOf(0f, 0f, -0.9f),
            floatArrayOf(0f, 0f, 0.9f),
        )
    }
    val innerEdges = remember {
        listOf(
            0 to 2, 0 to 3, 0 to 4, 0 to 5,
            1 to 2, 1 to 3, 1 to 4, 1 to 5,
            2 to 4, 4 to 3, 3 to 5, 5 to 2
        )
    }

    Box(
        modifier = modifier
            .size(sizeDp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    dragYaw += dragAmount.x * 0.012f
                    dragPitch = (dragPitch + dragAmount.y * 0.012f).coerceIn(-1.4f, 1.4f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = min(size.width, size.height) * 0.28f
            val yaw = autoSpin + dragYaw
            val pitch = dragPitch

            val cosY = cos(yaw)
            val sinY = sin(yaw)
            val cosP = cos(pitch)
            val sinP = sin(pitch)

            fun project(v: FloatArray, scale: Float): Offset {
                val x1 = v[0] * cosY - v[2] * sinY
                val z1 = v[0] * sinY + v[2] * cosY
                val y2 = v[1] * cosP - z1 * sinP
                val z2 = v[1] * sinP + z1 * cosP
                val persp = 3.2f / (3.2f + z2 * 0.65f)
                return Offset(cx + x1 * scale * persp, cy + y2 * scale * persp)
            }

            // Outer ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.20f * pulse),
                        NeonPurple.copy(alpha = 0.10f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.95f
                ),
                center = Offset(cx, cy),
                radius = radius * 1.95f
            )

            // Orbital dashed ring
            drawCircle(
                color = NeonCyan.copy(alpha = 0.35f),
                radius = radius * 1.55f,
                center = Offset(cx, cy),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), autoSpin * 40f)
                )
            )

            // Outer cube
            val outerPts = vertices.map { project(it, radius) }
            edges.forEach { (a, b) ->
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.9f), NeonPurple.copy(alpha = 0.85f)),
                        start = outerPts[a],
                        end = outerPts[b]
                    ),
                    start = outerPts[a],
                    end = outerPts[b],
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            outerPts.forEach { pt ->
                drawCircle(color = SoftWhite, radius = 3.dp.toPx(), center = pt)
            }

            // Inner octahedron core
            val innerPts = innerVerts.map { project(it, radius * 0.68f) }
            innerEdges.forEach { (a, b) ->
                drawLine(
                    color = ElectricBlue.copy(alpha = 0.78f * pulse),
                    start = innerPts[a],
                    end = innerPts[b],
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawCircle(
                color = NeonCyan.copy(alpha = 0.85f * pulse),
                radius = 5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun enquiryStatusColor(status: String): Color = when (status.uppercase()) {
    "NEW" -> NeonCyan
    "IN_REVIEW" -> AmberSignal
    "QUOTED" -> NeonPurple
    "IN_PROGRESS" -> ElectricBlue
    "CLOSED" -> EmeraldSignal
    else -> MutedSlate
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandTerminalSheet(
    currentRoute: String,
    isAdmin: Boolean,
    onNavigate: (String) -> Unit,
    onRestartIntro: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepNavy,
        contentColor = SoftWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "COMMAND NAVIGATION",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan
                    )
                    Text(
                        text = "TECHVERSE 001 Directory",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SoftWhite
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_command_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close command menu",
                        tint = MutedSlate
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(TECHVERSE_COMMANDS) { entry ->
                    val isActive = currentRoute == entry.route
                    HoloCard(
                        accent = if (isActive) entry.accent else OutlineNavy,
                        onClick = {
                            onDismiss()
                            onNavigate(entry.route)
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cmd_${entry.code}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.code,
                                style = MaterialTheme.typography.labelMedium,
                                color = entry.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (isActive) entry.accent else MutedSlate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HoloCard(
                            accent = NeonPurple,
                            onClick = {
                                onDismiss()
                                onNavigate(NavRoutes.AI_ASSISTANT)
                            },
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cmd_ai_assistant")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("AI Assistant", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                            }
                        }
                        HoloCard(
                            accent = ElectricBlue,
                            onClick = {
                                onDismiss()
                                onRestartIntro()
                            },
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cmd_restart_intro")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Replay, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Replay Intro", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                            }
                        }
                    }
                }
                if (isAdmin) {
                    item {
                        HoloCard(
                            accent = AmberSignal,
                            onClick = {
                                onDismiss()
                                onNavigate(NavRoutes.ADMIN)
                            },
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cmd_admin_console")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AdminPanelSettings, null, tint = AmberSignal, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("ADMIN COMMAND CENTRE", style = MaterialTheme.typography.titleSmall, color = AmberSignal)
                                    Text("Manage enquiries, courses, projects & settings", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickContactStrip(context: Context, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HoloCard(
            accent = NeonCyan,
            onClick = { dialCompanyPhone(context) },
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("action_call_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "Call AK Media Tech", tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Call", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
            }
        }
        HoloCard(
            accent = EmeraldSignal,
            onClick = { openWhatsApp(context) },
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("action_whatsapp_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Chat, contentDescription = "WhatsApp AK Media Tech", tint = EmeraldSignal, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("WhatsApp", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
            }
        }
        HoloCard(
            accent = NeonPurple,
            onClick = { openCompanyMaps(context) },
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("action_maps_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = "Open location in Maps", tint = NeonPurple, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Map", style = MaterialTheme.typography.labelLarge, color = SoftWhite)
            }
        }
    }
}

fun dialCompanyPhone(context: Context) {
    safeStartIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${CompanyData.PHONE_RAW}")))
}

fun openWhatsApp(context: Context, message: String = "Hello AK Media Tech, I would like to enquire.") {
    val encoded = Uri.encode(message)
    safeStartIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse("${CompanyData.WHATSAPP_URL}?text=$encoded")))
}

fun openCompanyMaps(context: Context) {
    val q = Uri.encode(CompanyData.FULL_ADDRESS)
    safeStartIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$q")))
}

private fun safeStartIntent(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No compatible app found on this device.", Toast.LENGTH_SHORT).show()
    }
}

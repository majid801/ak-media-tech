package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSetting
import com.example.data.CompanyData
import com.example.data.EnquiryRecord
import com.example.ui.components.HoloCard
import com.example.ui.components.InteractiveHoloCore
import com.example.ui.components.NavRoutes
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.StatusBadge
import com.example.ui.components.TechBannerImage
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VividMagenta

@Composable
fun HomeScreen(
    userDisplayName: String,
    reducedMotion: Boolean,
    appSetting: AppSetting?,
    myEnquiries: List<EnquiryRecord>,
    isAdmin: Boolean,
    onNavigate: (String) -> Unit,
    onOpenCommandSheet: () -> Unit,
    onStartEnquiry: (type: String, title: String) -> Unit,
) {
    val context = LocalContext.current
    val firstName = userDisplayName.trim().substringBefore(" ").ifBlank { "Creator" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Optional Admin Announcement Banner (only shown if actually configured in Firestore)
        if (!appSetting?.announcement.isNullOrBlank()) {
            item {
                HoloCard(accent = AmberSignal, contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Campaign, null, tint = AmberSignal, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = appSetting!!.announcement,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftWhite
                        )
                    }
                }
            }
        }

        // Hero Section
        item {
            TechBannerImage(
                drawableRes = R.drawable.img_techverse_hero,
                contentDescription = "AK Media Tech Techverse 001 Hero Environment",
                aspectRatio = 16f / 11f,
                overlayContent = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(label = "00 • SYSTEM ONLINE", color = EmeraldSignal)
                            if (isAdmin) {
                                Spacer(Modifier.width(8.dp))
                                StatusBadge(label = "ADMIN", color = AmberSignal)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Welcome, $firstName",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = CompanyData.HERO_HEADLINE,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = CompanyData.HERO_SUBTITLE,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            )
        }

        // Quick Action CTAs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onStartEnquiry("QUOTE", "General Project Quotation") },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBlack),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_request_quote_button")
                ) {
                    Text("Request Quote", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenCommandSheet,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_command_nav_button")
                ) {
                    Icon(Icons.Rounded.Terminal, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("00–09 Nav", color = SoftWhite, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // AI Assistant Entry Card
        item {
            HoloCard(
                accent = NeonPurple,
                onClick = { onNavigate(NavRoutes.AI_ASSISTANT) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_ai_assistant_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(label = "AI ASSISTANT • LIVE", color = NeonPurple)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Ask AK Media Tech AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Get verified answers on services, courses, labs, student projects & enquiries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Open AI Assistant",
                        tint = NeonPurple,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // Interactive 3D Holo Core Module
        item {
            HoloCard(
                accent = NeonCyan,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InteractiveHoloCore(
                        sizeDp = 112.dp,
                        reducedMotion = reducedMotion
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = CompanyData.SLOGAN,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Interactive Core",
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Drag the hologram to explore in 3D, or jump straight into your active enquiries (${myEnquiries.size}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(
                            onClick = { onNavigate(NavRoutes.ENQUIRY) },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                        ) {
                            Text("Track Enquiries", color = NeonCyan)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Services Carousel
        item {
            TerminalSectionHeader(
                code = "02",
                title = "Core Services",
                accent = NeonCyan,
                trailing = {
                    TextButton(onClick = { onNavigate(NavRoutes.SERVICES) }) {
                        Text("View All", color = NeonCyan)
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(CompanyData.SERVICES) { service ->
                    HoloCard(
                        accent = service.accent,
                        onClick = { onNavigate(NavRoutes.serviceDetail(service.id)) },
                        modifier = Modifier
                            .width(210.dp)
                            .testTag("home_service_${service.id}")
                    ) {
                        Icon(
                            imageVector = service.icon,
                            contentDescription = service.title,
                            tint = service.accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = service.shortTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = service.accent
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = service.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = service.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Technology Labs Grid
        item {
            TerminalSectionHeader(
                code = "03–04",
                title = "Technology Labs",
                subtitle = "Hands-on innovation spaces",
                accent = ElectricBlue
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HoloCard(
                    accent = ElectricBlue,
                    onClick = { onNavigate(NavRoutes.AI_LAB) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("AI LAB", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                    Spacer(Modifier.height(4.dp))
                    Text("Applied AI & Assistant Demos", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                }
                HoloCard(
                    accent = VividMagenta,
                    onClick = { onNavigate(NavRoutes.IMMERSIVE_LAB) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("AR & VR LAB", style = MaterialTheme.typography.labelMedium, color = VividMagenta)
                    Spacer(Modifier.height(4.dp))
                    Text("Spatial, Games, Web & Apps", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                }
            }
        }

        // Academy, Studio, Projects & Portfolio Quick Tiles
        item {
            TerminalSectionHeader(
                code = "05–08",
                title = "Explore Ecosystem",
                accent = AmberSignal
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HoloCard(
                        accent = NeonPurple,
                        onClick = { onNavigate(NavRoutes.CREATIVE_STUDIO) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("05 • STUDIO", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Spacer(Modifier.height(4.dp))
                        Text("Creative Media Studio", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                    }
                    HoloCard(
                        accent = AmberSignal,
                        onClick = { onNavigate(NavRoutes.ACADEMY) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("06 • ACADEMY", style = MaterialTheme.typography.labelSmall, color = AmberSignal)
                        Spacer(Modifier.height(4.dp))
                        Text("Courses & English", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HoloCard(
                        accent = EmeraldSignal,
                        onClick = { onNavigate(NavRoutes.PROJECTS) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("07 • PROJECTS", style = MaterialTheme.typography.labelSmall, color = EmeraldSignal)
                        Spacer(Modifier.height(4.dp))
                        Text("Robotics & Science", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                    }
                    HoloCard(
                        accent = NeonCyan,
                        onClick = { onNavigate(NavRoutes.PORTFOLIO) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("08 • PORTFOLIO", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        Spacer(Modifier.height(4.dp))
                        Text("Archive & Demos", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                    }
                }
            }
        }

        // Verified Contact Card
        item {
            TerminalSectionHeader(
                code = "01",
                title = "Connect With Khammam Desk",
                accent = NeonCyan,
                trailing = {
                    TextButton(onClick = { onNavigate(NavRoutes.PROFILE_COMPANY) }) {
                        Text("About", color = NeonCyan)
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            HoloCard(accent = NeonCyan) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.LocationOn, null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(CompanyData.PHONE_DISPLAY, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Spacer(Modifier.height(2.dp))
                        Text(CompanyData.FULL_ADDRESS, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        if (!appSetting?.businessHours.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Hours: ${appSetting!!.businessHours}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                QuickContactStrip(context = context)
            }
        }
    }
}

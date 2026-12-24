package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSetting
import com.example.data.CompanyData
import com.example.ui.components.HoloCard
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.StatusBadge
import com.example.ui.components.TechBannerImage
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite

@Composable
fun CompanyProfileScreen(appSetting: AppSetting?) {
    val context = LocalContext.current
    var expandedFaq by remember { mutableIntStateOf(-1) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "01",
                title = "Company Profile",
                subtitle = "${CompanyData.TAGLINE} • ${CompanyData.SECONDARY_TAGLINE}",
                accent = ElectricBlue
            )
        }

        item {
            TechBannerImage(
                drawableRes = R.drawable.img_techverse_hero,
                contentDescription = "AK Media Tech identity visual",
                aspectRatio = 16f / 9f,
                overlayContent = {
                    Column {
                        StatusBadge(label = CompanyData.SLOGAN, color = NeonCyan)
                        Spacer(Modifier.height(6.dp))
                        Text(CompanyData.COMPANY_NAME, style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
                    }
                }
            )
        }

        item {
            HoloCard(accent = NeonCyan) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Visibility, null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Vision", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                Spacer(Modifier.height(6.dp))
                Text(CompanyData.VISION_TEXT, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(14.dp))
                Text("Mission", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(6.dp))
                Text(CompanyData.MISSION_TEXT, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        }

        item {
            HoloCard(accent = ElectricBlue) {
                Text("Contact & Location", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Phone, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(CompanyData.PHONE_DISPLAY, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.LocationOn, null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(CompanyData.FULL_ADDRESS, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                }
                if (!appSetting?.businessHours.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Operating Hours: ${appSetting!!.businessHours}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                }
                if (!appSetting?.whatsappNote.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(appSetting!!.whatsappNote, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                }
                Spacer(Modifier.height(12.dp))
                QuickContactStrip(context = context)
            }
        }

        item {
            Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
        }

        itemsIndexed(CompanyData.FAQ_ITEMS) { index, faq ->
            val isOpen = expandedFaq == index
            HoloCard(
                accent = if (isOpen) NeonCyan else ElectricBlue,
                onClick = { expandedFaq = if (isOpen) -1 else index }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = faq.question,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isOpen) "Collapse" else "Expand",
                        tint = NeonCyan
                    )
                }
                AnimatedVisibility(visible = isOpen) {
                    Text(
                        text = faq.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        item {
            HoloCard(accent = NeonPurple) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Policy, null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Privacy & Terms Summary", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Privacy Policy: Your Google account profile, saved bookmarks, AI chat messages, and submitted enquiries are stored securely in your private cloud account scope and visible only to you and authorized AK Media Tech administrators handling your request.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Terms & Notice: All demonstration showcase items are marked as Sample Concept Demos. Exact course fees, project pricing, batch schedules, and formal service terms are provided directly upon enquiry and remain configurable by AK Media Tech.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }
    }
}

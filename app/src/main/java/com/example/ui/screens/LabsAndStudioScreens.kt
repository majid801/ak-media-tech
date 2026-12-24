package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogProject
import com.example.data.CompanyData
import com.example.ui.components.HoloCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TechBannerImage
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.VividMagenta

@Composable
fun AiLabScreen(
    onOpenAiAssistant: () -> Unit,
    onEnquire: (type: String, title: String) -> Unit,
) {
    val aiLab = CompanyData.TECH_LABS.first { it.id == "ai_lab" }
    val aiService = CompanyData.SERVICES.first { it.id == "ai_solutions" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "03",
                title = "AI Laboratory",
                subtitle = "Applied artificial intelligence, creative tooling, and live customer assistant.",
                accent = ElectricBlue
            )
        }
        item {
            TechBannerImage(
                drawableRes = R.drawable.img_ai_lab_banner,
                contentDescription = "AK Media Tech AI and Robotics Lab",
                aspectRatio = 16f / 9f,
                overlayContent = {
                    Column {
                        StatusBadge(label = "AI LAB • INTERACTIVE", color = ElectricBlue)
                        Spacer(Modifier.height(6.dp))
                        Text("Explore Applied AI & Robotics", style = MaterialTheme.typography.headlineSmall, color = SoftWhite)
                    }
                }
            )
        }
        item {
            HoloCard(accent = NeonPurple) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = NeonPurple, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Customer AI Assistant", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                        Text("Powered by live AI with verified AK Media Tech facts.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenAiAssistant,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = SoftWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_lab_launch_assistant_button")
                ) {
                    Text("Launch AI Assistant", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item {
            HoloCard(accent = ElectricBlue) {
                Text(aiLab.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(6.dp))
                Text(aiLab.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))
                aiLab.focusAreas.forEach { area ->
                    Text("•  $area", style = MaterialTheme.typography.bodyMedium, color = SoftWhite)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onEnquire("LAB", aiLab.title) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enquire About AI Lab", color = NeonCyan)
                }
            }
        }
        item {
            HoloCard(accent = NeonCyan) {
                Text("AI Solutions Workflow", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(6.dp))
                Text(aiService.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))
                aiService.workflowSteps.forEach { step ->
                    Text(step, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    Spacer(Modifier.height(4.dp))
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onEnquire("SERVICE", aiService.title) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request AI Solution Quote")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImmersiveTechLabScreen(
    onEnquire: (type: String, title: String) -> Unit,
) {
    val labs = CompanyData.TECH_LABS.filter { it.id != "ai_lab" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "04",
                title = "Immersive Technology",
                subtitle = "AR & VR Lab, Game Development, Website Making & Apps Making.",
                accent = VividMagenta
            )
        }
        item {
            TechBannerImage(
                drawableRes = R.drawable.img_ar_vr_lab,
                contentDescription = "AK Media Tech AR and VR immersive lab",
                aspectRatio = 16f / 9f,
                overlayContent = {
                    Column {
                        StatusBadge(label = "SPATIAL & INTERACTIVE", color = VividMagenta)
                        Spacer(Modifier.height(6.dp))
                        Text("AR / VR • Games • Web • Apps", style = MaterialTheme.typography.headlineSmall, color = SoftWhite)
                    }
                }
            )
        }
        items(labs) { lab ->
            HoloCard(accent = lab.accent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(lab.icon, null, tint = lab.accent, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(lab.subtitle, style = MaterialTheme.typography.labelSmall, color = lab.accent)
                        Text(lab.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(lab.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lab.focusAreas.forEach { area ->
                        StatusBadge(label = area, color = lab.accent)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onEnquire("LAB", lab.title) },
                    colors = ButtonDefaults.buttonColors(containerColor = lab.accent, contentColor = MidnightBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enquire for ${lab.title}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun CreativeStudioScreen(
    catalogProjects: List<CatalogProject>,
    onEnquire: (type: String, title: String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val studioRemote = catalogProjects.filter { it.showcaseSection == "CREATIVE_STUDIO" }
    val studioDemos = CompanyData.SAMPLE_DEMOS.filter { it.section == "CREATIVE_STUDIO" }

    val filteredRemote = studioRemote.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }
    val filteredDemos = studioDemos.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.categoryLabel.contains(query, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "05",
                title = "Creative Media Studio",
                subtitle = "Video Editing, YouTube Creation & Digital Storytelling.",
                accent = NeonPurple
            )
        }
        item {
            TechBannerImage(
                drawableRes = R.drawable.img_creative_studio,
                contentDescription = "AK Media Tech Creative Media Studio",
                aspectRatio = 16f / 9f,
                overlayContent = {
                    Column {
                        StatusBadge(label = "CREATE | EDIT | SHARE", color = NeonPurple)
                        Spacer(Modifier.height(6.dp))
                        Text("Story-Driven Production", style = MaterialTheme.typography.headlineSmall, color = SoftWhite)
                    }
                }
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search studio showcase") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_search_input")
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onEnquire("SERVICE", "Video Editing") },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = SoftWhite),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Video Editing")
                }
                Button(
                    onClick = { onEnquire("SERVICE", "YouTube Creation") },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSignal, contentColor = MidnightBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("YouTube Setup")
                }
            }
        }
        items(filteredRemote, key = { "remote_${it.id}" }) { proj ->
            HoloCard(accent = NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(label = proj.category.replace('_', ' '), color = NeonCyan)
                    if (proj.demoFlag) StatusBadge(label = "SAMPLE DEMO", color = AmberSignal)
                }
                Spacer(Modifier.height(8.dp))
                Text(proj.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(4.dp))
                Text(proj.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        }
        items(filteredDemos, key = { it.id }) { demo ->
            HoloCard(accent = demo.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(label = demo.categoryLabel, color = demo.accent)
                    StatusBadge(label = "SAMPLE DEMO", color = AmberSignal)
                }
                Spacer(Modifier.height(8.dp))
                Text(demo.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(4.dp))
                Text(demo.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        }
    }
}

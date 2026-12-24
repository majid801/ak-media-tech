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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CompanyData
import com.example.data.SavedBookmark
import com.example.data.ServiceItem
import com.example.ui.components.HoloCard
import com.example.ui.components.QuickContactStrip
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SoftWhite

@Composable
fun ServicesScreen(
    bookmarks: List<SavedBookmark>,
    onOpenService: (String) -> Unit,
    onToggleBookmark: (itemKey: String, category: String, title: String, subtitle: String) -> Unit,
    onEnquireService: (ServiceItem) -> Unit,
) {
    val savedKeys = bookmarks.map { it.itemKey }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "02",
                title = "Service Command",
                subtitle = "Explore AK Media Tech core digital media, software, and AI services."
            )
            Spacer(Modifier.height(4.dp))
        }

        items(CompanyData.SERVICES) { service ->
            val key = "service_${service.id}"
            val isSaved = key in savedKeys
            HoloCard(
                accent = service.accent,
                onClick = { onOpenService(service.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("service_card_${service.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = service.icon,
                        contentDescription = service.title,
                        tint = service.accent,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(label = service.shortTag, color = service.accent)
                        Spacer(Modifier.height(4.dp))
                        Text(service.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    }
                    IconButton(
                        onClick = {
                            onToggleBookmark(key, "SERVICE", service.title, service.shortTag)
                        },
                        modifier = Modifier.testTag("bookmark_service_${service.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove bookmark" else "Save service",
                            tint = if (isSaved) service.accent else MutedSlate
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(service.summary, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { onEnquireService(service) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = service.accent,
                            contentColor = MidnightBlack
                        ),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text("Enquire", style = MaterialTheme.typography.labelLarge)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Details", style = MaterialTheme.typography.labelLarge, color = service.accent)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = service.accent, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceDetailScreen(
    serviceId: String,
    bookmarks: List<SavedBookmark>,
    onBack: () -> Unit,
    onOpenService: (String) -> Unit,
    onToggleBookmark: (itemKey: String, category: String, title: String, subtitle: String) -> Unit,
    onEnquireService: (ServiceItem) -> Unit,
) {
    val context = LocalContext.current
    val service = CompanyData.SERVICES.firstOrNull { it.id == serviceId } ?: CompanyData.SERVICES.first()
    val key = "service_${service.id}"
    val isSaved = bookmarks.any { it.itemKey == key }
    val related = CompanyData.SERVICES.filter { it.id in service.relatedIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("service_detail_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SoftWhite)
                }
                StatusBadge(label = service.shortTag, color = service.accent)
                IconButton(
                    onClick = { onToggleBookmark(key, "SERVICE", service.title, service.shortTag) }
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Bookmark service",
                        tint = if (isSaved) service.accent else MutedSlate
                    )
                }
            }
        }

        item {
            HoloCard(accent = service.accent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(service.icon, null, tint = service.accent, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(service.title, style = MaterialTheme.typography.displaySmall, color = SoftWhite)
                }
                Spacer(Modifier.height(10.dp))
                Text(service.description, style = MaterialTheme.typography.bodyLarge, color = MutedSlate)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onEnquireService(service) },
                    colors = ButtonDefaults.buttonColors(containerColor = service.accent, contentColor = MidnightBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("service_detail_enquire_button")
                ) {
                    Text("Submit Enquiry / Request Quote", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            HoloCard(accent = NeonCyan) {
                Text("Key Features", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                service.features.forEach { feat ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = service.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(feat, style = MaterialTheme.typography.bodyMedium, color = SoftWhite)
                    }
                }
            }
        }

        item {
            HoloCard(accent = service.accent) {
                Text("Benefits", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                service.benefits.forEach { b ->
                    Text("•  $b", style = MaterialTheme.typography.bodyMedium, color = MutedSlate, modifier = Modifier.padding(vertical = 3.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Process Overview", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                service.workflowSteps.forEach { step ->
                    Text(step, style = MaterialTheme.typography.labelMedium, color = service.accent, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }

        if (related.isNotEmpty()) {
            item {
                Text("Related Services", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    related.forEach { rel ->
                        HoloCard(
                            accent = rel.accent,
                            onClick = { onOpenService(rel.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(rel.icon, null, tint = rel.accent, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(rel.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        }
                    }
                }
            }
        }

        item {
            QuickContactStrip(context = context)
            Spacer(Modifier.height(10.dp))
        }
    }
}

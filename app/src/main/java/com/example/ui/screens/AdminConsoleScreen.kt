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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppSetting
import com.example.data.CatalogCourse
import com.example.data.CatalogProject
import com.example.data.CompanyData
import com.example.data.EnquiryRecord
import com.example.data.UiState
import com.example.ui.components.HoloCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.components.enquiryStatusColor
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminConsoleScreen(
    isAdmin: Boolean,
    adminEnquiriesState: UiState<List<EnquiryRecord>>,
    courses: List<CatalogCourse>,
    projects: List<CatalogProject>,
    appSetting: AppSetting?,
    isBusy: Boolean,
    onUpdateEnquiry: (enquiryId: String, recipientUid: String, status: String, adminNote: String) -> Unit,
    onSaveCourse: (key: String, title: String, summary: String, modes: String, feeNote: String, durationNote: String) -> Unit,
    onAddProject: (title: String, category: String, description: String, difficulty: String, section: String, demoFlag: Boolean, featuredFlag: Boolean, onDone: () -> Unit) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSaveSettings: (announcement: String, businessHours: String, whatsappNote: String) -> Unit,
) {
    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HoloCard(accent = ErrorCrimson) {
                Text("Restricted Access", style = MaterialTheme.typography.headlineSmall, color = ErrorCrimson)
                Spacer(Modifier.height(6.dp))
                Text("This Admin Command Centre requires verified administrator permissions enforced by Firestore Security Rules.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
        }
        return
    }

    var tab by remember { mutableIntStateOf(0) }
    var managingEnquiry by remember { mutableStateOf<EnquiryRecord?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TerminalSectionHeader(
            code = "ADM",
            title = "Admin Command Centre",
            subtitle = "Real backend records only • Zero fabricated metrics",
            accent = AmberSignal
        )
        Spacer(Modifier.height(10.dp))

        // Live metrics strip derived directly from real Firestore snapshots
        val enqList = (adminEnquiriesState as? UiState.Success)?.data.orEmpty()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoloCard(accent = NeonCyan, contentPadding = PaddingValues(10.dp), modifier = Modifier.weight(1f)) {
                Text("${enqList.size}", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
                Text("Enquiries", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
            }
            HoloCard(accent = AmberSignal, contentPadding = PaddingValues(10.dp), modifier = Modifier.weight(1f)) {
                Text("${enqList.count { it.status == "NEW" }}", style = MaterialTheme.typography.headlineSmall, color = AmberSignal)
                Text("New", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
            }
            HoloCard(accent = EmeraldSignal, contentPadding = PaddingValues(10.dp), modifier = Modifier.weight(1f)) {
                Text("${projects.size}", style = MaterialTheme.typography.headlineSmall, color = EmeraldSignal)
                Text("Projects", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
            }
        }

        Spacer(Modifier.height(10.dp))
        TabRow(selectedTabIndex = tab, containerColor = DeepNavy, contentColor = AmberSignal) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Enquiries") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Courses") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Projects") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Settings") })
        }

        Spacer(Modifier.height(10.dp))

        when (tab) {
            0 -> {
                when (adminEnquiriesState) {
                    is UiState.Loading -> CircularProgressIndicator(color = AmberSignal)
                    is UiState.Error -> HoloCard(accent = ErrorCrimson) { Text(adminEnquiriesState.message, color = ErrorCrimson) }
                    is UiState.Success -> {
                        if (adminEnquiriesState.data.isEmpty()) {
                            HoloCard(accent = AmberSignal) {
                                Text("No customer enquiries submitted yet.", color = MutedSlate)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                                items(adminEnquiriesState.data, key = { it.id }) { enq ->
                                    HoloCard(
                                        accent = enquiryStatusColor(enq.status),
                                        onClick = { managingEnquiry = enq }
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            StatusBadge(label = enq.status, color = enquiryStatusColor(enq.status))
                                            Text(enq.enquiryType, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(enq.itemTitle, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                                        Text("${enq.customerName} • ${enq.customerEmail}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                                        if (enq.contactPhone.isNotBlank()) {
                                            Text("Phone: ${enq.contactPhone}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(enq.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                        if (enq.adminNote.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text("Note: ${enq.adminNote}", style = MaterialTheme.typography.bodySmall, color = EmeraldSignal)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val remoteByKey = courses.associateBy { it.courseKey }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(CompanyData.COURSES) { template ->
                        val remote = remoteByKey[template.key]
                        var title by remember(remote?.title) { mutableStateOf(remote?.title ?: template.title) }
                        var summary by remember(remote?.summary) { mutableStateOf(remote?.summary ?: template.summary) }
                        var modes by remember(remote?.modes) { mutableStateOf(remote?.modes ?: template.modes.joinToString(" & ")) }
                        var fee by remember(remote?.feeNote) { mutableStateOf(remote?.feeNote ?: template.feeNote) }
                        var duration by remember(remote?.durationNote) { mutableStateOf(remote?.durationNote ?: template.durationNote) }

                        HoloCard(accent = template.accent) {
                            Text(template.key.uppercase(), style = MaterialTheme.typography.labelSmall, color = template.accent)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = modes, onValueChange = { modes = it }, label = { Text("Modes (e.g. Online & Offline)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("Configurable Fee Note") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Configurable Duration / Timing") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onSaveCourse(template.key, title, summary, modes, fee, duration) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = template.accent, contentColor = MidnightBlack),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Course Config")
                            }
                        }
                    }
                }
            }

            2 -> {
                var title by remember { mutableStateOf("") }
                var desc by remember { mutableStateOf("") }
                var category by remember { mutableStateOf("AI_ROBOTICS") }
                var section by remember { mutableStateOf("PORTFOLIO") }
                var difficulty by remember { mutableStateOf("CUSTOM") }
                var demoFlag by remember { mutableStateOf(false) }
                var featuredFlag by remember { mutableStateOf(false) }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    item {
                        HoloCard(accent = EmeraldSignal) {
                            Text("Publish New Project / Portfolio Item", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text("Section", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("PORTFOLIO", "STUDENT_PROJECT", "CREATIVE_STUDIO").forEach { s ->
                                    FilterChip(selected = section == s, onClick = { section = s }, label = { Text(s.replace('_', ' ')) })
                                }
                            }
                            Text("Category", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("AI_ROBOTICS", "SCIENCE_EXPERIMENT", "VIDEO_EDITING", "YOUTUBE", "WEB_DESIGN", "APP_DEV", "AR_VR", "GAME_DEV", "AI_SOLUTION").forEach { c ->
                                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.replace('_', ' ')) })
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Sample Demo?", color = SoftWhite)
                                Switch(checked = demoFlag, onCheckedChange = { demoFlag = it })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Featured?", color = SoftWhite)
                                Switch(checked = featuredFlag, onCheckedChange = { featuredFlag = it })
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onAddProject(title, category, desc, difficulty, section, demoFlag, featuredFlag) {
                                        title = ""
                                        desc = ""
                                    }
                                },
                                enabled = !isBusy && title.length >= 2 && desc.length >= 5,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSignal, contentColor = MidnightBlack),
                                modifier = Modifier.fillMaxWidth().testTag("admin_publish_project_button")
                            ) {
                                Text("Publish Project")
                            }
                        }
                    }

                    items(projects, key = { it.id }) { proj ->
                        HoloCard(accent = NeonCyan) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(proj.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                    Text("${proj.showcaseSection} • ${proj.category}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete project", tint = ErrorCrimson)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                var announcement by remember(appSetting?.announcement) { mutableStateOf(appSetting?.announcement.orEmpty()) }
                var hours by remember(appSetting?.businessHours) { mutableStateOf(appSetting?.businessHours.orEmpty()) }
                var waNote by remember(appSetting?.whatsappNote) { mutableStateOf(appSetting?.whatsappNote.orEmpty()) }

                HoloCard(accent = NeonPurple) {
                    Text("Global App Settings", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Home Announcement Banner (optional)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Operating Hours") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = waNote, onValueChange = { waNote = it }, label = { Text("WhatsApp Support Note") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSaveSettings(announcement, hours, waNote) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = SoftWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Settings")
                    }
                }
            }
        }
    }

    managingEnquiry?.let { target ->
        var nextStatus by remember(target.id) { mutableStateOf(target.status) }
        var adminNote by remember(target.id) { mutableStateOf(target.adminNote) }
        AlertDialog(
            onDismissRequest = { managingEnquiry = null },
            title = { Text("Update Enquiry Status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.itemTitle, style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NEW", "IN_REVIEW", "QUOTED", "IN_PROGRESS", "CLOSED").forEach { s ->
                            FilterChip(selected = nextStatus == s, onClick = { nextStatus = s }, label = { Text(s.replace('_', ' ')) })
                        }
                    }
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Reply / Quote Note (sent as notification)") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateEnquiry(target.id, target.userId, nextStatus, adminNote)
                    managingEnquiry = null
                }) {
                    Text("Update & Notify", color = AmberSignal)
                }
            },
            dismissButton = {
                TextButton(onClick = { managingEnquiry = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

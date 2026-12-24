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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.CompanyData
import com.example.data.EnquiryRecord
import com.example.data.SavedBookmark
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.HoloCard
import com.example.ui.components.QuickContactStrip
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
fun EnquiryTerminalScreen(
    defaultName: String,
    defaultEmail: String,
    prefillType: String,
    prefillTitle: String,
    prefillMode: String,
    enquiriesState: UiState<List<EnquiryRecord>>,
    isBusy: Boolean,
    onSubmitEnquiry: (
        customerName: String,
        contactPhone: String,
        enquiryType: String,
        itemTitle: String,
        preferredMode: String,
        message: String,
        budgetNote: String,
        onSubmitted: () -> Unit,
    ) -> Unit,
    onUpdateEnquiry: (
        enquiryId: String,
        message: String,
        preferredMode: String,
        contactPhone: String,
        budgetNote: String,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteEnquiry: (String) -> Unit,
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }

    var name by remember(defaultName) { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf("") }
    var type by remember(prefillType) { mutableStateOf(prefillType) }
    var itemTitle by remember(prefillTitle) { mutableStateOf(prefillTitle) }
    var mode by remember(prefillMode) { mutableStateOf(prefillMode) }
    var message by remember { mutableStateOf("") }
    var budgetNote by remember { mutableStateOf("") }

    var editingEnquiry by remember { mutableStateOf<EnquiryRecord?>(null) }

    LaunchedEffect(prefillType, prefillTitle, prefillMode) {
        type = prefillType
        itemTitle = prefillTitle
        mode = prefillMode
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TerminalSectionHeader(
            code = "09",
            title = "Communication Terminal",
            subtitle = "Submit service/course enquiries or track live status.",
            accent = EmeraldSignal
        )
        Spacer(Modifier.height(10.dp))

        TabRow(selectedTabIndex = activeTab, containerColor = DeepNavy, contentColor = NeonCyan) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("New Enquiry") },
                modifier = Modifier.testTag("tab_new_enquiry")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = {
                    val count = (enquiriesState as? UiState.Success)?.data?.size ?: 0
                    Text("My Enquiries ($count)")
                },
                modifier = Modifier.testTag("tab_my_enquiries")
            )
        }

        Spacer(Modifier.height(12.dp))

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text("Enquiry Type", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SERVICE", "COURSE", "LAB", "PROJECT", "QUOTE", "GENERAL").forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = itemTitle,
                        onValueChange = { itemTitle = it },
                        label = { Text("Service / Course / Project Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_title_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone / WhatsApp Number (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("Preferred Mode", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ONLINE", "OFFLINE", "REMOTE", "FLEXIBLE").forEach { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = { mode = m },
                                label = { Text(m.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Describe your requirement (min 5 chars)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enquiry_message_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = budgetNote,
                        onValueChange = { budgetNote = it },
                        label = { Text("Budget / Timeline Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text(
                        text = "Submitting as: $defaultEmail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onSubmitEnquiry(
                                name, phone, type, itemTitle, mode, message, budgetNote
                            ) {
                                message = ""
                                budgetNote = ""
                                activeTab = 1
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_enquiry_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MidnightBlack, strokeWidth = 2.dp)
                        } else {
                            Text("Submit Enquiry", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    QuickContactStrip(context = context)
                }
            }
        } else {
            when (enquiriesState) {
                is UiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        Text("Loading enquiries...", color = MutedSlate)
                    }
                }
                is UiState.Error -> {
                    HoloCard(accent = ErrorCrimson) {
                        Text("Could not load enquiries", style = MaterialTheme.typography.titleMedium, color = ErrorCrimson)
                        Spacer(Modifier.height(4.dp))
                        Text(enquiriesState.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
                is UiState.Success -> {
                    val list = enquiriesState.data
                    if (list.isEmpty()) {
                        HoloCard(accent = NeonCyan) {
                            Text("No enquiries yet", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                            Spacer(Modifier.height(4.dp))
                            Text("Submit your first enquiry or quotation request to track it here in real time.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = { activeTab = 0 }) {
                                Text("Create Enquiry")
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(list, key = { it.id }) { enq ->
                                val statusColor = enquiryStatusColor(enq.status)
                                HoloCard(accent = statusColor) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusBadge(label = enq.status.replace('_', ' '), color = statusColor)
                                        Text(enq.enquiryType, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(enq.itemTitle, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(enq.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                    if (enq.adminNote.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        HoloCard(accent = EmeraldSignal, contentPadding = PaddingValues(10.dp)) {
                                            Text("AK Media Tech Reply:", style = MaterialTheme.typography.labelSmall, color = EmeraldSignal)
                                            Text(enq.adminNote, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                                        }
                                    }
                                    if (enq.status != "CLOSED") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            IconButton(onClick = { editingEnquiry = enq }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit enquiry", tint = NeonCyan)
                                            }
                                            if (enq.status == "NEW") {
                                                IconButton(onClick = { onDeleteEnquiry(enq.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete enquiry", tint = ErrorCrimson)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingEnquiry?.let { target ->
        var editMsg by remember(target.id) { mutableStateOf(target.message) }
        var editPhone by remember(target.id) { mutableStateOf(target.contactPhone) }
        var editBudget by remember(target.id) { mutableStateOf(target.budgetNote) }
        AlertDialog(
            onDismissRequest = { editingEnquiry = null },
            title = { Text("Update Enquiry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editMsg,
                        onValueChange = { editMsg = it },
                        label = { Text("Requirement message") },
                        minLines = 3
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone / WhatsApp") }
                    )
                    OutlinedTextField(
                        value = editBudget,
                        onValueChange = { editBudget = it },
                        label = { Text("Budget / Timeline note") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateEnquiry(target.id, editMsg, target.preferredMode, editPhone, editBudget) {
                        editingEnquiry = null
                    }
                }) {
                    Text("Save", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEnquiry = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AccountScreen(
    userEmail: String,
    userDisplayName: String,
    profileState: UiState<UserProfile?>,
    bookmarks: List<SavedBookmark>,
    notifications: List<AppNotification>,
    isAdmin: Boolean,
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    onSaveProfile: (name: String, phone: String, city: String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onRemoveBookmark: (SavedBookmark) -> Unit,
    onOpenAdmin: () -> Unit,
    onReplayIntro: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    var name by remember(profile?.displayName, userDisplayName) {
        mutableStateOf(profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName)
    }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
    var city by remember(profile?.city) { mutableStateOf(profile?.city.orEmpty()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "USER",
                title = "Customer Account",
                subtitle = userEmail.ifBlank { "Google Authenticated Member" },
                accent = NeonCyan
            )
        }

        if (isAdmin) {
            item {
                HoloCard(
                    accent = AmberSignal,
                    onClick = onOpenAdmin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_console_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = AmberSignal, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ADMIN COMMAND CENTRE", style = MaterialTheme.typography.titleMedium, color = AmberSignal)
                            Text("Manage enquiries, courses, portfolio & app settings", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                    }
                }
            }
        }

        item {
            HoloCard(accent = NeonCyan) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Profile Details", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone / WhatsApp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City / Area") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSaveProfile(name, phone, city) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Text("Save Profile")
                }
            }
        }

        item {
            HoloCard(accent = NeonPurple) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Notifications, null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Notifications (${notifications.size})", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                Spacer(Modifier.height(8.dp))
                if (notifications.isEmpty()) {
                    Text("No notifications yet.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                } else {
                    notifications.forEach { n ->
                        HoloCard(
                            accent = if (n.readFlag) MutedSlate else NeonCyan,
                            onClick = { if (!n.readFlag) onMarkNotificationRead(n.id) },
                            contentPadding = PaddingValues(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                if (!n.readFlag) StatusBadge(label = "NEW", color = NeonCyan)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                    }
                }
            }
        }

        item {
            HoloCard(accent = EmeraldSignal) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bookmark, null, tint = EmeraldSignal, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Saved Items (${bookmarks.size})", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                Spacer(Modifier.height(8.dp))
                if (bookmarks.isEmpty()) {
                    Text("Bookmark services or courses to keep them handy here.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                } else {
                    bookmarks.forEach { b ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                Text("${b.category} • ${b.subtitle}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            }
                            IconButton(onClick = { onRemoveBookmark(b) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove bookmark", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }

        item {
            HoloCard(accent = NeonCyan) {
                Text("Experience Settings", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reduced Motion", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Text("Minimize background particles and animations", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    Switch(checked = reducedMotion, onCheckedChange = { onToggleReducedMotion() })
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onReplayIntro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Replay, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Replay Cinematic Intro")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out")
                }
            }
        }

        item {
            Text(
                text = "${CompanyData.COMPANY_NAME} • ${CompanyData.PHONE_DISPLAY}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

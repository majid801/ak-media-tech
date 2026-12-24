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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.CatalogCourse
import com.example.data.CatalogProject
import com.example.data.CompanyData
import com.example.data.SavedBookmark
import com.example.ui.components.HoloCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyScreen(
    remoteCourses: List<CatalogCourse>,
    bookmarks: List<SavedBookmark>,
    onToggleBookmark: (itemKey: String, category: String, title: String, subtitle: String) -> Unit,
    onEnquireCourse: (courseTitle: String, mode: String) -> Unit,
) {
    val savedKeys = bookmarks.map { it.itemKey }.toSet()
    val remoteByKey = remoteCourses.associateBy { it.courseKey }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "06",
                title = "Learning Academy",
                subtitle = "Practical media & communication courses. Fees & schedules are configurable by admin.",
                accent = AmberSignal
            )
        }

        items(CompanyData.COURSES) { course ->
            val override = remoteByKey[course.key]
            val title = override?.title ?: course.title
            val summary = override?.summary ?: course.summary
            val modesLabel = override?.modes ?: course.modes.joinToString(" & ")
            val feeNote = override?.feeNote ?: course.feeNote
            val durationNote = override?.durationNote ?: course.durationNote
            val bookmarkKey = "course_${course.key}"
            val isSaved = bookmarkKey in savedKeys

            var selectedMode by remember(course.key) {
                mutableStateOf(if (course.key == "spoken_english") "ONLINE" else "FLEXIBLE")
            }

            HoloCard(
                accent = course.accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_card_${course.key}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(course.icon, null, tint = course.accent, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(label = modesLabel.uppercase(), color = course.accent)
                        Spacer(Modifier.height(4.dp))
                        Text(title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    }
                    IconButton(
                        onClick = { onToggleBookmark(bookmarkKey, "COURSE", title, modesLabel) }
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save course",
                            tint = if (isSaved) course.accent else MutedSlate
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))

                HoloCard(
                    accent = NeonCyan,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text("Fee: $feeNote", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                    Spacer(Modifier.height(2.dp))
                    Text("Duration / Schedule: $durationNote", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                }

                Spacer(Modifier.height(10.dp))
                Text("Curriculum Highlights", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                Spacer(Modifier.height(4.dp))
                course.curriculumTopics.forEach { topic ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = course.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(topic, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }

                if (course.key == "spoken_english") {
                    Spacer(Modifier.height(10.dp))
                    Text("Preferred Mode", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedMode == "ONLINE",
                            onClick = { selectedMode = "ONLINE" },
                            label = { Text("Online") }
                        )
                        FilterChip(
                            selected = selectedMode == "OFFLINE",
                            onClick = { selectedMode = "OFFLINE" },
                            label = { Text("Offline (Khammam)") }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onEnquireCourse(title, selectedMode) },
                    colors = ButtonDefaults.buttonColors(containerColor = course.accent, contentColor = MidnightBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("enquire_course_${course.key}")
                ) {
                    Text("Enquire / Register Interest", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ProjectsScreen(
    remoteProjects: List<CatalogProject>,
    onEnquire: (type: String, title: String) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    val remoteStudent = remoteProjects.filter { it.showcaseSection == "STUDENT_PROJECT" }
        .filter { selectedFilter == "ALL" || it.category == selectedFilter }
    val demoStudent = CompanyData.SAMPLE_DEMOS.filter { it.section == "STUDENT_PROJECT" }
        .filter { selectedFilter == "ALL" || it.categoryCode == selectedFilter }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "07",
                title = "Innovation Projects",
                subtitle = "AI Robotic Projects & Ready-Made Science Experiment Projects for Students.",
                accent = EmeraldSignal
            )
        }

        items(CompanyData.STUDENT_PROJECT_CATEGORIES) { cat ->
            HoloCard(accent = cat.accent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(cat.icon, null, tint = cat.accent, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(cat.subtitle, style = MaterialTheme.typography.labelSmall, color = cat.accent)
                        Text(cat.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(cat.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onEnquire("PROJECT", cat.title) },
                    colors = ButtonDefaults.buttonColors(containerColor = cat.accent, contentColor = MidnightBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request Student Project", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = selectedFilter == "ALL", onClick = { selectedFilter = "ALL" }, label = { Text("All") })
                }
                item {
                    FilterChip(selected = selectedFilter == "AI_ROBOTICS", onClick = { selectedFilter = "AI_ROBOTICS" }, label = { Text("AI Robotics") })
                }
                item {
                    FilterChip(selected = selectedFilter == "SCIENCE_EXPERIMENT", onClick = { selectedFilter = "SCIENCE_EXPERIMENT" }, label = { Text("Science Kits") })
                }
            }
        }

        items(remoteStudent, key = { "rp_${it.id}" }) { proj ->
            HoloCard(accent = EmeraldSignal) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatusBadge(label = proj.difficulty, color = NeonCyan)
                    if (proj.demoFlag) StatusBadge(label = "SAMPLE DEMO", color = AmberSignal)
                }
                Spacer(Modifier.height(8.dp))
                Text(proj.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(4.dp))
                Text(proj.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onEnquire("PROJECT", proj.title) }) {
                    Text("Enquire This Project", color = NeonCyan)
                }
            }
        }

        items(demoStudent, key = { it.id }) { demo ->
            HoloCard(accent = demo.accent) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatusBadge(label = "${demo.categoryLabel} • ${demo.difficulty}", color = demo.accent)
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

@Composable
fun PortfolioArchiveScreen(
    remoteProjects: List<CatalogProject>,
    onEnquire: (type: String, title: String) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("ALL") }

    val categories = listOf("ALL" to "All", "VIDEO_EDITING" to "Video", "YOUTUBE" to "YouTube", "WEB_DESIGN" to "Web", "APP_DEV" to "Apps", "AR_VR" to "AR/VR", "AI_ROBOTICS" to "Robotics")

    val filteredRemote = remoteProjects.filter { p ->
        val matchesCat = categoryFilter == "ALL" || p.category == categoryFilter
        val matchesText = search.isBlank() || p.title.contains(search, ignoreCase = true) || p.description.contains(search, ignoreCase = true)
        matchesCat && matchesText
    }
    val filteredDemos = CompanyData.SAMPLE_DEMOS.filter { d ->
        val matchesCat = categoryFilter == "ALL" || d.categoryCode == categoryFilter
        val matchesText = search.isBlank() || d.title.contains(search, ignoreCase = true) || d.description.contains(search, ignoreCase = true)
        matchesCat && matchesText
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TerminalSectionHeader(
                code = "08",
                title = "Portfolio Archive",
                subtitle = "Admin-published showcases plus clearly labeled Sample Concept Demos.",
                accent = NeonCyan
            )
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search portfolio") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portfolio_search_input")
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (code, label) ->
                    FilterChip(
                        selected = categoryFilter == code,
                        onClick = { categoryFilter = code },
                        label = { Text(label) }
                    )
                }
            }
        }
        items(filteredRemote, key = { "p_${it.id}" }) { proj ->
            HoloCard(accent = if (proj.featuredFlag) NeonPurple else NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(label = proj.category.replace('_', ' '), color = NeonCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (proj.featuredFlag) StatusBadge(label = "FEATURED", color = NeonPurple)
                        if (proj.demoFlag) StatusBadge(label = "SAMPLE DEMO", color = AmberSignal)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(proj.title, style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                Spacer(Modifier.height(4.dp))
                Text(proj.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onEnquire("QUOTE", "Similar to: ${proj.title}") }) {
                    Text("Request Similar Project", color = NeonCyan)
                }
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

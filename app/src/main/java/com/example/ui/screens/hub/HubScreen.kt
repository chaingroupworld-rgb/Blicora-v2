package com.example.ui.screens.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

data class HubDailyCardSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconContainerColor: Color,
    val iconTintColor: Color,
    val onClick: () -> Unit
)

@Composable
fun HubScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val activeTool by viewModel.activeHubTool.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val currentDayRoutines by viewModel.currentDayRoutines.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val assignments by viewModel.assignments.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }

    // 1. Primary "প্রতিদিন লাগে" 6 Cards (matching the user's mockup image)
    val dailyCards = remember(allNotes.size, assignments.size) {
        listOf(
            HubDailyCardSpec(
                id = "routine",
                title = "ক্লাস রুটিন",
                subtitle = "আজকের ক্লাস",
                icon = Icons.Default.CalendarMonth,
                iconContainerColor = Color(0xFFD1FAE5),
                iconTintColor = Color(0xFF059669),
                onClick = { viewModel.openAcademicScreen("routine") }
            ),
            HubDailyCardSpec(
                id = "questions",
                title = "প্রশ্ন ব্যাংক",
                subtitle = "বিগত সালের প্রশ্ন",
                icon = Icons.Default.MenuBook,
                iconContainerColor = Color(0xFFEDE9FE),
                iconTintColor = Color(0xFF7C3AED),
                onClick = { viewModel.openHubTool("questions") }
            ),
            HubDailyCardSpec(
                id = "notes",
                title = "নোট",
                subtitle = "${allNotes.size}টি সংরক্ষিত",
                icon = Icons.Default.EditNote,
                iconContainerColor = Color(0xFFFFEDD5),
                iconTintColor = Color(0xFFEA580C),
                onClick = { viewModel.openAcademicScreen("notes") }
            ),
            HubDailyCardSpec(
                id = "assignments",
                title = "অ্যাসাইনমেন্ট",
                subtitle = "জমার তারিখ",
                icon = Icons.Default.Assignment,
                iconContainerColor = Color(0xFFDCFCE7),
                iconTintColor = Color(0xFF16A34A),
                onClick = { viewModel.openHubTool("assignments") }
            ),
            HubDailyCardSpec(
                id = "syllabus",
                title = "সিলেবাস",
                subtitle = "বিষয় ও অধ্যায়",
                icon = Icons.Default.FormatListBulleted,
                iconContainerColor = Color(0xFFDBEAFE),
                iconTintColor = Color(0xFF2563EB),
                onClick = { viewModel.openAcademicScreen("syllabus") }
            ),
            HubDailyCardSpec(
                id = "cgpa",
                title = "CGPA",
                subtitle = "রেজাল্ট হিসাব",
                icon = Icons.Default.Calculate,
                iconContainerColor = Color(0xFFCCFBF1),
                iconTintColor = Color(0xFF0D9488),
                onClick = { viewModel.openAcademicScreen("cgpa") }
            )
        )
    }

    // 2. Secondary Essential Student Tools moved from three-line menu & hub
    val otherTools = remember {
        listOf(
            HubDailyCardSpec(
                id = "labs",
                title = "ল্যাব গাইড",
                subtitle = "সার্কিট ও কোডসহ ল্যাব",
                icon = Icons.Default.Engineering,
                iconContainerColor = Color(0xFFECFDF5),
                iconTintColor = Color(0xFF059669),
                onClick = { viewModel.openHubTool("labs") }
            ),
            HubDailyCardSpec(
                id = "viva",
                title = "ভাইভা প্রস্তুতি",
                subtitle = "ডিফেন্স ও বোর্ড প্রশ্ন",
                icon = Icons.Default.RecordVoiceOver,
                iconContainerColor = Color(0xFFF3E8FF),
                iconTintColor = Color(0xFF7C3AED),
                onClick = { viewModel.openHubTool("viva") }
            ),
            HubDailyCardSpec(
                id = "pomodoro",
                title = "পোমোডোরো",
                subtitle = "২৫ মি. ফোকাস টাইমার",
                icon = Icons.Default.Timer,
                iconContainerColor = Color(0xFFFFF7ED),
                iconTintColor = Color(0xFFEA580C),
                onClick = { viewModel.openHubTool("pomodoro") }
            ),
            HubDailyCardSpec(
                id = "cv",
                title = "সিভি মেকার",
                subtitle = "প্রফেশনাল ১-পেজ সিভি",
                icon = Icons.Default.Description,
                iconContainerColor = Color(0xFFE0F2FE),
                iconTintColor = Color(0xFF0284C7),
                onClick = { viewModel.openHubTool("cv") }
            ),
            HubDailyCardSpec(
                id = "industrial",
                title = "ইন্ডাস্ট্রিয়াল এটাচমেন্ট",
                subtitle = "৮ম সেমিস্টার ইন্টার্নশিপ",
                icon = Icons.Default.Work,
                iconContainerColor = Color(0xFFEFF6FF),
                iconTintColor = Color(0xFF2563EB),
                onClick = { viewModel.openHubTool("industrial") }
            ),
            HubDailyCardSpec(
                id = "projects",
                title = "প্রজেক্ট শোকেস",
                subtitle = "IoT ও আরডুইনো আইডিয়া",
                icon = Icons.Default.Lightbulb,
                iconContainerColor = Color(0xFFFEF3C7),
                iconTintColor = Color(0xFFD97706),
                onClick = { viewModel.openHubTool("projects") }
            ),
            HubDailyCardSpec(
                id = "calc",
                title = "টুলবক্স ক্যালকুলেটর",
                subtitle = "ওহম, রেজিস্টর ও কংক্রিট",
                icon = Icons.Default.Calculate,
                iconContainerColor = Color(0xFFCCFBF1),
                iconTintColor = Color(0xFF0D9488),
                onClick = { viewModel.openHubTool("calc") }
            ),
            HubDailyCardSpec(
                id = "mess",
                title = "মেস খরচ",
                subtitle = "ছাত্রাবাস মিল ও বাজেট",
                icon = Icons.Default.Paid,
                iconContainerColor = Color(0xFFD1FAE5),
                iconTintColor = Color(0xFF059669),
                onClick = { viewModel.openHubTool("mess") }
            ),
            HubDailyCardSpec(
                id = "notices",
                title = "কাউন্টডাউন",
                subtitle = "বোর্ড ফাইনাল ও ফরম ফিলাপ",
                icon = Icons.Default.HourglassTop,
                iconContainerColor = Color(0xFFFFE4E6),
                iconTintColor = Color(0xFFE11D48),
                onClick = { viewModel.openHubTool("notices") }
            ),
            HubDailyCardSpec(
                id = "flashcards",
                title = "রিভিশন কার্ড",
                subtitle = "জরুরি সংজ্ঞা ও সূত্র",
                icon = Icons.Default.Style,
                iconContainerColor = Color(0xFFF3E8FF),
                iconTintColor = Color(0xFF9333EA),
                onClick = { viewModel.openHubTool("flashcards") }
            ),
            HubDailyCardSpec(
                id = "daily_routine",
                title = "দৈনিক রুটিন",
                subtitle = "আজকের কার্যক্রম ও পড়াশোনা",
                icon = Icons.Default.EventNote,
                iconContainerColor = Color(0xFFE0E7FF),
                iconTintColor = Color(0xFF4F46E5),
                onClick = { viewModel.openAcademicScreen("daily_routine") }
            ),
            HubDailyCardSpec(
                id = "teacher_routine",
                title = "টিচার্স রুটিন",
                subtitle = "শিক্ষকদের সময়সূচী ও ছবি",
                icon = Icons.Default.School,
                iconContainerColor = Color(0xFFEDE9FE),
                iconTintColor = Color(0xFF7C3AED),
                onClick = { viewModel.openAcademicScreen("teacher_routine") }
            ),
            HubDailyCardSpec(
                id = "groups",
                title = "ক্যাম্পাস গ্রুপ",
                subtitle = "ডিপার্টমেন্টের স্টাডি গ্রুপ",
                icon = Icons.Default.Groups,
                iconContainerColor = Color(0xFFE0F2FE),
                iconTintColor = Color(0xFF0284C7),
                onClick = { viewModel.openAcademicScreen("groups") }
            ),
            HubDailyCardSpec(
                id = "clash",
                title = "ক্লাস ক্ল্যাশ চেকার",
                subtitle = "একই সময়ে দুই ক্লাস চেক",
                icon = Icons.Default.Schedule,
                iconContainerColor = Color(0xFFFEE2E2),
                iconTintColor = Color(0xFFDC2626),
                onClick = { viewModel.openAcademicScreen("clash") }
            )
        )
    }

    // Filter tools based on search query
    val filteredDaily = remember(searchQuery, dailyCards) {
        if (searchQuery.isBlank()) dailyCards
        else dailyCards.filter { it.title.contains(searchQuery, ignoreCase = true) || it.subtitle.contains(searchQuery, ignoreCase = true) }
    }

    val filteredOther = remember(searchQuery, otherTools) {
        if (searchQuery.isBlank()) otherTools
        else otherTools.filter { it.title.contains(searchQuery, ignoreCase = true) || it.subtitle.contains(searchQuery, ignoreCase = true) }
    }

    // Check if sub-tool screen is open
    if (activeTool != null) {
        HubToolRouter(
            toolId = activeTool!!,
            viewModel = viewModel,
            onBack = { viewModel.closeHubTool() }
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(palette.background),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // 1. GORGEOUS HERO BANNER CARD (Exact design from user mockup)
            item {
                HubMockupHeroCard(
                    activeUser = activeUser,
                    nextRoutineItem = currentDayRoutines.firstOrNull()
                )
            }

            // 2. SEARCH BOX ("টুল খুঁজুন")
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "টুল খুঁজুন",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.5.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_search_field")
                    )
                }
            }

            // 3. SECTION: প্রতিদিন লাগে
            item {
                Text(
                    text = "প্রতিদিন লাগে",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        fontSize = 20.sp
                    ),
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)
                )
            }

            // 4. 2-COLUMN GRID FOR "প্রতিদিন লাগে"
            items(filteredDaily.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HubGridItemCard(
                        card = pair[0],
                        modifier = Modifier.weight(1f)
                    )
                    if (pair.size > 1) {
                        HubGridItemCard(
                            card = pair[1],
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 5. SECTION: অন্যান্য প্রয়োজনীয় টুলস (Campus, Skill & Engineering Tools)
            if (filteredOther.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "অন্যান্য প্রয়োজনীয় টুলস",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            fontSize = 19.sp
                        ),
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)
                    )
                }

                items(filteredOther.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HubGridItemCard(
                            card = pair[0],
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            HubGridItemCard(
                                card = pair[1],
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// ======================================================================
// HERO BANNER CARD MATCHING USER MOCKUP EXACTLY
// ======================================================================
@Composable
private fun HubMockupHeroCard(
    activeUser: com.example.data.model.UserProfile?,
    nextRoutineItem: com.example.data.model.RoutineItem?
) {
    val semesterBangla = listOf("১ম", "২য়", "৩য়", "৪র্থ", "৫ম", "৬ষ্ঠ", "৭ম", "৮ম")
    val semLabel = semesterBangla.getOrElse((activeUser?.semester ?: 6) - 1) { "৬ষ্ঠ" }

    // User greeting name
    val rawName = activeUser?.fullName?.trim()?.ifBlank { "তানভীর" } ?: "তানভীর"
    val displayName = if (rawName.contains(" ")) rawName.substringAfterLast(" ") else rawName

    // Next class details
    val className = nextRoutineItem?.subjectName ?: "ডেটা স্ট্রাকচার"
    val classRoomAndTime = if (nextRoutineItem != null) {
        "${nextRoutineItem.roomNo.ifBlank { "ল্যাব ২" }}, ${nextRoutineItem.timeSlot.ifBlank { "১০:৩০" }}"
    } else {
        "ল্যাব ২, ১০:৩০"
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("hub_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF2848D7), // Deep Cobalt Blue
                            Color(0xFF1E60E8),
                            Color(0xFF06B6D4)  // Vibrant Cyan
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "স্বাগতম, $displayName!",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 24.sp
                    )
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${activeUser?.departmentName ?: "CST"}, $semLabel সেমিস্টার",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Inner White Pill / Next Class Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Circular Clock Icon
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "পরের ক্লাস: $className",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A),
                                        fontSize = 14.5.sp
                                    ),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = classRoomAndTime,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF64748B),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        // Right Badge "২০ মিনিট"
                        Text(
                            text = "২০ মিনিট",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color(0xFF2563EB),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

// ======================================================================
// 2-COLUMN GRID ITEM CARD MATCHING USER MOCKUP EXACTLY
// ======================================================================
@Composable
private fun HubGridItemCard(
    card: HubDailyCardSpec,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .height(124.dp)
            .clickable(onClick = card.onClick)
            .testTag("hub_card_${card.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon with rounded soft container
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(card.iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = card.title,
                    tint = card.iconTintColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        fontSize = 15.5.sp
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = card.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

// ======================================================================
// SUB-TOOL ROUTER FOR HUB SCREENS
// ======================================================================
@Composable
fun HubToolRouter(
    toolId: String,
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    when (toolId) {
        "questions" -> BtebQuestionBankScreen(onBack = onBack)
        "labs" -> LabManualScreen(onBack = onBack)
        "pomodoro" -> PomodoroTimerScreen(viewModel = viewModel, onBack = onBack)
        "viva" -> TechnicalVivaScreen(onBack = onBack)
        "industrial" -> IndustrialTrainingGuideScreen(onBack = onBack)
        "projects" -> ProjectIdeasScreen(onBack = onBack)
        "cv" -> DiplomaResumeBuilderScreen(viewModel = viewModel, onBack = onBack)
        "assignments" -> AssignmentTrackerScreen(viewModel = viewModel, onBack = onBack)
        "flashcards" -> FlashcardScreen(onBack = onBack)
        "calc" -> EngineeringCalculatorsScreen(onBack = onBack)
        "notices" -> ExamNoticeCountdownScreen(onBack = onBack)
        "mess" -> MessExpenseTrackerScreen(viewModel = viewModel, onBack = onBack)
        else -> BtebQuestionBankScreen(onBack = onBack)
    }
}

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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

data class HubToolCardSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String, // "অ্যাকাডেমিক", "ল্যাব ও প্রজেক্ট", "ক্যারিয়ার", "লাইফস্টাইল"
    val icon: ImageVector,
    val accentColor: Color,
    val badge: String? = null
)

@Composable
fun HubScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val activeTool by viewModel.activeHubTool.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("সকল") }

    val categories = listOf("সকল", "অ্যাকাডেমিক", "ল্যাব ও প্রজেক্ট", "ক্যারিয়ার", "লাইফস্টাইল")

    val allTools = remember {
        listOf(
            HubToolCardSpec(
                id = "questions",
                title = "বিগত সালের প্রশ্ন ব্যাংক",
                subtitle = "BTEB বোর্ড পরীক্ষার ক, খ ও গ বিভাগের সমাধান",
                category = "অ্যাকাডেমিক",
                icon = Icons.Default.MenuBook,
                accentColor = Color(0xFF4F46E5),
                badge = "জনপ্রিয়"
            ),
            HubToolCardSpec(
                id = "labs",
                title = "ল্যাব প্র্যাকটিক্যাল গাইড",
                subtitle = "সার্কিট ও কোডসহ ল্যাব এক্সপেরিমেন্ট ম্যানুয়াল",
                category = "ল্যাব ও প্রজেক্ট",
                icon = Icons.Default.Engineering,
                accentColor = Color(0xFF059669),
                badge = "প্র্যাকটিক্যাল"
            ),
            HubToolCardSpec(
                id = "pomodoro",
                title = "পোমোডোরো স্টাডি টাইমার",
                subtitle = "২৫ মিনিট ফোকাস ও ৫ মিনিট বিরতির স্মার্ট টাইমার",
                category = "লাইফস্টাইল",
                icon = Icons.Default.Timer,
                accentColor = Color(0xFFEA580C),
                badge = "ফোকাস"
            ),
            HubToolCardSpec(
                id = "viva",
                title = "টেকনিক্যাল ভাইভা প্রস্তুতি",
                subtitle = "বোর্ড ও জব ভাইভার গুরুত্বপূর্ণ প্রশ্নোত্তর",
                category = "অ্যাকাডেমিক",
                icon = Icons.Default.RecordVoiceOver,
                accentColor = Color(0xFF7C3AED)
            ),
            HubToolCardSpec(
                id = "industrial",
                title = "ইন্ডাস্ট্রিয়াল এটাচমেন্ট গাইড",
                subtitle = "৮ম সেমিস্টার ইন্টার্নশিপ, লগবুক ও ডিফেন্স",
                category = "ক্যারিয়ার",
                icon = Icons.Default.Work,
                accentColor = Color(0xFF2563EB),
                badge = "৮ম সেমিস্টার"
            ),
            HubToolCardSpec(
                id = "projects",
                title = "প্রজেক্ট শোকেস ও আইডিয়া",
                subtitle = "IoT, আরডুইনো ও ডিপ্লোমা ফাইনাল প্রজেক্ট",
                category = "ল্যাব ও প্রজেক্ট",
                icon = Icons.Default.Lightbulb,
                accentColor = Color(0xFFD97706)
            ),
            HubToolCardSpec(
                id = "cv",
                title = "ডিপ্লোমা সিভি ও রেজুমে মেকার",
                subtitle = "ইঞ্জিনিয়ারিং চাকরির উপযোগী প্রফেশনাল সিভি",
                category = "ক্যারিয়ার",
                icon = Icons.Default.Description,
                accentColor = Color(0xFF0284C7)
            ),
            HubToolCardSpec(
                id = "assignments",
                title = "অ্যাসাইনমেন্ট ও রিপোর্ট ট্র্যাকার",
                subtitle = "ল্যাব রিপোর্ট জমা ও ডেডলাইনের রিমাইন্ডার",
                category = "অ্যাকাডেমিক",
                icon = Icons.Default.Assignment,
                accentColor = Color(0xFF16A34A)
            ),
            HubToolCardSpec(
                id = "flashcards",
                title = "রিভিশন কার্ড ও ফর্মুলা চিটশিট",
                subtitle = "পরীক্ষার আগের রাতের জরুরি সংজ্ঞা ও সূত্র",
                category = "অ্যাকাডেমিক",
                icon = Icons.Default.Style,
                accentColor = Color(0xFF9333EA)
            ),
            HubToolCardSpec(
                id = "calc",
                title = "ইঞ্জিনিয়ারিং টুলবক্স ক্যালকুলেটর",
                subtitle = "রেজিস্টর কালার, ওহম ও কংক্রিট রেশিও",
                category = "ল্যাব ও প্রজেক্ট",
                icon = Icons.Default.Calculate,
                accentColor = Color(0xFF0D9488)
            ),
            HubToolCardSpec(
                id = "notices",
                title = "বোর্ড নোটিস ও কাউন্টডাউন",
                subtitle = "সেমিস্টার ফাইনাল ও ফরম ফিলাপ কাউন্টডাউন",
                category = "লাইফস্টাইল",
                icon = Icons.Default.HourglassTop,
                accentColor = Color(0xFFE11D48)
            ),
            HubToolCardSpec(
                id = "mess",
                title = "মেস ও ডেইলি খরচ ম্যানেজার",
                subtitle = "ছাত্রাবাস মিল, রুম ভাড়া ও হাতখরচ হিসাব",
                category = "লাইফস্টাইল",
                icon = Icons.Default.Paid,
                accentColor = Color(0xFF059669)
            )
        )
    }

    val filteredTools = remember(searchQuery, selectedCategory) {
        allTools.filter { tool ->
            val matchesCategory = selectedCategory == "সকল" || tool.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                tool.title.contains(searchQuery, ignoreCase = true) ||
                tool.subtitle.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    // Render active sub-screen if opened, else show Hub Dashboard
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
            // Header Banner
            item {
                HubHeaderBanner(
                    userName = activeUser?.fullName ?: "পলিটেকনিক শিক্ষার্থী",
                    deptName = activeUser?.departmentName ?: "ইঞ্জিনিয়ারিং",
                    semester = activeUser?.semester ?: 1
                )
            }

            // Quick Search Field
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("১২টি স্টুডেন্ট টুল খুঁজুন (প্রশ্ন, ল্যাব, সিভি, মেস)...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF4F46E5))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_search_field")
                    )
                }
            }

            // Category Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4F46E5),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "পলিটেকনিক স্টুডেন্ট টুলকিট (${filteredTools.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    Text(
                        text = "১০০% অফলাইন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    )
                }
            }

            // 12 Tools List Cards
            items(filteredTools) { tool ->
                HubToolCard(
                    tool = tool,
                    onClick = { viewModel.openHubTool(tool.id) }
                )
            }
        }
    }
}

@Composable
private fun HubHeaderBanner(userName: String, deptName: String, semester: Int) {
    val semesterBangla = listOf("১ম", "২য়", "৩য়", "৪র্থ", "৫ম", "৬ষ্ঠ", "৭ম", "৮ম")
    val semLabel = semesterBangla.getOrElse(semester - 1) { "১ম" }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF4338CA), Color(0xFF3B82F6), Color(0xFF06B6D4))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "BTEB স্টাডি হাব",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10B981))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$deptName • $semLabel সেমিস্টার",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "স্বাগতম, $userName!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 22.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "বোর্ড প্রশ্ন, ল্যাব ম্যানুয়াল, সিভি মেকার ও মেস খরচ—সকল সমাধান এক স্ক্রিনে",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.5.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun HubToolCard(
    tool: HubToolCardSpec,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable(onClick = onClick)
            .testTag("hub_tool_${tool.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tool.accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = tool.accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 15.sp
                        )
                    )
                    if (tool.badge != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tool.accentColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = tool.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = tool.accentColor,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = tool.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMuted,
                        fontSize = 12.sp
                    )
                )
            }
        }
    }
}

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


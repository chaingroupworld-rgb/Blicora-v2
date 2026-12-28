package com.example.ui.screens.hub

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BtebQuestionItem
import com.example.data.model.FlashcardItem
import com.example.data.model.LabManualItem
import com.example.data.model.VivaQuestionItem
import com.example.data.repository.HubData
import com.example.ui.theme.LocalBlicoraPalette

// ======================================================================
// 1. BTEB QUESTION BANK SCREEN (বিগত সালের প্রশ্ন ব্যাংক)
// ======================================================================
@Composable
fun BtebQuestionBankScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var selectedDept by remember { mutableStateOf("CST") }
    var selectedSem by remember { mutableStateOf(0) } // 0 means all

    val departments = listOf("CST", "Civil", "Electrical", "Mechanical", "Electronics")
    val semesters = listOf(0 to "সকল সেমিস্টার", 2 to "২য়", 3 to "৩য়", 4 to "৪র্থ", 5 to "৫ম")

    val filteredQuestions = remember(selectedDept, selectedSem) {
        HubData.boardQuestions.filter { item ->
            val matchDept = item.department.equals(selectedDept, ignoreCase = true)
            val matchSem = selectedSem == 0 || item.semester == selectedSem
            matchDept && matchSem
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "বিগত সালের বোর্ড প্রশ্ন ব্যাংক",
            subtitle = "বিটিইবি ডিপ্লোমা সেমিস্টার ফাইনাল প্রশ্নপত্র",
            icon = Icons.Default.MenuBook,
            accentColor = Color(0xFF4F46E5),
            onBack = onBack
        )

        // Department Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(departments) { dept ->
                FilterChip(
                    selected = selectedDept == dept,
                    onClick = { selectedDept = dept },
                    label = { Text(dept) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF4F46E5),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredQuestions.isEmpty()) {
                item {
                    EmptyToolContentState(
                        message = "নির্বাচিত ডিপার্টমেন্ট ও সেমিস্টারের প্রশ্ন দ্রুত যুক্ত হচ্ছে।"
                    )
                }
            } else {
                items(filteredQuestions) { qItem ->
                    BtebQuestionPaperCard(qItem)
                }
            }
        }
    }
}

@Composable
private fun BtebQuestionPaperCard(item: BtebQuestionItem) {
    val palette = LocalBlicoraPalette.current
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEEF2FF))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "বিষয় কোড: ${item.subjectCode}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF4F46E5),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Text(
                    text = item.examYear,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF059669),
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.subjectName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )

            Text(
                text = "${item.department} • ${item.semester}ম সেমিস্টার",
                style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { isExpanded = !isExpanded },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isExpanded) Color(0xFFE5E7EB) else Color(0xFF4F46E5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpanded) "প্রশ্নপত্র সংক্ষেপ করুন" else "পূর্ণ প্রশ্ন ও সমাধান দেখুন",
                        color = if (isExpanded) Color(0xFF1F2937) else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = if (isExpanded) Color(0xFF1F2937) else Color.White
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    // ক-বিভাগ
                    QuestionSectionBox(
                        title = "ক-বিভাগ (অতি সংক্ষিপ্ত প্রশ্নাবলি)",
                        questions = item.partAQuestions,
                        badgeColor = Color(0xFF2563EB)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // খ-বিভাগ
                    QuestionSectionBox(
                        title = "খ-বিভাগ (সংক্ষিপ্ত প্রশ্নাবলি)",
                        questions = item.partBQuestions,
                        badgeColor = Color(0xFFD97706)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // গ-বিভাগ
                    QuestionSectionBox(
                        title = "গ-বিভাগ (রচনামূলক প্রশ্নাবলি)",
                        questions = item.partCQuestions,
                        badgeColor = Color(0xFFDC2626)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Solution highlight
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.solutionHighlight,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF15803D),
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionSectionBox(title: String, questions: List<String>, badgeColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = badgeColor.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            questions.forEach { q ->
                Text(
                    text = q,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF374151),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    ),
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

// ======================================================================
// 2. LAB MANUAL SCREEN (ল্যাব প্র্যাকটিক্যাল গাইড)
// ======================================================================
@Composable
fun LabManualScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedTech by remember { mutableStateOf("CST") }

    val manuals = remember(selectedTech) {
        HubData.labManuals.filter { it.technology.equals(selectedTech, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "ল্যাব প্র্যাকটিক্যাল গাইড",
            subtitle = "ধাপভিত্তিক এক্সপেরিমেন্ট, কোড ও সার্কিট গাইড",
            icon = Icons.Default.Engineering,
            accentColor = Color(0xFF059669),
            onBack = onBack
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("CST", "Electrical", "Civil")) { tech ->
                FilterChip(
                    selected = selectedTech == tech,
                    onClick = { selectedTech = tech },
                    label = { Text(tech) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF059669),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(manuals) { lab ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = lab.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                        )
                        Text(
                            text = "টেকনোলজি: ${lab.technology} • ${lab.semester}ম সেমিস্টার",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "🎯 উদ্দেশ্য: ${lab.objective}",
                            style = MaterialTheme.typography.bodySmall.copy(color = palette.textMain, fontWeight = FontWeight.Medium)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "📐 তত্ত্ব ও ফর্মুলা: ${lab.theoryAndFormula}",
                            style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted, fontSize = 12.sp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Procedures list
                        Text(
                            text = "কাজের ধাপসমূহ:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
                        )
                        lab.procedures.forEach { step ->
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = palette.textMain),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Circuit or Code Snippet box
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "কোড / সার্কিট ড্রয়িং",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    )
                                    IconButton(onClick = {
                                        clipboardManager.setText(AnnotatedString(lab.circuitOrCode))
                                        Toast.makeText(context, "কোড ক্লিপবোর্ডে কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = lab.circuitOrCode,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF38BDF8),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================================================================
// 3. TECHNICAL VIVA PREP (টেকনিক্যাল ভাইভা প্রস্তুতি)
// ======================================================================
@Composable
fun TechnicalVivaScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var revealedIds by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "টেকনিক্যাল ভাইভা প্রস্তুতি",
            subtitle = "বোর্ড পরীক্ষা, এটাচমেন্ট ডিফেন্স ও জব ভাইভা",
            icon = Icons.Default.RecordVoiceOver,
            accentColor = Color(0xFF7C3AED),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(HubData.vivaQuestions) { viva ->
                val isRevealed = revealedIds.contains(viva.id)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF3E8FF)
                            ) {
                                Text(
                                    text = viva.topic,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF7C3AED),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = viva.technology,
                                style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "প্রশ্ন: ${viva.questionBn}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 15.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isRevealed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFAF5FF),
                                border = BorderStroke(1.dp, Color(0xFFE9D5FF)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "উত্তর:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF7C3AED)
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = viva.answerBn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = Color(0xFF1E1B4B),
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp
                                        )
                                    )

                                    if (viva.tips.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "💡 টিপস: ${viva.tips}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFFB45309),
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                revealedIds = if (isRevealed) revealedIds - viva.id else revealedIds + viva.id
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Color(0xFF7C3AED),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRevealed) "উত্তর আড়াল করুন" else "উত্তর উন্মোচন করুন",
                                color = Color(0xFF7C3AED),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ======================================================================
// 4. FLASHCARDS & REVISION CHIT SHEET (কুইক রিভিশন কার্ড)
// ======================================================================
@Composable
fun FlashcardScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var currentIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val cards = HubData.flashcards
    val currentCard = cards.getOrNull(currentIndex) ?: cards.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "রিভিশন কার্ড ও ফর্মুলা চিটশিট",
            subtitle = "পরীক্ষার আগের রাতে দ্রুত রিভিশন দেওয়ার কার্ড",
            icon = Icons.Default.Style,
            accentColor = Color(0xFF9333EA),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "কার্ড ${currentIndex + 1} / ${cards.size} • ${currentCard.category}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMuted
                )
            )

            // Flashcard Box
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(2.dp, if (isFlipped) Color(0xFF9333EA) else Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clickable { isFlipped = !isFlipped }
                    .testTag("flashcard_flip_box")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isFlipped) "উত্তর ও ব্যাখ্যা" else "প্রশ্ন / কনসেপ্ট",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isFlipped) Color(0xFF9333EA) else Color(0xFF6B7280),
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (isFlipped) currentCard.backText else currentCard.frontText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = if (isFlipped) 15.sp else 18.sp,
                                lineHeight = 24.sp
                            )
                        )

                        if (isFlipped && currentCard.formulaNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFAF5FF),
                                border = BorderStroke(1.dp, Color(0xFFE9D5FF))
                            ) {
                                Text(
                                    text = currentCard.formulaNote,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFF7E22CE),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "ট্যাপ করে ফ্লিপ করুন",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF9CA3AF))
                        )
                    }
                }
            }

            // Navigation Row (Previous / Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (currentIndex > 0) {
                            currentIndex--
                            isFlipped = false
                        }
                    },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.NavigateBefore, contentDescription = null)
                    Text("আগেরটি")
                }

                Button(
                    onClick = {
                        if (currentIndex < cards.size - 1) {
                            currentIndex++
                            isFlipped = false
                        } else {
                            currentIndex = 0
                            isFlipped = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA))
                ) {
                    Text(if (currentIndex < cards.size - 1) "পরেরটি" else "পুনরায় শুরু")
                    Icon(Icons.Default.NavigateNext, contentDescription = null)
                }
            }
        }
    }
}

// ======================================================================
// SHARED TOOL TOP BAR & HELPERS
// ======================================================================
@Composable
fun HubToolTopBar(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Surface(
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textMain)
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 15.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMuted,
                        fontSize = 11.5.sp
                    )
                )
            }
        }
    }
}

@Composable
fun EmptyToolContentState(message: String) {
    val palette = LocalBlicoraPalette.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(color = palette.textMuted),
                fontSize = 13.sp
            )
        }
    }
}

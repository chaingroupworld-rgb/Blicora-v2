package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

private data class BoardAnnouncement(
    val id: Int,
    val category: String,
    val title: String,
    val body: String,
    val dateLabel: String,
    val isPinned: Boolean,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun BoardScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    val categories = remember { listOf("সব", "বোর্ড নোটিশ", "ক্যাম্পাস", "ইভেন্ট") }
    var selectedCategory by remember { mutableStateOf("সব") }

    val announcements = remember(activeUser?.polytechnicName) {
        val institute = activeUser?.polytechnicName ?: "পলিটেকনিক ইনস্টিটিউট"
        listOf(
            BoardAnnouncement(
                id = 1,
                category = "বোর্ড নোটিশ",
                title = "ডিপ্লোমা ইন ইঞ্জিনিয়ারিং সেমিস্টার ফাইনাল ও ফরম পূরণ",
                body = "বিটিইবি প্রবিধান ২০২২ অনুযায়ী সকল পর্বের শিক্ষার্থীদের নির্ধারিত সময়ের মধ্যে ফরম পূরণ ও প্র্যাকটিক্যাল খাতা জমা দেওয়ার নির্দেশনা প্রদান করা হলো।",
                dateLabel = "আজ • পিন করা",
                isPinned = true,
                icon = Icons.Default.Campaign,
                accent = AccentRipple
            ),
            BoardAnnouncement(
                id = 2,
                category = "ক্যাম্পাস",
                title = "$institute — মিড-টার্ম পরীক্ষা ও ল্যাব শিডিউল",
                body = "আগামী সপ্তাহ থেকে বিভাগীয় ল্যাব মূল্যায়ন ও ক্লাস টেস্ট শুরু হবে। নিয়মিত ক্লাস রুটিন অনুসরণ করে উপস্থিত থাকার জন্য বলা হলো।",
                dateLabel = "গতকাল",
                isPinned = false,
                icon = Icons.Default.School,
                accent = AccentBlip
            ),
            BoardAnnouncement(
                id = 3,
                category = "ইভেন্ট",
                title = "ইন্টার-পলিটেকনিক রোবোটিক্স ও প্রজেক্ট শোকেস",
                body = "সকল ডিপার্টমেন্টের শিক্ষার্থীরা দলগতভাবে উদ্ভাবনী প্রজেক্ট নিয়ে অংশগ্রহণ করতে পারবে। সেরা ৩টি টিমের জন্য থাকছে সার্টিফিকেট ও সম্মাননা।",
                dateLabel = "২ দিন আগে",
                isPinned = false,
                icon = Icons.Default.Event,
                accent = AccentAura
            ),
            BoardAnnouncement(
                id = 4,
                category = "বোর্ড নোটিশ",
                title = "ইন্ডাস্ট্রিয়াল অ্যাটাচমেন্ট ও ট্রেনিং নির্দেশিকা",
                body = "৮ম পর্বের শিক্ষার্থীদের ইন্ডাস্ট্রিয়াল অ্যাটাচমেন্ট লগবুক ও রিপোর্ট যথাসময়ে বিভাগীয় প্রধানের নিকট দাখিল করতে হবে।",
                dateLabel = "৪ দিন আগে",
                isPinned = false,
                icon = Icons.Default.Campaign,
                accent = AccentAmber
            )
        )
    }

    val filtered = remember(announcements, selectedCategory) {
        if (selectedCategory == "সব") announcements
        else announcements.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("board_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "board_hero") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1D4ED8))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = "BLICORA BOARD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ক্যাম্পাস ও বোর্ড নোটিশ বোর্ড",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeUser?.polytechnicName ?: "বাংলাদেশ কারিগরি শিক্ষা বোর্ড (BTEB)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        )
                    }
                }
            }
        }

        item(key = "board_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accent,
                            selectedLabelColor = palette.onAccent,
                            containerColor = palette.surface,
                            labelColor = palette.textMain
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = palette.border,
                            selectedBorderColor = palette.accent
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { notice ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = notice.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = notice.icon,
                                        contentDescription = notice.category,
                                        tint = notice.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = notice.category,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = notice.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = notice.dateLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        if (notice.isPinned) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = AccentAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 15.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = notice.body,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = palette.textMuted,
                            lineHeight = 20.sp,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

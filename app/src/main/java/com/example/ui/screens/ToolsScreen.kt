package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

@Composable
fun ToolsScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBack()
    }

    val palette = LocalBlicoraPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .testTag("tools_full_screen")
    ) {
        // 35% Smaller Header
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("tools_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textMain,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "টুলস (Tools)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "প্রয়োজনীয় স্মার্ট ও একাডেমিক টুলস",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }
        }

        // Strict 4 Tools Grid: CGPA Calculator, সাধারণ ক্যালকুলেটর, AI, Converter
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "CGPA Calculator",
                    subtitle = "SGPA ও ৮ পর্ব CGPA হিসাব",
                    icon = Icons.Default.Calculate,
                    accentColor = AccentRipple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tools_open_cgpa"),
                    onClick = { viewModel.openAcademicScreen("cgpa") }
                )
                MenuShortcutCard(
                    title = "সাধারণ ক্যালকুলেটর",
                    subtitle = "দৈনন্দিন গণনা ও হিসাব",
                    icon = Icons.Default.Functions,
                    accentColor = AccentBlip,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tools_open_calculator"),
                    onClick = { viewModel.openAcademicScreen("calculator") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "AI",
                    subtitle = "ChatGPT, Gemini, Claude ও আরও AI",
                    icon = Icons.Default.AutoAwesome,
                    accentColor = AccentNeon,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tools_open_ai_hub"),
                    onClick = { viewModel.openAcademicScreen("ai_hub") }
                )
                MenuShortcutCard(
                    title = "Converter",
                    subtitle = "ফটো, অডিও ও ভিডিও কনভার্টার",
                    icon = Icons.Default.Transform,
                    accentColor = AccentAura,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tools_open_converter"),
                    onClick = { viewModel.openAcademicScreen("converter") }
                )
            }
        }
    }
}

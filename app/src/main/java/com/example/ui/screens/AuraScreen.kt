package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AuraMessage
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

@Composable
fun AuraScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.selectTab("ripple")
    }

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val messages by viewModel.auraMessages.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isAuraGenerating.collectAsStateWithLifecycle()
    val errorMessage by viewModel.auraErrorMessage.collectAsStateWithLifecycle()
    val models = viewModel.auraModels
    var inputQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "বিটিইবি প্রবিধান ২০২২ CGPA নিয়ম",
            "আমার সেমিস্টার পরীক্ষার স্টাডি প্ল্যান",
            "C++ OOP সহজ উদাহরণ দাও",
            "ল্যাব রিপোর্ট লেখার ফরম্যাট",
            "ডিপ্লোমা শেষে ক্যারিয়ার রোডম্যাপ"
        )
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, isGenerating) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // 35% Smaller Multi-Model Aura Header Bar
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.selectTab("ripple") },
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("aura_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Feed",
                            tint = palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Aura AI",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Aura Multi-AI",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    fontSize = 13.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AccentBlip.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (isGenerating) "লিখছে..." else "${models.size} Free Live",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AccentBlip,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "একটি প্রশ্নে Google-এর সকল ফ্রি মডেলের আলাদা উত্তর",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textMuted,
                                fontSize = 9.5.sp
                            ),
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = { viewModel.resetAuraChat() },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("aura_reset_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Chat",
                            tint = if (isGenerating) palette.textMuted.copy(alpha = 0.4f) else palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Active Free Google Models Strip
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(models, key = { it.modelId }) { spec ->
                        val modelColor = Color(spec.accentHex)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = modelColor.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, modelColor.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(modelColor)
                                )
                                Text(
                                    text = spec.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = modelColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Messages Stream (Each model renders its own independent card)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val modelAccent = remember(msg.modelId) {
                    models.find { it.modelId == msg.modelId }?.let { Color(it.accentHex) } ?: AccentAura
                }
                AuraMessageBubble(
                    msg = msg,
                    modelAccentColor = modelAccent,
                    onCopy = {
                        clipboard.setText(AnnotatedString(msg.text))
                        Toast.makeText(context, "কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    onSaveToNotes = {
                        val prefix = if (msg.modelDisplayName.isNotBlank()) "[${msg.modelDisplayName}]\n" else ""
                        viewModel.saveAuraReplyToNotes(prefix + msg.text)
                        Toast.makeText(context, "স্টাডি নোটবুকে সংরক্ষণ করা হয়েছে!", Toast.LENGTH_SHORT).show()
                    },
                    onRetryModel = {
                        viewModel.retrySingleAuraModel(msg.id)
                    }
                )
            }
        }

        // Transparent Error Banner with Retry (for global errors)
        if (!errorMessage.isNullOrBlank()) {
            Surface(
                color = AccentClash.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("aura_error_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = AccentClash,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { viewModel.retryLastAuraPrompt() },
                        enabled = !isGenerating
                    ) {
                        Text(
                            text = "আবার চেষ্টা",
                            color = AccentClash,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = { viewModel.clearAuraError() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss error",
                            tint = AccentClash,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Quick Suggestion Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.clickable(enabled = !isGenerating) {
                        viewModel.sendAuraMessage(prompt)
                    }
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMain,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Input Field Bar
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = { inputQuery = it },
                    placeholder = {
                        Text(
                            text = "একটি প্রশ্ন লিখুন — সব ফ্রি মডেল উত্তর দেবে...",
                            color = palette.textMuted,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("aura_input_field"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.background,
                        unfocusedContainerColor = palette.background,
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.border,
                        focusedTextColor = palette.textMain,
                        unfocusedTextColor = palette.textMain,
                        cursorColor = palette.accent
                    ),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = if (isGenerating || inputQuery.isBlank()) {
                        palette.border
                    } else {
                        palette.accent
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(enabled = !isGenerating && inputQuery.isNotBlank()) {
                            viewModel.sendAuraMessage(inputQuery.trim())
                            inputQuery = ""
                        }
                        .testTag("aura_send_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = palette.textMuted
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (inputQuery.isBlank()) palette.textMuted else palette.onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuraMessageBubble(
    msg: AuraMessage,
    modelAccentColor: Color,
    onCopy: () -> Unit,
    onSaveToNotes: () -> Unit,
    onRetryModel: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val isUser = msg.sender == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) palette.accent else palette.surface,
            border = BorderStroke(
                1.dp,
                if (isUser) {
                    palette.accent
                } else if (msg.errorMessage != null) {
                    AccentClash.copy(alpha = 0.45f)
                } else {
                    modelAccentColor.copy(alpha = 0.35f)
                }
            ),
            modifier = Modifier
                .widthIn(max = 330.dp)
                .testTag("aura_msg_${msg.modelId}")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Model Badge Header for AI replies
                if (!isUser && msg.modelDisplayName.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = modelAccentColor.copy(alpha = 0.13f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(modelAccentColor)
                                )
                                Text(
                                    text = msg.modelDisplayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = modelAccentColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                        }

                        if (msg.isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 1.8.dp,
                                color = modelAccentColor
                            )
                        }
                    }
                }

                // Body content: loading / error / streamed text
                if (!isUser && msg.isStreaming && msg.text.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = modelAccentColor
                        )
                        Text(
                            text = "${msg.modelDisplayName} উত্তর তৈরি করছে...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textMuted,
                                fontSize = 12.5.sp
                            )
                        )
                    }
                } else if (msg.text.isNotBlank()) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isUser) palette.onAccent else palette.textMain,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    )
                }

                // Per-model authentic error surface + independent retry
                if (!isUser && !msg.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentClash.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Model error",
                                tint = AccentClash,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = msg.errorMessage,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = AccentClash,
                                    fontSize = 11.5.sp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRetryModel,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("aura_retry_${msg.modelId}")
                            ) {
                                Text(
                                    text = "আবার চেষ্টা",
                                    color = AccentClash,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isUser && msg.text.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable(onClick = onCopy)
                                    .padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy response",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "কপি",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable(onClick = onSaveToNotes)
                                    .padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = "Save to study notes",
                                    tint = modelAccentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "নোটে সেভ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = modelAccentColor,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Text(
                        text = msg.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isUser) palette.onAccent.copy(alpha = 0.75f) else palette.textMuted,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.AuraChatSession
import com.example.data.model.AuraMessage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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
    val sessions by viewModel.auraSessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()

    var inputQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Attachment State
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioName by remember { mutableStateOf<String?>(null) }
    var isCameraCapture by remember { mutableStateOf(false) }

    // History Sheet State
    var isHistorySheetOpen by remember { mutableStateOf(false) }
    val historySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Camera Launcher - Takes picture directly in memory without saving to user's gallery
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            selectedBitmap = bmp
            selectedPhotoUri = null
            selectedAudioUri = null
            selectedAudioName = null
            isCameraCapture = true
        }
    }

    // Photo Picker Launcher - Standard Android zero-permission gallery photo picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUri = uri
            selectedBitmap = null
            selectedAudioUri = null
            selectedAudioName = null
            isCameraCapture = false
        }
    }

    // Audio Picker Launcher
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            selectedAudioName = resolveAudioDisplayName(context, uri)
            selectedBitmap = null
            selectedPhotoUri = null
            isCameraCapture = false
        }
    }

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
        // 1. Clean Top Header — Title: "Aura AI" only
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.selectTab("ripple") },
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("aura_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Feed",
                        tint = palette.textMain,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Aura AI",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Aura AI",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textMain,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { viewModel.startNewAuraChat() },
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("aura_new_chat_top_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "নতুন চ্যাট শুরু করুন",
                        tint = palette.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 2. Sub-bar below Top Header with 3-Line Menu Icon for Chat History
        Surface(
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: 3-line Menu Icon for Chat History
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.background,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .clickable { isHistorySheetOpen = true }
                        .testTag("aura_history_menu_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "চ্যাট হিস্টরি",
                            tint = palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "চ্যাট হিস্টরি",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textMain,
                                fontSize = 12.sp
                            )
                        )
                        if (sessions.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = palette.accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${sessions.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Right: Active Model Badge "Aura A17"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentAura.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(AccentAura)
                        )
                        Text(
                            text = "Aura A17",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = AccentAura,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        // 3. Messages Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                AuraMessageBubble(
                    msg = msg,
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

        // Error Banner with Retry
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
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 4. Input Field Bar (10% smaller) with + icon & media options
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // A. Animated 3-options popup above input (+ icon click)
                AnimatedVisibility(
                    visible = showAttachmentMenu,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        color = palette.background,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Camera Option
                            AuraAttachmentOption(
                                icon = Icons.Default.PhotoCamera,
                                label = "ক্যামেরা",
                                color = AccentRipple,
                                onClick = {
                                    showAttachmentMenu = false
                                    cameraLauncher.launch(null)
                                }
                            )
                            // Photo Option (Gallery)
                            AuraAttachmentOption(
                                icon = Icons.Default.Image,
                                label = "ফটো",
                                color = AccentBlip,
                                onClick = {
                                    showAttachmentMenu = false
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            // Audio Option
                            AuraAttachmentOption(
                                icon = Icons.Default.AudioFile,
                                label = "অডিও",
                                color = AccentAmber,
                                onClick = {
                                    showAttachmentMenu = false
                                    audioPickerLauncher.launch("audio/*")
                                }
                            )
                        }
                    }
                }

                // B. Attachment preview chip
                if (selectedBitmap != null || selectedPhotoUri != null || selectedAudioName != null) {
                    Surface(
                        color = palette.background,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (selectedBitmap != null) {
                                Image(
                                    bitmap = selectedBitmap!!.asImageBitmap(),
                                    contentDescription = "ক্যামেরা ছবি",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ক্যামেরা ছবি (অস্থায়ী)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            } else if (selectedPhotoUri != null) {
                                AsyncImage(
                                    model = selectedPhotoUri,
                                    contentDescription = "গ্যালারি ছবি",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "গ্যালারি ছবি",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            } else if (selectedAudioName != null) {
                                Icon(
                                    imageVector = Icons.Default.AudioFile,
                                    contentDescription = "অডিও ফাইল",
                                    tint = AccentAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedAudioName ?: "অডিও ফাইল",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMain,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 180.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    selectedBitmap = null
                                    selectedPhotoUri = null
                                    selectedAudioUri = null
                                    selectedAudioName = null
                                    isCameraCapture = false
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "রিমুভ",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // C. 10% Smaller Compact Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Plus button on the left
                    IconButton(
                        onClick = { showAttachmentMenu = !showAttachmentMenu },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(palette.background)
                            .border(1.dp, palette.border, CircleShape)
                            .testTag("aura_plus_btn")
                    ) {
                        Icon(
                            imageVector = if (showAttachmentMenu) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = "Attach photo, camera or audio",
                            tint = if (showAttachmentMenu) AccentClash else palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // 10% smaller text input field
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = { inputQuery = it },
                        placeholder = {
                            Text(
                                text = "Aura A17-কে বার্তা লিখুন...",
                                color = palette.textMuted,
                                fontSize = 12.5.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp, max = 110.dp)
                            .testTag("aura_input_field"),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.background,
                            unfocusedContainerColor = palette.background,
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textMain,
                            unfocusedTextColor = palette.textMain,
                            cursorColor = palette.accent
                        ),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Send Button
                    Surface(
                        shape = CircleShape,
                        color = if (isGenerating || (inputQuery.isBlank() && selectedBitmap == null && selectedPhotoUri == null && selectedAudioName == null)) {
                            palette.border
                        } else {
                            palette.accent
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clickable(
                                enabled = !isGenerating && (inputQuery.isNotBlank() || selectedBitmap != null || selectedPhotoUri != null || selectedAudioName != null)
                            ) {
                                val prompt = inputQuery.trim()
                                val finalBitmap = selectedBitmap ?: selectedPhotoUri?.let { uri ->
                                    try {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                                        } else {
                                            @Suppress("DEPRECATION")
                                            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                                        }
                                    } catch (_: Exception) {
                                        null
                                    }
                                }
                                val attType = when {
                                    isCameraCapture -> "camera"
                                    selectedPhotoUri != null -> "photo"
                                    selectedAudioName != null -> "audio"
                                    else -> null
                                }
                                viewModel.sendAuraMessage(
                                    query = if (prompt.isNotBlank()) prompt else "সংযুক্ত ফাইলটি বিশ্লেষণ করুন",
                                    imageBitmap = finalBitmap,
                                    audioName = selectedAudioName,
                                    attachmentType = attType
                                )

                                // Clear input & reset in-memory/cache attachments
                                inputQuery = ""
                                selectedBitmap = null
                                selectedPhotoUri = null
                                selectedAudioUri = null
                                selectedAudioName = null
                                isCameraCapture = false
                            }
                            .testTag("aura_send_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.textMuted
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = if (inputQuery.isBlank() && selectedBitmap == null && selectedPhotoUri == null && selectedAudioName == null) palette.textMuted else palette.onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 5. Chat History Bottom Sheet (Opened by 3-line Menu Icon)
    if (isHistorySheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { isHistorySheetOpen = false },
            sheetState = historySheetState,
            containerColor = palette.surface,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.border)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "চ্যাট হিস্টরি",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 17.sp
                        )
                    )
                    Button(
                        onClick = {
                            viewModel.startNewAuraChat()
                            isHistorySheetOpen = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("aura_history_new_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "নতুন চ্যাট",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "কোনো পূর্ববর্তী চ্যাট হিস্টরি নেই",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = "প্রশ্ন করলে স্বয়ংক্রিয়ভাবে হিস্টরিতে জমা হবে",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            val isActive = session.id == activeSessionId
                            val formattedTime = remember(session.timestamp) {
                                SimpleDateFormat("dd MMM, h:mm a", Locale.ENGLISH).format(Date(session.timestamp))
                            }
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) palette.accent.copy(alpha = 0.12f) else palette.background
                                ),
                                border = BorderStroke(
                                    if (isActive) 1.5.dp else 1.dp,
                                    if (isActive) palette.accent else palette.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.loadAuraSession(session.id)
                                        isHistorySheetOpen = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textMain,
                                                fontSize = 13.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "$formattedTime • ${session.messages.size}টি বার্তা",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = palette.textMuted,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteAuraSession(session.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete session",
                                            tint = AccentClash.copy(alpha = 0.7f),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AuraAttachmentOption(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color.copy(alpha = 0.16f),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
fun AuraMessageBubble(
    msg: AuraMessage,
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
                    AccentAura.copy(alpha = 0.35f)
                }
            ),
            modifier = Modifier
                .widthIn(max = 330.dp)
                .testTag("aura_msg_${msg.modelId}")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // User attachment pill indicator
                if (isUser && msg.attachmentType != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.20f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            val attIcon = when (msg.attachmentType) {
                                "camera" -> Icons.Default.PhotoCamera
                                "audio" -> Icons.Default.AudioFile
                                else -> Icons.Default.Image
                            }
                            Icon(
                                imageVector = attIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = msg.attachmentName ?: "ফাইল সংযুক্ত",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // AI Model Badge Header for Aura A17
                if (!isUser) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AccentAura.copy(alpha = 0.13f)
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
                                        .background(AccentAura)
                                )
                                Text(
                                    text = "Aura A17",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AccentAura,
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
                                color = AccentAura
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
                            color = AccentAura
                        )
                        Text(
                            text = "Aura A17 উত্তর তৈরি করছে...",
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

                // Authentic error surface + independent retry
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
                                    tint = AccentAura,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "নোটে সেভ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AccentAura,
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

private fun resolveAudioDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        } ?: uri.lastPathSegment ?: "audio_file.mp3"
    } catch (_: Exception) {
        uri.lastPathSegment ?: "audio_file.mp3"
    }
}

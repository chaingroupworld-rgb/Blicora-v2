package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BlipContact
import com.example.data.model.ChatMessage
import com.example.ui.components.ZoomableUrlImageDialog
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.theme.UserBubbleGreen
import com.example.ui.viewmodel.PolyViewModel
import com.example.util.MediaConverterEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

private val BLOCKED_ATTACHMENT_EXTENSIONS = setOf("apk", "xapk", "apks", "apkm", "aab", "exe")

private fun resolveDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)?.takeIf { it.isNotBlank() }
                } else null
            } ?: (uri.lastPathSegment?.substringAfterLast('/') ?: "attachment")
    } catch (_: Exception) {
        uri.lastPathSegment?.substringAfterLast('/') ?: "attachment"
    }
}

private fun copyAttachmentToAppCache(context: Context, uri: Uri, displayName: String): File? {
    return try {
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val outFile = File(context.cacheDir, "chat_${System.currentTimeMillis()}_$safeName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        if (outFile.exists() && outFile.length() > 0L) outFile else null
    } catch (_: Exception) {
        null
    }
}

private fun resolveUriImageRatio(context: Context, uri: Uri): Float {
    return try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (opts.outWidth > 0 && opts.outHeight > 0) {
            (opts.outWidth.toFloat() / opts.outHeight.toFloat()).coerceIn(9f / 16f, 16f / 9f)
        } else 4f / 3f
    } catch (_: Exception) {
        4f / 3f
    }
}

@Composable
fun BlipScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val contacts by viewModel.blipContacts.collectAsStateWithLifecycle()
    val activeChatContact by viewModel.activeChatContact.collectAsStateWithLifecycle()
    val isTyping by viewModel.isChatContactTyping.collectAsStateWithLifecycle()
    val showNewChatDialog by viewModel.isNewChatDialogOpen.collectAsStateWithLifecycle()
    val isNavVisible by viewModel.isNavVisible.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }

    // Scroll down hides BOTH bottom nav and Search bar; slight upward scroll shows them
    val chatScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f) {
                    viewModel.setNavVisible(false)
                } else if (available.y > 6f) {
                    viewModel.setNavVisible(true)
                }
                return Offset.Zero
            }
        }
    }

    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) contacts
        else contacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.role.contains(searchQuery, ignoreCase = true) ||
                it.msg.contains(searchQuery, ignoreCase = true)
        }
    }

    if (activeChatContact != null) {
        BackHandler {
            viewModel.closeChat()
        }
        ConversationRoomScreen(
            contact = activeChatContact!!,
            isTyping = isTyping,
            onBack = { viewModel.closeChat() },
            onSendMessage = { text ->
                viewModel.sendBlipMessage(activeChatContact!!.id, text)
            },
            onSendVideoMessage = { videoUri, videoMeta, aspectRatio, caption ->
                viewModel.sendBlipVideoMessage(
                    contactId = activeChatContact!!.id,
                    videoUri = videoUri,
                    videoMeta = videoMeta,
                    aspectRatio = aspectRatio,
                    caption = caption
                )
            },
            onSendAttachmentMessage = { imageUri, fileUri, fileName, fileMime, fileSizeText, aspectRatio, caption ->
                viewModel.sendBlipAttachmentMessage(
                    contactId = activeChatContact!!.id,
                    imageUri = imageUri,
                    fileUri = fileUri,
                    fileName = fileName,
                    fileMime = fileMime,
                    fileSizeText = fileSizeText,
                    aspectRatio = aspectRatio,
                    caption = caption
                )
            },
            onSendVoiceMessage = { voiceUri, durationSec ->
                viewModel.sendBlipVoiceMessage(
                    contactId = activeChatContact!!.id,
                    voiceUri = voiceUri,
                    durationSec = durationSec
                )
            }
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Collapsible Compact Search Bar (Replaces Messenger strip cleanly)
                AnimatedVisibility(
                    visible = isNavVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        color = palette.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .height(38.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Chats",
                                tint = palette.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "সহপাঠী বা মেসেজ খুঁজুন...",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = palette.textMuted,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.textMain,
                                        fontSize = 12.5.sp
                                    ),
                                    cursorBrush = SolidColor(AccentBlip),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("blip_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Chat Contacts List (20% smaller contact rows)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(chatScrollConnection),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredContacts, key = { it.id }) { contact ->
                        BlipContactRow(
                            contact = contact,
                            onClick = { viewModel.openChat(contact) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(76.dp))
                    }
                }
            }

            // Floating New Chat Button
            FloatingActionButton(
                onClick = { viewModel.openNewChatDialog() },
                containerColor = AccentBlip,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 72.dp)
                    .size(46.dp)
                    .testTag("blip_new_chat_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.AddComment,
                    contentDescription = "New Chat",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showNewChatDialog) {
        NewBlipChatDialog(
            onDismiss = { viewModel.closeNewChatDialog() },
            onCreate = { name, role, firstMsg ->
                viewModel.createNewBlipChat(name, role, firstMsg)
                viewModel.closeNewChatDialog()
            }
        )
    }
}

@Composable
private fun NewBlipChatDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("CMT • ৫ম পর্ব") }
    var firstMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "নতুন চ্যাট শুরু করুন",
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সহপাঠী বা গ্রুপের নাম") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_chat_name_input")
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("ডিপার্টমেন্ট / পর্ব") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = firstMsg,
                    onValueChange = { firstMsg = it },
                    label = { Text("প্রথম মেসেজ (ঐচ্ছিক)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name, role, firstMsg)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlip,
                    contentColor = Color.White
                )
            ) {
                Text("চ্যাট শুরু করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = palette.textMain)
            }
        }
    )
}

// 20% smaller chat contact card
@Composable
fun BlipContactRow(
    contact: BlipContact,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("blip_contact_${contact.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = contact.avatar,
                    contentDescription = contact.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                if (contact.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.BottomEnd)
                            .background(AccentBlip, CircleShape)
                            .border(1.5.dp, palette.surface, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 12.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = contact.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (contact.unread > 0) AccentBlip else palette.textMuted,
                            fontWeight = if (contact.unread > 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 9.5.sp
                        )
                    )
                }

                Text(
                    text = contact.role,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.accent,
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contact.msg,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = palette.textMuted,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (contact.unread > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = AccentBlip,
                            modifier = Modifier.size(16.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${contact.unread}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConversationRoomScreen(
    contact: BlipContact,
    isTyping: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendVideoMessage: (videoUri: String, videoMeta: String, aspectRatio: Float, caption: String) -> Unit,
    onSendAttachmentMessage: (
        imageUri: String,
        fileUri: String,
        fileName: String,
        fileMime: String,
        fileSizeText: String,
        aspectRatio: Float,
        caption: String
    ) -> Unit,
    onSendVoiceMessage: (voiceUri: String, durationSec: Int) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var isOptimizingChatVideo by remember { mutableStateOf(false) }
    var chatVideoProgress by remember { mutableFloatStateOf(0f) }
    var zoomImageModel by remember { mutableStateOf<Any?>(null) }

    // Voice Recording State
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceSeconds by remember { mutableIntStateOf(0) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeVoiceFile by remember { mutableStateOf<File?>(null) }

    val listState = rememberLazyListState()
    val quickReplies = remember {
        listOf("ল্যাব নোটটা পাঠাও তো!", "আজকের ক্লাস কখন?", "ধন্যবাদ ভাই!")
    }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceSeconds = 0
            while (isRecordingVoice) {
                delay(1000)
                voiceSeconds++
            }
        }
    }

    fun startVoiceRecording() {
        try {
            val outFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            activeVoiceFile = outFile
            mediaRecorder = recorder
            isRecordingVoice = true
        } catch (e: Exception) {
            isRecordingVoice = false
            Toast.makeText(context, "ভয়েস রেকর্ড শুরু করা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun stopAndSendVoiceRecording(shouldSend: Boolean) {
        val rec = mediaRecorder
        val file = activeVoiceFile
        val dur = voiceSeconds.coerceAtLeast(1)
        isRecordingVoice = false
        mediaRecorder = null
        activeVoiceFile = null
        try {
            rec?.stop()
        } catch (_: Exception) {
        }
        try {
            rec?.release()
        } catch (_: Exception) {
        }
        if (shouldSend && file != null && file.exists() && file.length() > 0L) {
            if (file.length() <= 5L * 1024L * 1024L) {
                onSendVoiceMessage(Uri.fromFile(file).toString(), dur)
            } else {
                file.delete()
                Toast.makeText(context, "ভয়েস মেসেজ ৫ MB-এর বেশি হতে পারবে না", Toast.LENGTH_SHORT).show()
            }
        } else {
            file?.delete()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaRecorder?.stop()
            } catch (_: Exception) {
            }
            try {
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
        }
    }

    val voicePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            Toast.makeText(context, "ভয়েস পাঠাতে মাইক্রোফোন পারমিশন দিন", Toast.LENGTH_SHORT).show()
        }
    }

    // Unified Attachment Picker (Image, Audio, PDF, DOC, Video — Strictly NO APK/XAPK/EXE)
    val attachmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val fileName = resolveDisplayName(context, uri)
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val mime = context.contentResolver.getType(uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
            ?: "application/octet-stream"

        if (ext in BLOCKED_ATTACHMENT_EXTENSIONS ||
            mime.equals("application/vnd.android.package-archive", ignoreCase = true)
        ) {
            Toast.makeText(
                context,
                "নিরাপত্তার জন্য APK বা ইনস্টলার ফাইল পাঠানো নিষিদ্ধ",
                Toast.LENGTH_LONG
            ).show()
            return@rememberLauncherForActivityResult
        }

        val sizeBytes = MediaConverterEngine.queryUriSizeBytes(context, uri)
        val captionSnapshot = inputText.trim()

        if (mime.startsWith("video/")) {
            // Chat new video max 30 MB, optimized to 480p & 24 FPS without trimming
            if (sizeBytes > 180L * 1024L * 1024L) {
                Toast.makeText(context, "ভিডিও সাইজ অনেক বড় (সর্বোচ্চ ৩০ MB অনুমোদিত)", Toast.LENGTH_LONG).show()
                return@rememberLauncherForActivityResult
            }
            isOptimizingChatVideo = true
            chatVideoProgress = 0f
            scope.launch {
                try {
                    val result = MediaConverterEngine.optimizeVideoForUpload(
                        context = context,
                        sourceUri = uri,
                        maxSizeMb = 30,
                        onProgress = { chatVideoProgress = it }
                    )
                    if (result.outputBytes > 30L * 1024L * 1024L) {
                        throw IllegalStateException("চ্যাটে ভিডিও সাইজ ৩০ MB-এর বেশি অনুমোদিত নয়")
                    }
                    val orig = MediaConverterEngine.formatReadableSize(result.originalBytes)
                    val out = MediaConverterEngine.formatReadableSize(result.outputBytes)
                    val resLabel = if (result.wasDownscaledFromAbove480p) "480p" else "${minOf(result.width, result.height)}p"
                    val meta = "$orig → $out • $resLabel • 24 FPS"
                    onSendVideoMessage(result.uriString, meta, result.aspectRatio, captionSnapshot)
                    if (captionSnapshot.isNotEmpty()) inputText = ""
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        e.localizedMessage ?: "চ্যাটে ভিডিও ৩০ MB-এর মধ্যে অপ্টিমাইজ করা যায়নি",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isOptimizingChatVideo = false
                }
            }
        } else {
            // Non-video files strictly max 5 MB
            if (sizeBytes > 5L * 1024L * 1024L) {
                Toast.makeText(
                    context,
                    "ফাইলের সাইজ সর্বোচ্চ ৫ MB হতে পারবে (নির্বাচিত: ${MediaConverterEngine.formatReadableSize(sizeBytes)})",
                    Toast.LENGTH_LONG
                ).show()
                return@rememberLauncherForActivityResult
            }
            val copied = copyAttachmentToAppCache(context, uri, fileName)
            val effectiveUri = if (copied != null) Uri.fromFile(copied).toString() else uri.toString()
            val readableSize = MediaConverterEngine.formatReadableSize(copied?.length() ?: sizeBytes)

            if (mime.startsWith("image/")) {
                val ratio = resolveUriImageRatio(context, uri)
                onSendAttachmentMessage(
                    effectiveUri,
                    "",
                    fileName,
                    mime,
                    readableSize,
                    ratio,
                    captionSnapshot
                )
            } else {
                onSendAttachmentMessage(
                    "",
                    effectiveUri,
                    fileName,
                    mime,
                    readableSize,
                    4f / 3f,
                    captionSnapshot
                )
            }
            if (captionSnapshot.isNotEmpty()) inputText = ""
        }
    }

    // 1-on-1 Personal STUN Voice & Video Call state + runtime permission launcher
    var activeCallType by remember { mutableStateOf<PersonalCallType?>(null) }
    var pendingCallType by remember { mutableStateOf<PersonalCallType?>(null) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micGranted = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camGranted = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasCameraPermission = camGranted

        val requested = pendingCallType
        pendingCallType = null

        if (requested != null) {
            if (micGranted) {
                activeCallType = requested
            } else {
                Toast.makeText(context, "কলের জন্য মাইক্রোফোন পারমিশন প্রয়োজন", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchPersonalCall(type: PersonalCallType) {
        val required = if (type == PersonalCallType.VIDEO) {
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        }
        val missing = required.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        hasCameraPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (missing.isEmpty()) {
            activeCallType = type
        } else {
            pendingCallType = type
            callPermissionLauncher.launch(missing.toTypedArray())
        }
    }

    LaunchedEffect(contact.history.size, isTyping) {
        if (contact.history.isNotEmpty()) {
            listState.animateScrollToItem(contact.history.size - 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .imePadding()
        ) {
            // 35% Smaller Conversation Header (Only header shown in personal chat)
            Surface(
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box {
                        AsyncImage(
                            model = contact.avatar,
                            contentDescription = contact.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                        )
                        if (contact.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(AccentBlip, CircleShape)
                                    .border(1.5.dp, palette.surface, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTyping) "টাইপ করছে..." else "${contact.role} • ${if (contact.isOnline) "অনলাইন" else "অফলাইন"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isTyping || contact.isOnline) AccentBlip else palette.textMuted,
                                fontSize = 9.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { launchPersonalCall(PersonalCallType.VOICE) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("chat_voice_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "1-on-1 Voice Call",
                            tint = AccentBlip,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    IconButton(
                        onClick = { launchPersonalCall(PersonalCallType.VIDEO) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("chat_video_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "1-on-1 Video Call",
                            tint = AccentRipple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Message Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(contact.history, key = { it.id }) { msg ->
                    BlipMessageBubble(
                        msg = msg,
                        onImageClick = { img -> zoomImageModel = img }
                    )
                }

                if (isTyping) {
                    item(key = "typing_bubble") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = "লিখছে...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 10.5.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Compact Quick Replies (20% smaller)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(quickReplies) { reply ->
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.clickable { onSendMessage(reply) }
                    ) {
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMain,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Video optimization progress banner (30 MB cap, 480p 24fps)
            if (isOptimizingChatVideo) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = AccentAura
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ভিডিও 480p ও 24 FPS-এ অপ্টিমাইজ হচ্ছে (সর্বোচ্চ ৩০ MB)...",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = palette.textMain,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { chatVideoProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 20% Smaller Input Bar (Zero left icons; Voice & Attachment/Gallery on right beside Send)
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
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRecordingVoice) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = AccentClash.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Recording",
                                    tint = AccentClash,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "রেকর্ড হচ্ছে... ${voiceSeconds}s",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = AccentClash,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { stopAndSendVoiceRecording(shouldSend = false) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cancel Voice",
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            shape = CircleShape,
                            color = AccentClash,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { stopAndSendVoiceRecording(shouldSend = true) }
                                .testTag("blip_voice_send_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop and Send Voice",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.background,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 36.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "মেসেজ লিখুন...",
                                        color = palette.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                                BasicTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.textMain,
                                        fontSize = 12.sp
                                    ),
                                    cursorBrush = SolidColor(AccentBlip),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("blip_chat_input")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(5.dp))

                        // Right-side Voice Note Icon
                        IconButton(
                            onClick = {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    startVoiceRecording()
                                } else {
                                    voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("blip_voice_record_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Record Voice Message",
                                tint = AccentBlip,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Right-side Attachment / Gallery Icon
                        IconButton(
                            onClick = {
                                if (!isOptimizingChatVideo) {
                                    attachmentPicker.launch(
                                        arrayOf(
                                            "image/*",
                                            "video/*",
                                            "audio/*",
                                            "application/pdf",
                                            "application/msword",
                                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                            "*/*"
                                        )
                                    )
                                }
                            },
                            enabled = !isOptimizingChatVideo,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("blip_attachment_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attach Photo, Video, Audio or File",
                                tint = AccentAura,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Surface(
                            shape = CircleShape,
                            color = if (inputText.isBlank()) palette.border else AccentBlip,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable(enabled = inputText.isNotBlank()) {
                                    onSendMessage(inputText.trim())
                                    inputText = ""
                                }
                                .testTag("blip_send_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Message",
                                    tint = if (inputText.isBlank()) palette.textMuted else Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeCallType != null) {
            PersonalCallOverlay(
                contact = contact,
                callType = activeCallType!!,
                hasCameraPermission = hasCameraPermission,
                onEndCall = { activeCallType = null }
            )
        }

        if (zoomImageModel != null) {
            ZoomableUrlImageDialog(
                imageModel = zoomImageModel!!,
                title = contact.name,
                onDismiss = { zoomImageModel = null }
            )
        }
    }
}

// 20% smaller chat message bubble supporting text, video, photo, voice, document, and shared Feed posts
@Composable
fun BlipMessageBubble(
    msg: ChatMessage,
    onImageClick: ((Any) -> Unit)? = null
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val isUser = msg.sender == "user"

    var isPlayingVoice by remember(msg.id) { mutableStateOf(false) }
    var voicePlayer by remember(msg.id) { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(msg.id) {
        onDispose {
            try {
                voicePlayer?.stop()
            } catch (_: Exception) {
            }
            try {
                voicePlayer?.release()
            } catch (_: Exception) {
            }
            voicePlayer = null
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 15.dp,
                topEnd = 15.dp,
                bottomStart = if (isUser) 15.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 15.dp
            ),
            color = if (isUser) UserBubbleGreen else palette.surface,
            border = if (isUser) null else BorderStroke(1.dp, palette.border),
            modifier = Modifier.widthIn(max = 235.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                if (msg.sharedPostAuthor.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isUser) Color.White.copy(alpha = 0.14f) else palette.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(
                                text = "শেয়ার করা পোস্ট • ${msg.sharedPostAuthor}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isUser) Color.White else palette.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            )
                            if (msg.sharedPostText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.sharedPostText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isUser) Color.White.copy(alpha = 0.92f) else palette.textMain,
                                        fontSize = 10.5.sp
                                    ),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (msg.imageUri.isNotBlank()) {
                    val safeRatio = msg.aspectRatio.coerceIn(9f / 16f, 16f / 9f)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val maxW = maxWidth
                        val maxH = 260.dp
                        val wFromH = maxH * safeRatio
                        val finalW = if (wFromH < maxW) wFromH else maxW
                        val finalH = finalW / safeRatio

                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(msg.imageUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Chat Photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(finalW)
                                .height(finalH)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onImageClick?.invoke(msg.imageUri) }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (msg.videoUri.isNotBlank()) {
                    Box(modifier = Modifier.widthIn(min = 170.dp, max = 215.dp)) {
                        PostVideoAttachmentCard(
                            videoUri = msg.videoUri,
                            aspectRatio = msg.aspectRatio
                        )
                    }
                    if (msg.videoMeta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = msg.videoMeta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isUser) Color.White.copy(alpha = 0.85f) else palette.accent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    if (msg.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                if (msg.voiceUri.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUser) Color.White.copy(alpha = 0.16f) else palette.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isPlayingVoice) {
                                    try {
                                        voicePlayer?.pause()
                                    } catch (_: Exception) {
                                    }
                                    isPlayingVoice = false
                                } else {
                                    try {
                                        voicePlayer?.release()
                                        val mp = MediaPlayer().apply {
                                            setDataSource(context, Uri.parse(msg.voiceUri))
                                            prepare()
                                            setOnCompletionListener {
                                                isPlayingVoice = false
                                            }
                                            start()
                                        }
                                        voicePlayer = mp
                                        isPlayingVoice = true
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "অডিও প্লে করা যায়নি", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingVoice) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play Voice",
                                tint = if (isUser) Color.White else AccentBlip,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ভয়েস মেসেজ • ${msg.voiceDurationSec}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isUser) Color.White else palette.textMain,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                }

                if (msg.fileUri.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUser) Color.White.copy(alpha = 0.16f) else palette.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(msg.fileUri), msg.fileMime.ifBlank { "*/*" })
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(viewIntent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "ফাইলটি ওপেন করার অ্যাপ নেই", Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = msg.fileName,
                                tint = if (isUser) Color.White else AccentAura,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msg.fileName.ifBlank { "ডকুমেন্ট ফাইল" },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isUser) Color.White else palette.textMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (msg.fileSizeText.isNotBlank()) {
                                    Text(
                                        text = msg.fileSizeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isUser) Color.White.copy(alpha = 0.78f) else palette.textMuted,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (msg.text.isNotBlank()) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isUser) Color.White else palette.textMain,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isUser) Color.White.copy(alpha = 0.78f) else palette.textMuted,
                            fontSize = 8.5.sp
                        )
                    )
                    if (isUser) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Delivered",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}

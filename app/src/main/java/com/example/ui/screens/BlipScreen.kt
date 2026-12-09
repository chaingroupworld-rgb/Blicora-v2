package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.BlipContact
import com.example.data.model.ChatMessage
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.theme.UserBubbleGreen
import com.example.ui.viewmodel.PolyViewModel
import com.example.util.MediaConverterEngine
import kotlinx.coroutines.launch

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

    var searchQuery by remember { mutableStateOf("") }

    // Hide ONLY bottom nav on scroll down, show on slight scroll up — Top Bar & Search Header stay untouched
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
            }
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Fixed Search Chats Bar (Never hides on scroll)
                Surface(
                    color = palette.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Chats",
                            tint = palette.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = "সহপাঠী বা মেসেজ খুঁজুন...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 13.sp
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = palette.textMain,
                                unfocusedTextColor = palette.textMain,
                                cursorColor = AccentBlip
                            )
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Online Quick Avatars Strip
                val onlineContacts = remember(contacts) { contacts.filter { it.isOnline } }
                if (onlineContacts.isNotEmpty() && searchQuery.isBlank()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(onlineContacts, key = { "online_${it.id}" }) { contact ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable { viewModel.openChat(contact) }
                            ) {
                                Box {
                                    AsyncImage(
                                        model = contact.avatar,
                                        contentDescription = contact.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, AccentBlip, CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .align(Alignment.BottomEnd)
                                            .background(AccentBlip, CircleShape)
                                            .border(2.dp, palette.background, CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = contact.name.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMain,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Chat Contacts List with Bottom-Nav Scroll Hiding
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(chatScrollConnection),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredContacts, key = { it.id }) { contact ->
                        BlipContactRow(
                            contact = contact,
                            onClick = { viewModel.openChat(contact) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(92.dp))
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
                    .padding(end = 18.dp, bottom = 92.dp)
                    .size(56.dp)
                    .testTag("blip_new_chat_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.AddComment,
                    contentDescription = "New Chat"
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

@Composable
fun BlipContactRow(
    contact: BlipContact,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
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
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = contact.avatar,
                    contentDescription = contact.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                if (contact.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .background(AccentBlip, CircleShape)
                            .border(2.dp, palette.surface, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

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
                            fontSize = 14.5.sp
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
                            fontSize = 11.sp
                        )
                    )
                }

                Text(
                    text = contact.role,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.accent,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contact.msg,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = palette.textMuted,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (contact.unread > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = AccentBlip,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${contact.unread}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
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
    onSendVideoMessage: (videoUri: String, videoMeta: String, aspectRatio: Float, caption: String) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var isOptimizingChatVideo by remember { mutableStateOf(false) }
    var chatVideoProgress by remember { mutableFloatStateOf(0f) }
    val listState = rememberLazyListState()
    val quickReplies = remember {
        listOf("ল্যাব নোটটা পাঠাও তো!", "আজকের ক্লাস কখন?", "ধন্যবাদ ভাই!")
    }

    val chatVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isOptimizingChatVideo = true
            chatVideoProgress = 0f
            val captionSnapshot = inputText.trim()
            scope.launch {
                try {
                    val result = MediaConverterEngine.optimizeVideoForUpload(
                        context = context,
                        sourceUri = uri,
                        maxSizeMb = 50,
                        onProgress = { chatVideoProgress = it }
                    )
                    val orig = MediaConverterEngine.formatReadableSize(result.originalBytes)
                    val out = MediaConverterEngine.formatReadableSize(result.outputBytes)
                    val resLabel = if (result.wasDownscaledFromAbove480p) "480p" else "${minOf(result.width, result.height)}p"
                    val meta = "$orig → $out • $resLabel • 24 FPS"
                    onSendVideoMessage(result.uriString, meta, result.aspectRatio, captionSnapshot)
                    if (captionSnapshot.isNotEmpty()) {
                        inputText = ""
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        e.localizedMessage ?: "ভিডিও ৫০ MB এর মধ্যে অপ্টিমাইজ করা যায়নি",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isOptimizingChatVideo = false
                }
            }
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
            // Conversation Header with 1-on-1 STUN Voice & Video Call Controls
            Surface(
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textMain
                        )
                    }

                    Box {
                        AsyncImage(
                            model = contact.avatar,
                            contentDescription = contact.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        if (contact.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(AccentBlip, CircleShape)
                                    .border(2.dp, palette.surface, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTyping) "টাইপ করছে..." else "${contact.role} • ${if (contact.isOnline) "অনলাইন" else "অফলাইন"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isTyping || contact.isOnline) AccentBlip else palette.textMuted,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 1-on-1 STUN Voice Call Button
                    IconButton(
                        onClick = { launchPersonalCall(PersonalCallType.VOICE) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("chat_voice_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "1-on-1 Voice Call",
                            tint = AccentBlip,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 1-on-1 STUN Video Call Button
                    IconButton(
                        onClick = { launchPersonalCall(PersonalCallType.VIDEO) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("chat_video_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "1-on-1 Video Call",
                            tint = AccentRipple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Message Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contact.history, key = { it.id }) { msg ->
                    BlipMessageBubble(msg = msg)
                }

                if (isTyping) {
                    item(key = "typing_bubble") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = "লিখছে...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Student Replies
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickReplies) { reply ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.clickable { onSendMessage(reply) }
                    ) {
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMain,
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Video compression progress strip above input bar
            if (isOptimizingChatVideo) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AccentAura
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ভিডিও 480p ও 24 FPS-এ অপ্টিমাইজ হচ্ছে (ভিডিও কাটা হচ্ছে না)...",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = palette.textMain,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { chatVideoProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Input Bar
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
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (!isOptimizingChatVideo) {
                                chatVideoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }
                        },
                        enabled = !isOptimizingChatVideo,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("chat_upload_video_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = "Send Video (max 50MB, 480p 24fps)",
                            tint = AccentAura,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "মেসেজ লিখুন...",
                                color = palette.textMuted,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("blip_chat_input"),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.background,
                            unfocusedContainerColor = palette.background,
                            focusedBorderColor = AccentBlip,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textMain,
                            unfocusedTextColor = palette.textMain,
                            cursorColor = AccentBlip
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (inputText.isBlank()) palette.border else AccentBlip,
                        modifier = Modifier
                            .size(48.dp)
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
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen 1-on-1 STUN Voice / Video Call Overlay
        if (activeCallType != null) {
            PersonalCallOverlay(
                contact = contact,
                callType = activeCallType!!,
                hasCameraPermission = hasCameraPermission,
                onEndCall = { activeCallType = null }
            )
        }
    }
}

@Composable
fun BlipMessageBubble(msg: ChatMessage) {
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
            color = if (isUser) UserBubbleGreen else palette.surface,
            border = if (isUser) null else BorderStroke(1.dp, palette.border),
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                if (msg.videoUri.isNotBlank()) {
                    Box(modifier = Modifier.widthIn(min = 210.dp, max = 260.dp)) {
                        PostVideoAttachmentCard(
                            videoUri = msg.videoUri,
                            aspectRatio = msg.aspectRatio
                        )
                    }
                    if (msg.videoMeta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = msg.videoMeta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isUser) Color.White.copy(alpha = 0.85f) else palette.accent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    if (msg.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
                if (msg.text.isNotBlank()) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isUser) Color.White else palette.textMain,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isUser) Color.White.copy(alpha = 0.78f) else palette.textMuted,
                            fontSize = 10.sp
                        )
                    )
                    if (isUser) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Delivered",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

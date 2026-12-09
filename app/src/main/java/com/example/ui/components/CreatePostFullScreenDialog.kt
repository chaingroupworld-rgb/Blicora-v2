package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CampusGroup
import com.example.data.repository.BlicoraData
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.util.MediaConverterEngine
import com.example.util.VideoUploadOptimizeResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object PostLinkSanitizer {
    private val LINK_PATTERN = Regex(
        """(?i)(?:https?://|ftp://|www\.)\S+|\b[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.(?:com|net|org|edu|gov|io|co|me|xyz|info|biz|tv|app|dev|bd|in|uk|ly|gl|gg|ai|link|site|online|tech|club|top|cc)(?:/\S*)?"""
    )

    fun containsLink(input: String): Boolean = LINK_PATTERN.containsMatchIn(input)

    fun stripLinks(input: String): String {
        return LINK_PATTERN.replace(input, "")
            .replace(Regex("[ ]{2,}"), " ")
    }
}

private fun resolveImageAspectRatio(context: Context, uri: Uri): Float {
    return try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
        if (opts.outWidth > 0 && opts.outHeight > 0) {
            (opts.outWidth.toFloat() / opts.outHeight.toFloat()).coerceIn(9f / 16f, 16f / 9f)
        } else {
            4f / 3f
        }
    } catch (_: Exception) {
        4f / 3f
    }
}

@Composable
fun CreatePostFullScreenDialog(
    authorName: String,
    authorAvatar: String,
    targetGroup: CampusGroup? = null,
    onDismiss: () -> Unit,
    onPublish: (
        text: String,
        category: String,
        imageUri: String,
        videoUri: String,
        aspectRatio: Float
    ) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current

    val categories = remember { BlicoraData.rippleCategories.filter { it != "সব" } }
    var selectedCategory by remember {
        mutableStateOf(
            if (targetGroup != null) targetGroup.categoryDepartment
            else (categories.firstOrNull() ?: "ক্যাম্পাস")
        )
    }
    var postText by remember { mutableStateOf("") }
    var attachedImageUri by remember { mutableStateOf("") }
    var attachedVideoUri by remember { mutableStateOf("") }
    var imageAspectRatio by remember { mutableFloatStateOf(4f / 3f) }
    var videoOptimizeResult by remember { mutableStateOf<VideoUploadOptimizeResult?>(null) }
    var isOptimizingVideo by remember { mutableStateOf(false) }
    var videoOptimizeProgress by remember { mutableFloatStateOf(0f) }
    var videoOptimizeError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    var showDiscardConfirm by remember { mutableStateOf(false) }
    var linkAlertCounter by remember { mutableIntStateOf(0) }
    var showLinkSecurityNotice by remember { mutableStateOf(false) }

    // Automatically hide the bottom security notification after 5 seconds
    LaunchedEffect(linkAlertCounter) {
        if (linkAlertCounter > 0) {
            showLinkSecurityNotice = true
            delay(5000L)
            showLinkSecurityNotice = false
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still works cleanly for session preview/playback
            }
            imageAspectRatio = resolveImageAspectRatio(context, uri)
            attachedImageUri = uri.toString()
            attachedVideoUri = ""
            videoOptimizeResult = null
            videoOptimizeError = null
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachedImageUri = ""
            attachedVideoUri = ""
            videoOptimizeResult = null
            videoOptimizeError = null
            isOptimizingVideo = true
            videoOptimizeProgress = 0f

            scope.launch {
                try {
                    val result = MediaConverterEngine.optimizeVideoForUpload(
                        context = context,
                        sourceUri = uri,
                        maxSizeMb = 50,
                        onProgress = { p -> videoOptimizeProgress = p }
                    )
                    videoOptimizeResult = result
                    attachedVideoUri = result.uriString
                    imageAspectRatio = result.aspectRatio
                } catch (e: Exception) {
                    videoOptimizeError = e.localizedMessage ?: "ভিডিও ৫০ MB এর মধ্যে অপ্টিমাইজ করা যায়নি"
                } finally {
                    isOptimizingVideo = false
                }
            }
        }
    }

    val canPublish = !isOptimizingVideo &&
        (postText.isNotBlank() || attachedImageUri.isNotBlank() || attachedVideoUri.isNotBlank()) &&
        !PostLinkSanitizer.containsLink(postText)

    Dialog(
        onDismissRequest = { showDiscardConfirm = true },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler {
            showDiscardConfirm = true
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .testTag("create_post_fullscreen_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 35% Smaller Full-screen Top Bar with Discard (Left) & Post/Publish (Right)
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { showDiscardConfirm = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("post_discard_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Discard",
                                tint = AccentClash,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "ডিসকার্ড",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = AccentClash,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        Text(
                            text = if (targetGroup != null) "গ্রুপে পোস্ট করুন" else "নতুন পোস্ট",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 13.5.sp
                            )
                        )

                        Button(
                            onClick = {
                                if (PostLinkSanitizer.containsLink(postText)) {
                                    postText = PostLinkSanitizer.stripLinks(postText)
                                    linkAlertCounter++
                                } else if (canPublish) {
                                    onPublish(
                                        postText.trim(),
                                        selectedCategory,
                                        attachedImageUri,
                                        attachedVideoUri,
                                        imageAspectRatio
                                    )
                                }
                            },
                            enabled = canPublish,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("publish_post_btn")
                        ) {
                            Text(
                                text = "পাবলিশ",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }

                // Scrollable Composer Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Author & Target Group Attribution Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(authorAvatar)
                                .crossfade(true)
                                .build(),
                            contentDescription = authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, palette.accent.copy(alpha = 0.45f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = authorName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain
                                )
                            )
                            Text(
                                text = if (targetGroup != null) {
                                    "পোস্ট হচ্ছে: ${targetGroup.name}"
                                } else {
                                    "ক্যাম্পাস Feed-এ পাবলিক পোস্ট"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (targetGroup != null) AccentRipple else palette.textMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    // Feed category selector (hidden when posting inside a specific Group)
                    if (targetGroup == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "ক্যাটাগরি নির্বাচন করুন",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.textMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    val isSelected = selectedCategory == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.onAccent,
                                            containerColor = palette.surface,
                                            labelColor = palette.textMain
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Post Details Text Field (strips links immediately & triggers 5s notification)
                    OutlinedTextField(
                        value = postText,
                        onValueChange = { incoming ->
                            if (PostLinkSanitizer.containsLink(incoming)) {
                                val stripped = PostLinkSanitizer.stripLinks(incoming)
                                postText = stripped
                                linkAlertCounter++
                            } else {
                                postText = incoming
                            }
                        },
                        placeholder = {
                            Text(
                                text = "পোস্টের বিস্তারিত লিখুন... (ফটো বা ভিডিও যুক্ত করতে পারবেন, তবে কোনো লিংক দেওয়া যাবে না)",
                                color = palette.textMuted,
                                fontSize = 14.sp
                            )
                        },
                        minLines = 6,
                        maxLines = 14,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surface,
                            unfocusedContainerColor = palette.surface,
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textMain,
                            unfocusedTextColor = palette.textMain
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_post_text_input")
                    )

                    // Photo & Video Picker Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, AccentBlip.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("post_add_photo_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Add Photo",
                                    tint = AccentBlip,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ফটো যোগ করুন",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = palette.textMain,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                }
                                .testTag("post_add_video_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Add Video",
                                    tint = AccentAura,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ভিডিও যোগ করুন",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = palette.textMain,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    // Attached Image Preview
                    if (attachedImageUri.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(attachedImageUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Selected photo preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 380.dp)
                                    .aspectRatio(imageAspectRatio)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(34.dp)
                                    .clickable { attachedImageUri = "" }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Video Optimization Progress / Error
                    if (isOptimizingVideo) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = AccentAura
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "ভিডিও অপ্টিমাইজ হচ্ছে (480p • 24 FPS • অনুপাত ঠিক রেখে)...",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = palette.textMain,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { videoOptimizeProgress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (videoOptimizeError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AccentClash.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = videoOptimizeError ?: "",
                                color = AccentClash,
                                fontSize = 12.5.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Attached Video Preview
                    if (attachedVideoUri.isNotBlank()) {
                        val opt = videoOptimizeResult
                        val subtitleText = if (opt != null) {
                            val orig = MediaConverterEngine.formatReadableSize(opt.originalBytes)
                            val out = MediaConverterEngine.formatReadableSize(opt.outputBytes)
                            val resLabel = if (opt.wasDownscaledFromAbove480p) "480p-তে আনা হয়েছে" else "${minOf(opt.width, opt.height)}p"
                            "$orig → $out • $resLabel • 24 FPS • ভিডিও কাটা হয়নি"
                        } else {
                            "পোস্ট পাবলিশ করলে ফিড ও গ্রুপে ভিডিও দেখা যাবে"
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Selected Video",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ভিডিও যুক্ত হয়েছে (সর্বোচ্চ ৫০ MB)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFFCBD5E1)
                                        )
                                    )
                                }
                                IconButton(onClick = {
                                    attachedVideoUri = ""
                                    videoOptimizeResult = null
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove video",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(64.dp))
                }
            }

            // 5-second Bottom Notification-style Banner when a link is pasted/typed
            AnimatedVisibility(
                visible = showLinkSecurityNotice,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("link_security_notice_banner")
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF7F1D1D),
                    border = BorderStroke(1.dp, AccentClash),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Security Notice",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "শিক্ষার্থীর নিরাপত্তার লক্ষ্যে লিংক দেয়া নিষিদ্ধ করা হয়েছে।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // Discard Confirmation Dialog
    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "পোস্ট ডিসকার্ড করতে চান?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
            },
            text = {
                Text(
                    text = "ডিসকার্ড করলে আপনার লেখা ও যুক্ত করা মিডিয়া বাতিল হয়ে আগের পেজে ফিরে যাবে।",
                    style = MaterialTheme.typography.bodyMedium.copy(color = palette.textMuted)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentClash,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_discard_btn")
                ) {
                    Text("হ্যাঁ, ডিসকার্ড করুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardConfirm = false },
                    modifier = Modifier.testTag("cancel_discard_btn")
                ) {
                    Text("পোস্টে থাকুন", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

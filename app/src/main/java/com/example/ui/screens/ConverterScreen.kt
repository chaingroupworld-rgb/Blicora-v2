package com.example.ui.screens

import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.util.AudioTargetFormat
import com.example.util.MediaCategory
import com.example.util.MediaConvertResult
import com.example.util.MediaConverterEngine
import com.example.util.PhotoTargetFormat
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ConverterTab(val label: String, val icon: ImageVector) {
    PHOTO("ফটো", Icons.Default.Image),
    AUDIO("অডিও", Icons.Default.AudioFile),
    VIDEO("ভিডিও", Icons.Default.Movie)
}

@Composable
fun ConverterScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(ConverterTab.PHOTO) }
    var isProcessing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var convertResult by remember { mutableStateOf<MediaConvertResult?>(null) }
    var savedSuccess by remember { mutableStateOf(false) }

    // Photo state
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPhotoName by remember { mutableStateOf("") }
    var selectedPhotoSize by remember { mutableStateOf(0L) }
    var photoFormat by remember { mutableStateOf(PhotoTargetFormat.JPEG) }
    var photoQuality by remember { mutableFloatStateOf(70f) }
    var photoScale by remember { mutableIntStateOf(75) }

    // Audio state
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioName by remember { mutableStateOf("") }
    var selectedAudioSize by remember { mutableStateOf(0L) }
    var audioFormat by remember { mutableStateOf(AudioTargetFormat.M4A_AAC) }
    var audioBitrate by remember { mutableIntStateOf(96_000) }

    // Video state
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedVideoName by remember { mutableStateOf("") }
    var selectedVideoSize by remember { mutableStateOf(0L) }
    var videoTargetFps by remember { mutableIntStateOf(24) }
    var videoMaxShortSide by remember { mutableIntStateOf(480) }
    var videoBitrate by remember { mutableIntStateOf(1_000_000) }

    fun resolveDisplayName(uri: Uri, fallback: String): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else fallback
                    } else fallback
                } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            selectedPhotoName = resolveDisplayName(uri, "নির্বাচিত ছবি")
            selectedPhotoSize = MediaConverterEngine.queryUriSizeBytes(context, uri)
            convertResult = null
            savedSuccess = false
            errorMessage = null
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedVideoUri = uri
            selectedVideoName = resolveDisplayName(uri, "নির্বাচিত ভিডিও")
            selectedVideoSize = MediaConverterEngine.queryUriSizeBytes(context, uri)
            convertResult = null
            savedSuccess = false
            errorMessage = null
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedAudioUri = uri
            selectedAudioName = resolveDisplayName(uri, "নির্বাচিত অডিও")
            selectedAudioSize = MediaConverterEngine.queryUriSizeBytes(context, uri)
            convertResult = null
            savedSuccess = false
            errorMessage = null
        }
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        val res = convertResult
        if (destUri != null && res != null) {
            scope.launch {
                val ok = MediaConverterEngine.writeFileToUri(context, res.outputFile, destUri)
                if (ok) {
                    savedSuccess = true
                    Toast.makeText(context, "ফাইলটি সফলভাবে সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "সেভ করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun saveConvertedOutput(res: MediaConvertResult) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            scope.launch {
                val ok = MediaConverterEngine.saveResultToMediaStoreQPlus(context, res)
                if (ok) {
                    savedSuccess = true
                    val folder = when (res.category) {
                        MediaCategory.IMAGE -> "Pictures/BLicora"
                        MediaCategory.AUDIO -> "Music/BLicora"
                        MediaCategory.VIDEO -> "Movies/BLicora"
                    }
                    Toast.makeText(context, "সেভ হয়েছে: $folder", Toast.LENGTH_SHORT).show()
                } else {
                    createDocLauncher.launch(res.displayName)
                }
            }
        } else {
            createDocLauncher.launch(res.displayName)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("converter_screen")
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
                        .testTag("converter_back_button")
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
                        text = "Converter",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "ফটো, অডিও এবং ভিডিও ফরম্যাট, সাইজ ও FPS কনভার্টার",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }
        }

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConverterTab.entries.forEach { tab ->
                val isSelected = activeTab == tab
                val accent = when (tab) {
                    ConverterTab.PHOTO -> AccentRipple
                    ConverterTab.AUDIO -> AccentAura
                    ConverterTab.VIDEO -> AccentNeon
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) accent else palette.surface,
                    border = BorderStroke(1.dp, if (isSelected) accent else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(enabled = !isProcessing) {
                            activeTab = tab
                            convertResult = null
                            savedSuccess = false
                            errorMessage = null
                        }
                        .testTag("converter_tab_${tab.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) Color.White else palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.White else palette.textMain,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            when (activeTab) {
                ConverterTab.PHOTO -> {
                    PickerCard(
                        title = if (selectedPhotoUri == null) "গ্যালারি থেকে ফটো নির্বাচন করুন" else selectedPhotoName,
                        subtitle = if (selectedPhotoUri == null) "JPEG, PNG বা WEBP-তে কনভার্ট ও সাইজ কমান" else "মূল সাইজ: ${MediaConverterEngine.formatReadableSize(selectedPhotoSize)}",
                        icon = Icons.Default.Image,
                        accent = AccentRipple,
                        buttonLabel = if (selectedPhotoUri == null) "ফটো বেছে নিন" else "অন্য ফটো নিন",
                        enabled = !isProcessing,
                        onPick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )

                    if (selectedPhotoUri != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Selected Photo Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SectionTitle("ফরম্যাট নির্বাচন করুন")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhotoTargetFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = photoFormat == fmt,
                                onClick = { photoFormat = fmt },
                                label = { Text(fmt.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    SectionTitle("রেজোলিউশন স্কেল: $photoScale%")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100, 75, 50, 25).forEach { scale ->
                            FilterChip(
                                selected = photoScale == scale,
                                onClick = { photoScale = scale },
                                label = { Text("$scale%") }
                            )
                        }
                    }

                    if (photoFormat != PhotoTargetFormat.PNG) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionTitle("কোয়ালিটি (কম = ছোট সাইজ): ${photoQuality.roundToInt()}%")
                        Slider(
                            value = photoQuality,
                            onValueChange = { photoQuality = it },
                            valueRange = 15f..100f
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val uri = selectedPhotoUri ?: return@Button
                            isProcessing = true
                            errorMessage = null
                            convertResult = null
                            savedSuccess = false
                            scope.launch {
                                try {
                                    convertResult = MediaConverterEngine.convertAndCompressImage(
                                        context = context,
                                        sourceUri = uri,
                                        targetFormat = photoFormat,
                                        qualityPercent = photoQuality.roundToInt(),
                                        scalePercent = photoScale
                                    )
                                } catch (e: Exception) {
                                    errorMessage = e.localizedMessage ?: "ফটো কনভার্ট করতে সমস্যা হয়েছে"
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        enabled = selectedPhotoUri != null && !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRipple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_photo_btn")
                    ) {
                        Text("ফটো কনভার্ট ও সাইজ কমান", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                ConverterTab.AUDIO -> {
                    PickerCard(
                        title = if (selectedAudioUri == null) "ডিভাইস থেকে অডিও নির্বাচন করুন" else selectedAudioName,
                        subtitle = if (selectedAudioUri == null) "MP3, M4A, AAC বা WAV ফাইল সাপোর্টেড" else "মূল সাইজ: ${MediaConverterEngine.formatReadableSize(selectedAudioSize)}",
                        icon = Icons.Default.AudioFile,
                        accent = AccentAura,
                        buttonLabel = if (selectedAudioUri == null) "অডিও বেছে নিন" else "অন্য অডিও নিন",
                        enabled = !isProcessing,
                        onPick = { audioPicker.launch(arrayOf("audio/*")) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    SectionTitle("টার্গেট ফরম্যাট")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AudioTargetFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = audioFormat == fmt,
                                onClick = { audioFormat = fmt },
                                label = { Text(fmt.label, fontSize = 12.sp) }
                            )
                        }
                    }

                    if (audioFormat == AudioTargetFormat.M4A_AAC) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionTitle("অডিও বিটরেট (সাইজ কমাতে)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                64_000 to "64 kbps (ছোট)",
                                96_000 to "96 kbps",
                                128_000 to "128 kbps"
                            ).forEach { (bps, label) ->
                                FilterChip(
                                    selected = audioBitrate == bps,
                                    onClick = { audioBitrate = bps },
                                    label = { Text(label, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val uri = selectedAudioUri ?: return@Button
                            isProcessing = true
                            progress = 0f
                            errorMessage = null
                            convertResult = null
                            savedSuccess = false
                            scope.launch {
                                try {
                                    convertResult = MediaConverterEngine.convertAndCompressAudio(
                                        context = context,
                                        sourceUri = uri,
                                        targetFormat = audioFormat,
                                        bitrateBps = audioBitrate,
                                        onProgress = { progress = it }
                                    )
                                } catch (e: Exception) {
                                    errorMessage = e.localizedMessage ?: "অডিও কনভার্ট করতে সমস্যা হয়েছে"
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        enabled = selectedAudioUri != null && !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAura),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_audio_btn")
                    ) {
                        Text("অডিও কনভার্ট ও সাইজ কমান", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                ConverterTab.VIDEO -> {
                    PickerCard(
                        title = if (selectedVideoUri == null) "গ্যালারি থেকে ভিডিও নির্বাচন করুন" else selectedVideoName,
                        subtitle = if (selectedVideoUri == null) "ভিডিওর রেজোলিউশন, বিটরেট এবং FPS কমিয়ে সাইজ কমান" else "মূল সাইজ: ${MediaConverterEngine.formatReadableSize(selectedVideoSize)}",
                        icon = Icons.Default.Movie,
                        accent = AccentNeon,
                        buttonLabel = if (selectedVideoUri == null) "ভিডিও বেছে নিন" else "অন্য ভিডিও নিন",
                        enabled = !isProcessing,
                        onPick = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    SectionTitle("FPS নির্বাচন করুন (FPS কমালে সাইজ কমে)")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 24, 30).forEach { fps ->
                            FilterChip(
                                selected = videoTargetFps == fps,
                                onClick = { videoTargetFps = fps },
                                label = { Text("$fps FPS") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    SectionTitle("ভিডিও রেজোলিউশন")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            360 to "360p (ছোট)",
                            480 to "480p (মাঝারি)",
                            720 to "720p (HD)"
                        ).forEach { (dim, label) ->
                            FilterChip(
                                selected = videoMaxShortSide == dim,
                                onClick = { videoMaxShortSide = dim },
                                label = { Text(label, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    SectionTitle("কম্প্রেশন বিটরেট")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            500_000 to "500 kbps",
                            1_000_000 to "1 Mbps",
                            2_000_000 to "2 Mbps"
                        ).forEach { (bps, label) ->
                            FilterChip(
                                selected = videoBitrate == bps,
                                onClick = { videoBitrate = bps },
                                label = { Text(label, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val uri = selectedVideoUri ?: return@Button
                            isProcessing = true
                            progress = 0f
                            errorMessage = null
                            convertResult = null
                            savedSuccess = false
                            scope.launch {
                                try {
                                    convertResult = MediaConverterEngine.compressAndReduceVideoFps(
                                        context = context,
                                        sourceUri = uri,
                                        targetFps = videoTargetFps,
                                        maxShortSidePx = videoMaxShortSide,
                                        targetBitrateBps = videoBitrate,
                                        onProgress = { progress = it }
                                    )
                                } catch (e: Exception) {
                                    errorMessage = e.localizedMessage ?: "ভিডিও প্রসেস করতে সমস্যা হয়েছে"
                                } finally {
                                    isProcessing = false
                                }
                            }
                        },
                        enabled = selectedVideoUri != null && !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentNeon),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_video_btn")
                    ) {
                        Text("ভিডিও সাইজ ও FPS কমান", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isProcessing) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "প্রসেসিং চলছে... অনুগ্রহ করে অপেক্ষা করুন",
                                color = palette.textMain,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                        if (progress > 0f) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentClash.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = AccentClash,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            val result = convertResult
            if (result != null) {
                Spacer(modifier = Modifier.height(14.dp))
                val orig = result.originalBytes.coerceAtLeast(1L)
                val out = result.outputBytes
                val savedPercent = (((orig - out).toDouble() / orig.toDouble()) * 100.0).roundToInt()

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, AccentBlip.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Done",
                                tint = AccentBlip,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "কনভার্শন সম্পন্ন হয়েছে!",
                                color = palette.textMain,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = result.summaryNote,
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("আগের সাইজ", fontSize = 11.sp, color = palette.textMuted)
                                Text(
                                    MediaConverterEngine.formatReadableSize(result.originalBytes),
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain
                                )
                            }
                            Column {
                                Text("নতুন সাইজ", fontSize = 11.sp, color = palette.textMuted)
                                Text(
                                    MediaConverterEngine.formatReadableSize(result.outputBytes),
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlip
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("সাইজ পরিবর্তন", fontSize = 11.sp, color = palette.textMuted)
                                Text(
                                    text = if (savedPercent >= 0) "$savedPercent% কমেছে" else "${-savedPercent}% বেড়েছে",
                                    fontWeight = FontWeight.Bold,
                                    color = if (savedPercent >= 0) AccentBlip else AccentAmber
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { saveConvertedOutput(result) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (savedSuccess) AccentBlip else palette.accent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_converted_media_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Save",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (savedSuccess) "আবার সেভ করুন" else "ডিভাইসে সেভ করুন",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun PickerCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    buttonLabel: String,
    enabled: Boolean,
    onPick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = palette.textMain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        color = palette.textMuted,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPick,
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = buttonLabel,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = buttonLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val palette = LocalBlicoraPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            color = palette.textMain,
            fontSize = 13.sp
        )
    )
    Spacer(modifier = Modifier.height(6.dp))
}

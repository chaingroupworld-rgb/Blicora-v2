package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.BlipContact
import com.example.network.StunClient
import com.example.network.StunDiscoveryResult
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentRipple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class PersonalCallType {
    VOICE,
    VIDEO
}

@Composable
fun PersonalCallOverlay(
    contact: BlipContact,
    callType: PersonalCallType,
    hasCameraPermission: Boolean,
    onEndCall: () -> Unit
) {
    BackHandler {
        onEndCall()
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var stunResult by remember { mutableStateOf<StunDiscoveryResult?>(null) }
    var isProbingStun by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(callType == PersonalCallType.VIDEO) }
    var isCameraEnabled by remember { mutableStateOf(callType == PersonalCallType.VIDEO && hasCameraPermission) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    // Configure real Android AudioManager for 1-on-1 voice/video call
    DisposableEffect(Unit) {
        val previousMode = audioManager?.mode ?: AudioManager.MODE_NORMAL
        val previousSpeaker = audioManager?.isSpeakerphoneOn ?: false
        val previousMute = audioManager?.isMicrophoneMute ?: false

        try {
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            audioManager?.isSpeakerphoneOn = isSpeakerOn
            audioManager?.isMicrophoneMute = false
        } catch (_: Exception) {
        }

        onDispose {
            try {
                audioManager?.isMicrophoneMute = previousMute
                audioManager?.isSpeakerphoneOn = previousSpeaker
                audioManager?.mode = previousMode
            } catch (_: Exception) {
            }
        }
    }

    // Run real RFC 5389 STUN discovery on launch
    LaunchedEffect(Unit) {
        isProbingStun = true
        stunResult = StunClient.discoverMappedEndpoint()
        isProbingStun = false
    }

    // Call elapsed timer once STUN handshake succeeds
    LaunchedEffect(stunResult?.isSuccess) {
        if (stunResult?.isSuccess == true) {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1
            }
        }
    }

    val formattedDuration = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        String.format("%02d:%02d", m, s)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF060B16), Color(0xFF0F172A), Color(0xFF090D16))
                )
            )
            .testTag("personal_call_overlay")
    ) {
        // Live Local CameraX Feed for 1-on-1 Video Calls
        if (callType == PersonalCallType.VIDEO && isCameraEnabled && hasCameraPermission) {
            LocalCameraPreview(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle dark scrim so controls and STUN status stay crisp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xAA060B16),
                                Color(0x22060B16),
                                Color(0xCC060B16)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Live STUN Server Status Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xCC111827),
                border = BorderStroke(
                    1.dp,
                    if (stunResult?.isSuccess == true) AccentBlip.copy(alpha = 0.55f) else AccentRipple.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(
                                        when {
                                            isProbingStun -> AccentNeon
                                            stunResult?.isSuccess == true -> AccentBlip
                                            else -> AccentClash
                                        },
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isProbingStun -> "STUN সার্ভারে সংযোগ হচ্ছে..."
                                    stunResult?.isSuccess == true -> "1-on-1 P2P STUN সংযুক্ত (${stunResult?.rttMs} ms)"
                                    else -> "STUN সংযোগ ব্যর্থ"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    isProbingStun = true
                                    stunResult = StunClient.discoverMappedEndpoint()
                                    isProbingStun = false
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            if (isProbingStun) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = AccentNeon
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Re-probe STUN",
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val res = stunResult
                    if (res != null && res.isSuccess) {
                        Text(
                            text = "Server: ${res.stunServerUri}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "NAT Endpoint: ${res.publicIp}:${res.publicPort}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AccentBlip,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val ice = res.iceCandidateLine ?: "${res.publicIp}:${res.publicPort}"
                                        clipboard.setText(AnnotatedString(ice))
                                        Toast.makeText(context, "ICE Candidate কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy ICE",
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ICE কপি",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF93C5FD),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    } else if (res != null && !isProbingStun) {
                        Text(
                            text = res.errorMessage ?: "STUN সার্ভার থেকে উত্তর পাওয়া যায়নি",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFCA5A5),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            // Center Peer Profile & Call Status
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = contact.avatar,
                    contentDescription = contact.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (callType == PersonalCallType.VIDEO && isCameraEnabled) 84.dp else 118.dp)
                        .clip(CircleShape)
                        .border(3.dp, AccentBlip, CircleShape)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (callType == PersonalCallType.VIDEO) "1-on-1 ভিডিও কল" else "1-on-1 ভয়েস কল"} • ${contact.role}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFCBD5E1)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x991E293B)
                ) {
                    Text(
                        text = if (stunResult?.isSuccess == true) "রিং হচ্ছে / সংযুক্ত • $formattedDuration" else "STUN হ্যান্ডশেক চলছে...",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AccentBlip,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom Call Controls Bar
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xDD111827),
                border = BorderStroke(1.dp, Color(0xFF2B384E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallControlButton(
                        icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        label = if (isMuted) "আনমিউট" else "মিউট",
                        isActive = isMuted,
                        activeColor = AccentClash,
                        onClick = {
                            isMuted = !isMuted
                            try {
                                audioManager?.isMicrophoneMute = isMuted
                            } catch (_: Exception) {
                            }
                        }
                    )

                    CallControlButton(
                        icon = if (isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        label = "স্পিকার",
                        isActive = isSpeakerOn,
                        activeColor = AccentRipple,
                        onClick = {
                            isSpeakerOn = !isSpeakerOn
                            try {
                                audioManager?.isSpeakerphoneOn = isSpeakerOn
                            } catch (_: Exception) {
                            }
                        }
                    )

                    if (callType == PersonalCallType.VIDEO) {
                        CallControlButton(
                            icon = if (isCameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                            label = "ক্যামেরা",
                            isActive = !isCameraEnabled,
                            activeColor = AccentClash,
                            onClick = {
                                if (hasCameraPermission) {
                                    isCameraEnabled = !isCameraEnabled
                                } else {
                                    Toast.makeText(context, "ক্যামেরা পারমিশন প্রয়োজন", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )

                        CallControlButton(
                            icon = Icons.Filled.Cameraswitch,
                            label = "ফ্লিপ",
                            isActive = false,
                            activeColor = AccentNeon,
                            onClick = {
                                if (isCameraEnabled) {
                                    useFrontCamera = !useFrontCamera
                                }
                            }
                        )
                    }

                    // End Call Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = AccentClash,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable(onClick = onEndCall)
                                .testTag("call_end_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CallEnd,
                                    contentDescription = "End Call",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "শেষ করুন",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFCA5A5),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (isActive) activeColor else Color(0xFF1E293B),
            modifier = Modifier
                .size(50.dp)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFCBD5E1),
                fontSize = 10.sp
            )
        )
    }
}

@Composable
private fun LocalCameraPreview(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(useFrontCamera, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null

        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                boundProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            try {
                boundProvider?.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

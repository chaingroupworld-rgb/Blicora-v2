package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.AccentClash
import com.example.ui.theme.LocalBlicoraPalette
import kotlinx.coroutines.delay

data class ExternalAiPlatform(
    val id: String,
    val name: String,
    val url: String,
    val icon: ImageVector,
    val monogram: String,
    val startColorHex: Long,
    val endColorHex: Long
)

private val aiPlatformsList = listOf(
    ExternalAiPlatform(
        id = "chatgpt",
        name = "ChatGPT",
        url = "https://chatgpt.com",
        icon = Icons.Default.SmartToy,
        monogram = "GPT",
        startColorHex = 0xFF10A37F,
        endColorHex = 0xFF059669
    ),
    ExternalAiPlatform(
        id = "gemini",
        name = "Google Gemini",
        url = "https://gemini.google.com",
        icon = Icons.Default.AutoAwesome,
        monogram = "GM",
        startColorHex = 0xFF2563EB,
        endColorHex = 0xFF7C3AED
    ),
    ExternalAiPlatform(
        id = "claude",
        name = "Claude",
        url = "https://claude.com",
        icon = Icons.Default.Psychology,
        monogram = "CL",
        startColorHex = 0xFFD97757,
        endColorHex = 0xFFB45309
    ),
    ExternalAiPlatform(
        id = "copilot",
        name = "Microsoft Copilot",
        url = "https://copilot.com",
        icon = Icons.Default.Bolt,
        monogram = "CP",
        startColorHex = 0xFF0EA5E9,
        endColorHex = 0xFF2563EB
    ),
    ExternalAiPlatform(
        id = "perplexity",
        name = "Perplexity AI",
        url = "https://www.perplexity.ai",
        icon = Icons.Default.Explore,
        monogram = "PX",
        startColorHex = 0xFF0F766E,
        endColorHex = 0xFF14B8A6
    ),
    ExternalAiPlatform(
        id = "deepseek",
        name = "DeepSeek",
        url = "https://chat.deepseek.com",
        icon = Icons.Default.RocketLaunch,
        monogram = "DS",
        startColorHex = 0xFF4F46E5,
        endColorHex = 0xFF2563EB
    ),
    ExternalAiPlatform(
        id = "grok",
        name = "Grok",
        url = "https://grok.com",
        icon = Icons.Default.Forum,
        monogram = "GK",
        startColorHex = 0xFF1E293B,
        endColorHex = 0xFF475569
    ),
    ExternalAiPlatform(
        id = "meta_ai",
        name = "Meta AI",
        url = "https://ai.meta.com",
        icon = Icons.Default.Hub,
        monogram = "MT",
        startColorHex = 0xFF0284C7,
        endColorHex = 0xFF6366F1
    ),
    ExternalAiPlatform(
        id = "midjourney",
        name = "Midjourney",
        url = "https://www.midjourney.com",
        icon = Icons.Default.Palette,
        monogram = "MJ",
        startColorHex = 0xFF7C3AED,
        endColorHex = 0xFFEC4899
    ),
    ExternalAiPlatform(
        id = "github_copilot",
        name = "GitHub Copilot",
        url = "https://github.com/features/copilot",
        icon = Icons.Default.Code,
        monogram = "GH",
        startColorHex = 0xFF0F172A,
        endColorHex = 0xFF334155
    )
)

@Composable
fun AiHubScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedAi by remember { mutableStateOf<ExternalAiPlatform?>(null) }

    if (selectedAi != null) {
        AiMobileWebViewScreen(
            ai = selectedAi!!,
            onBack = { selectedAi = null },
            modifier = modifier
        )
    } else {
        AiDirectoryGridScreen(
            onBack = onBack,
            onSelectAi = { selectedAi = it },
            modifier = modifier
        )
    }
}

@Composable
private fun AiDirectoryGridScreen(
    onBack: () -> Unit,
    onSelectAi: (ExternalAiPlatform) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val palette = LocalBlicoraPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("ai_hub_grid_screen")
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
                        .testTag("ai_hub_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Tools",
                        tint = palette.textMain,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI প্ল্যাটফর্মসমূহ",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "যেকোনো AI-তে ক্লিক করে মোবাইল অ্যাপের মতো ব্যবহার করুন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2-Column Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(aiPlatformsList, key = { it.id }) { ai ->
                AiPlatformLogoCard(
                    ai = ai,
                    onClick = { onSelectAi(ai) }
                )
            }
        }
    }
}

@Composable
private fun AiPlatformLogoCard(
    ai: ExternalAiPlatform,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clickable(onClick = onClick)
            .testTag("ai_platform_${ai.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(ai.startColorHex), Color(ai.endColorHex))
                        ),
                        RoundedCornerShape(13.dp)
                    )
            ) {
                Icon(
                    imageVector = ai.icon,
                    contentDescription = ai.name,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ai.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private class WebViewMediaUsageBridge(
    private val onStateChanged: (micActive: Boolean, camActive: Boolean) -> Unit
) {
    @JavascriptInterface
    fun onMediaState(micActive: Boolean, camActive: Boolean) {
        onStateChanged(micActive, camActive)
    }
}

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
private fun AiMobileWebViewScreen(
    ai: ExternalAiPlatform,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current

    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Hardware indicator states (shown in header right area when active)
    var jsMicActive by remember { mutableStateOf(false) }
    var jsCameraActive by remember { mutableStateOf(false) }
    var grantedMicActive by remember { mutableStateOf(false) }
    var grantedCameraActive by remember { mutableStateOf(false) }
    var osAudioRecordingActive by remember { mutableStateOf(false) }

    // WebView separate explicit consent dialog state
    var pendingWebPermissionRequest by remember { mutableStateOf<PermissionRequest?>(null) }
    var awaitingOsPermissionForWebRequest by remember { mutableStateOf<PermissionRequest?>(null) }

    // File chooser callback
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        pendingFileCallback?.onReceiveValue(uris.toTypedArray())
        pendingFileCallback = null
    }

    val osPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val req = awaitingOsPermissionForWebRequest
        awaitingOsPermissionForWebRequest = null
        if (req != null) {
            val allowedResources = mutableListOf<String>()
            val wantsAudio = req.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
            val wantsVideo = req.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)

            val hasAudio = results[Manifest.permission.RECORD_AUDIO] == true ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            val hasCam = results[Manifest.permission.CAMERA] == true ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

            if (wantsAudio && hasAudio) {
                allowedResources.add(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                grantedMicActive = true
            }
            if (wantsVideo && hasCam) {
                allowedResources.add(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                grantedCameraActive = true
            }

            if (allowedResources.isNotEmpty()) {
                try {
                    req.grant(allowedResources.toTypedArray())
                } catch (_: Exception) {
                    req.deny()
                }
            } else {
                try {
                    req.deny()
                } catch (_: Exception) {
                }
                Toast.makeText(context, "পারমিশন না দেওয়ায় অনুরোধ বাতিল হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Poll Android AudioManager active recording configurations on API 24+ to catch silent mic captures too
    LaunchedEffect(Unit) {
        while (true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                osAudioRecordingActive = try {
                    (audioManager?.activeRecordingConfigurations?.isNotEmpty()) == true
                } catch (_: Exception) {
                    false
                }
            }
            delay(900)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            try {
                pendingWebPermissionRequest?.deny()
            } catch (_: Exception) {
            }
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    val isMicVisible = jsMicActive || grantedMicActive || osAudioRecordingActive
    val isCamVisible = jsCameraActive || grantedCameraActive

    val hardwareStatusText = remember(isMicVisible, isCamVisible) {
        when {
            isMicVisible && isCamVisible -> "ক্যামেরা ও মাইক ব্যবহার হচ্ছে"
            isCamVisible -> "ক্যামেরা ব্যবহার হচ্ছে"
            isMicVisible -> "মাইক ব্যবহার হচ্ছে"
            else -> ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .testTag("ai_webview_screen")
    ) {
        // Compact 35%-Smaller Header with Live Hardware Indicator in Right Blank Area
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            .testTag("ai_webview_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to AI List",
                            tint = palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(ai.startColorHex), Color(ai.endColorHex))
                                ),
                                RoundedCornerShape(6.dp)
                            )
                    ) {
                        Icon(
                            imageVector = ai.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = ai.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (hardwareStatusText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AccentClash.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("ai_hardware_usage_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCamVisible) Icons.Default.Videocam else Icons.Default.Mic,
                                    contentDescription = hardwareStatusText,
                                    tint = AccentClash,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = hardwareStatusText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AccentClash,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload",
                            tint = palette.textMuted,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (isLoading && loadProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        color = Color(ai.startColorHex),
                        trackColor = palette.border,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }
            }
        }

        // Mobile WebView with Camera, Mic, Device Photo/File Upload, and Live JS Usage Bridge
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                        mediaPlaybackRequiresUserGesture = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        allowFileAccess = false
                        allowContentAccess = true
                        val defaultUa = userAgentString ?: ""
                        userAgentString = defaultUa.replace("; wv)", ")").replace(" wv ", " ")
                    }

                    addJavascriptInterface(
                        WebViewMediaUsageBridge { mic, cam ->
                            post {
                                jsMicActive = mic
                                jsCameraActive = cam
                            }
                        },
                        "BlicoraMediaMonitor"
                    )

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            isLoading = newProgress < 100
                        }

                        override fun onPermissionRequest(request: PermissionRequest?) {
                            if (request == null) return
                            val resources = request.resources ?: emptyArray()
                            val needsMicOrCam = resources.any {
                                it == PermissionRequest.RESOURCE_AUDIO_CAPTURE ||
                                    it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
                            }
                            if (needsMicOrCam) {
                                // ALWAYS ask user separately in WebView before granting
                                post {
                                    pendingWebPermissionRequest = request
                                }
                            } else {
                                request.grant(resources)
                            }
                        }

                        override fun onPermissionRequestCanceled(request: PermissionRequest?) {
                            post {
                                if (pendingWebPermissionRequest == request) {
                                    pendingWebPermissionRequest = null
                                }
                            }
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallback: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?
                        ): Boolean {
                            pendingFileCallback?.onReceiveValue(null)
                            pendingFileCallback = filePathCallback
                            val acceptTypes = fileChooserParams?.acceptTypes
                                ?.filter { it.isNotBlank() }
                                ?.toTypedArray()
                            val mimeArray = if (acceptTypes != null && acceptTypes.isNotEmpty()) {
                                acceptTypes
                            } else {
                                arrayOf("image/*", "application/pdf", "*/*")
                            }
                            return try {
                                fileChooserLauncher.launch(mimeArray)
                                true
                            } catch (_: Exception) {
                                pendingFileCallback = null
                                false
                            }
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                            jsMicActive = false
                            jsCameraActive = false
                            grantedMicActive = false
                            grantedCameraActive = false
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                            view?.evaluateJavascript(
                                """
                                (function() {
                                    if (window.__blicoraMediaHooked) return;
                                    window.__blicoraMediaHooked = true;
                                    var activeMicTracks = 0;
                                    var activeCamTracks = 0;
                                    var activeSpeech = false;
                                    function notify() {
                                        try {
                                            BlicoraMediaMonitor.onMediaState(
                                                activeMicTracks > 0 || activeSpeech,
                                                activeCamTracks > 0
                                            );
                                        } catch (e) {}
                                    }
                                    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
                                        var origGUM = navigator.mediaDevices.getUserMedia.bind(navigator.mediaDevices);
                                        navigator.mediaDevices.getUserMedia = function(constraints) {
                                            return origGUM(constraints).then(function(stream) {
                                                stream.getAudioTracks().forEach(function(t) {
                                                    activeMicTracks++;
                                                    notify();
                                                    var dec = function() {
                                                        activeMicTracks = Math.max(0, activeMicTracks - 1);
                                                        notify();
                                                    };
                                                    t.addEventListener('ended', dec, { once: true });
                                                    var origStop = t.stop.bind(t);
                                                    t.stop = function() { dec(); return origStop(); };
                                                });
                                                stream.getVideoTracks().forEach(function(t) {
                                                    activeCamTracks++;
                                                    notify();
                                                    var dec = function() {
                                                        activeCamTracks = Math.max(0, activeCamTracks - 1);
                                                        notify();
                                                    };
                                                    t.addEventListener('ended', dec, { once: true });
                                                    var origStop = t.stop.bind(t);
                                                    t.stop = function() { dec(); return origStop(); };
                                                });
                                                return stream;
                                            });
                                        };
                                    }
                                    var SR = window.SpeechRecognition || window.webkitSpeechRecognition;
                                    if (SR) {
                                        var origStart = SR.prototype.start;
                                        SR.prototype.start = function() {
                                            activeSpeech = true;
                                            notify();
                                            this.addEventListener('end', function() {
                                                activeSpeech = false;
                                                notify();
                                            }, { once: true });
                                            return origStart.apply(this, arguments);
                                        };
                                    }
                                })();
                                """.trimIndent(),
                                null
                            )
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val scheme = request?.url?.scheme?.lowercase()
                            return scheme != "https" && scheme != "http"
                        }
                    }

                    loadUrl(ai.url)
                    webViewRef = this
                }
            },
            update = { wv ->
                webViewRef = wv
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ai_webview_container")
        )
    }

    // Separate Mandatory In-App WebView Permission Confirmation Dialog
    val activeWebReq = pendingWebPermissionRequest
    if (activeWebReq != null) {
        val wantsMic = activeWebReq.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
        val wantsCam = activeWebReq.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
        val permTitle = when {
            wantsMic && wantsCam -> "${ai.name} ক্যামেরা ও মাইক ব্যবহার করতে চায়"
            wantsCam -> "${ai.name} আপনার ক্যামেরা ব্যবহার করতে চায়"
            else -> "${ai.name} আপনার মাইক্রোফোন ব্যবহার করতে চায়"
        }

        AlertDialog(
            onDismissRequest = {
                try {
                    activeWebReq.deny()
                } catch (_: Exception) {
                }
                pendingWebPermissionRequest = null
            },
            containerColor = palette.surface,
            title = {
                Text(
                    text = permTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
            },
            text = {
                Text(
                    text = "অ্যাপস পারমিশন থাকলেও WebView-তে নিরাপদ ব্যবহারের জন্য আপনার আলাদা অনুমতি প্রয়োজন। আপনি কি অনুমতি দিতে চান?",
                    style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingWebPermissionRequest = null
                        val missingOs = mutableListOf<String>()
                        if (wantsMic && ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            missingOs.add(Manifest.permission.RECORD_AUDIO)
                        }
                        if (wantsCam && ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            missingOs.add(Manifest.permission.CAMERA)
                        }

                        if (missingOs.isNotEmpty()) {
                            awaitingOsPermissionForWebRequest = activeWebReq
                            osPermissionLauncher.launch(missingOs.toTypedArray())
                        } else {
                            val toGrant = activeWebReq.resources.filter {
                                it == PermissionRequest.RESOURCE_AUDIO_CAPTURE ||
                                    it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
                            }
                            if (wantsMic) grantedMicActive = true
                            if (wantsCam) grantedCameraActive = true
                            try {
                                activeWebReq.grant(toGrant.toTypedArray())
                            } catch (_: Exception) {
                                activeWebReq.deny()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(ai.startColorHex),
                        contentColor = Color.White
                    )
                ) {
                    Text("অনুমতি দিন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        try {
                            activeWebReq.deny()
                        } catch (_: Exception) {
                        }
                        pendingWebPermissionRequest = null
                    }
                ) {
                    Text("বাতিল", color = palette.textMain)
                }
            }
        )
    }
}

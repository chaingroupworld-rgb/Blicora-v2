package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.LocalBlicoraPalette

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
        // Header matching ToolsScreen style
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_hub_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Tools",
                        tint = palette.textMain
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "AI প্ল্যাটফর্মসমূহ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "যেকোনো AI-তে ক্লিক করে মোবাইল অ্যাপের মতো ব্যবহার করুন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        // 2-Column Grid matching Tools / Menu style: Logo on top, Name below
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
            .height(118.dp)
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
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Top: Brand Logo Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(ai.startColorHex), Color(ai.endColorHex))
                        ),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = ai.icon,
                    contentDescription = ai.name,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom: AI Name
            Text(
                text = ai.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                    fontSize = 13.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun AiMobileWebViewScreen(
    ai: ExternalAiPlatform,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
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
        // Top Header: Back Button + Selected AI Name + Refresh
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
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_webview_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to AI List",
                            tint = palette.textMain
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(ai.startColorHex), Color(ai.endColorHex))
                                ),
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = ai.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = ai.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 16.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload",
                            tint = palette.textMuted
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
                            .height(2.5.dp)
                    )
                }
            }
        }

        // Full-Screen Mobile-Responsive WebView below Header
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
                        allowContentAccess = false
                        // Clean mobile Chrome user-agent without "wv" flag so mobile web UI renders natively like an app
                        val defaultUa = userAgentString ?: ""
                        userAgentString = defaultUa.replace("; wv)", ")").replace(" wv ", " ")
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            isLoading = newProgress < 100
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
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
}

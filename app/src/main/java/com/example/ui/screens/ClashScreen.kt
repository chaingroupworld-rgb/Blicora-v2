package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.BlicoraData
import com.example.ui.components.PolyTopBar
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random

data class Obstacle(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val speed: Float
)

@Composable
fun ClashScreen(
    viewModel: PolyViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val palette = LocalBlicoraPalette.current
    val cyberBest by viewModel.cyberDodgeHighScore.collectAsStateWithLifecycle()
    val reflexBest by viewModel.reflexBlitzHighScore.collectAsStateWithLifecycle()
    val quizBest by viewModel.techQuizHighScore.collectAsStateWithLifecycle()

    var selectedGame by remember { mutableStateOf("tech_quiz") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        if (onBack != null) {
            PolyTopBar(
                title = "গেমস এরিনা (Games)",
                subtitle = "টেক কুইজ, সাইবার ডজ ও রিফ্লেক্স চ্যালেঞ্জ",
                onBack = onBack
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
                .padding(bottom = if (onBack != null) 20.dp else 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // Arena Header Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF1D4ED8))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLASH CAMPUS ARENA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "টেক কুইজ ও আর্কেড চ্যালেঞ্জ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Best Score",
                                tint = AccentAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "সেরা: ${maxOf(cyberBest, reflexBest, quizBest * 10)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // 3 Playable Mode Selector Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArenaModeChip(
                title = "টেক কুইজ",
                bestLabel = "সেরা: $quizBest/${BlicoraData.techQuizQuestions.size}",
                icon = Icons.Default.Quiz,
                accentColor = AccentAura,
                isSelected = selectedGame == "tech_quiz",
                testTag = "clash_mode_quiz",
                modifier = Modifier.weight(1f),
                onClick = { selectedGame = "tech_quiz" }
            )
            ArenaModeChip(
                title = "সাইবার ডজ",
                bestLabel = "সেরা: $cyberBest",
                icon = Icons.Default.SportsEsports,
                accentColor = AccentClash,
                isSelected = selectedGame == "cyber_dodge",
                testTag = "clash_mode_dodge",
                modifier = Modifier.weight(1f),
                onClick = { selectedGame = "cyber_dodge" }
            )
            ArenaModeChip(
                title = "রিফ্লেক্স",
                bestLabel = "সেরা: $reflexBest",
                icon = Icons.Default.Bolt,
                accentColor = AccentBlip,
                isSelected = selectedGame == "reflex_blitz",
                testTag = "clash_mode_reflex",
                modifier = Modifier.weight(1f),
                onClick = { selectedGame = "reflex_blitz" }
            )
        }

        // Active Playable Game Stage
        when (selectedGame) {
            "tech_quiz" -> BtebTechQuizArena(
                bestScore = quizBest,
                onScoreFinished = { viewModel.recordTechQuizScore(it) }
            )
            "cyber_dodge" -> CyberDodgeArcade(
                bestScore = cyberBest,
                onGameOverScore = { viewModel.recordCyberDodgeScore(it) }
            )
            "reflex_blitz" -> ReflexBlitzArena(
                bestScore = reflexBest,
                onGameOverScore = { viewModel.recordReflexBlitzScore(it) }
            )
        }
        }
    }
}

@Composable
private fun ArenaModeChip(
    title: String,
    bestLabel: String,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.14f) else palette.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else palette.border
        ),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) accentColor else palette.textMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) accentColor else palette.textMain,
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
            Text(
                text = bestLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textMuted,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

// ==========================================
// GAME 1: BTEB TECHNICAL QUIZ DUEL
// ==========================================
@Composable
private fun BtebTechQuizArena(
    bestScore: Int,
    onScoreFinished: (Int) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val questions = remember { BlicoraData.techQuizQuestions }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isFinished) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Quiz Complete",
                        tint = AccentAmber,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "কুইজ সম্পন্ন হয়েছে!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "আপনার স্কোর: $score / ${questions.size} • সেরা স্কোর: ${maxOf(score, bestScore)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AccentAura,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            currentIndex = 0
                            selectedOption = null
                            score = 0
                            isFinished = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAura)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("আবার খেলুন")
                    }
                }
            } else {
                val q = questions[currentIndex]

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentAura.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${q.department} • প্রশ্ন ${currentIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentAura,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "স্কোর: $score",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = AccentBlip,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = q.questionBn,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        lineHeight = 24.sp
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                q.options.forEachIndexed { idx, optionText ->
                    val isAnswered = selectedOption != null
                    val isCorrect = idx == q.correctIndex
                    val isPicked = idx == selectedOption

                    val bgColor = when {
                        !isAnswered -> palette.background
                        isCorrect -> AccentBlip.copy(alpha = 0.16f)
                        isPicked && !isCorrect -> AccentClash.copy(alpha = 0.16f)
                        else -> palette.background
                    }
                    val borderColor = when {
                        !isAnswered -> palette.border
                        isCorrect -> AccentBlip
                        isPicked && !isCorrect -> AccentClash
                        else -> palette.border
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(1.2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(enabled = !isAnswered) {
                                selectedOption = idx
                                if (idx == q.correctIndex) {
                                    score += 1
                                }
                            }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = palette.textMain,
                                    fontWeight = if (isPicked || (isAnswered && isCorrect)) FontWeight.Bold else FontWeight.Medium
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (isAnswered && isCorrect) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = AccentBlip,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentRipple.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, AccentRipple.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ব্যাখ্যা: ${q.explanationBn}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textMain,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex += 1
                                selectedOption = null
                            } else {
                                isFinished = true
                                onScoreFinished(score)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (currentIndex + 1 < questions.size) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// GAME 2: CYBER DODGE ARCADE
// ==========================================
@Composable
fun CyberDodgeArcade(
    bestScore: Int,
    onGameOverScore: (Int) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var isPlaying by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }
    var playerXRatio by remember { mutableFloatStateOf(0.5f) }
    val obstacles = remember { mutableStateListOf<Obstacle>() }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        obstacles.clear()
        score = 0
        isGameOver = false
        var ticks = 0

        while (isPlaying) {
            delay(16L)
            ticks++
            if (ticks % 22 == 0) {
                obstacles.add(
                    Obstacle(
                        x = Random.nextFloat().coerceIn(0.08f, 0.84f),
                        y = -0.08f,
                        width = 0.12f,
                        height = 0.08f,
                        speed = 0.012f + (score * 0.00004f).coerceAtMost(0.015f)
                    )
                )
            }

            val updated = mutableListOf<Obstacle>()
            var hit = false
            for (ob in obstacles) {
                val nextY = ob.y + ob.speed
                val playerLeft = playerXRatio - 0.07f
                val playerRight = playerXRatio + 0.07f
                val playerTop = 0.84f
                val playerBottom = 0.92f

                val obLeft = ob.x
                val obRight = ob.x + ob.width
                val obTop = nextY
                val obBottom = nextY + ob.height

                if (playerRight > obLeft && playerLeft < obRight && playerBottom > obTop && playerTop < obBottom) {
                    hit = true
                }
                if (nextY < 1.05f) {
                    updated.add(ob.copy(y = nextY))
                } else {
                    score += 10
                }
            }

            obstacles.clear()
            obstacles.addAll(updated)

            if (hit) {
                isPlaying = false
                isGameOver = true
                onGameOverScore(score)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CYBER DODGE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Text(
                    text = "স্কোর: $score  |  সেরা: ${maxOf(score, bestScore)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = AccentClash,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF090D16))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val delta = dragAmount.x / size.width.toFloat().coerceAtLeast(1f)
                            playerXRatio = (playerXRatio + delta).coerceIn(0.08f, 0.92f)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle arena grid
                    val step = size.width / 8f
                    for (i in 1..7) {
                        drawLine(
                            color = Color(0xFF1E293B),
                            start = Offset(step * i, 0f),
                            end = Offset(step * i, size.height),
                            strokeWidth = 1f
                        )
                    }

                    // Obstacles
                    obstacles.forEach { ob ->
                        drawRoundRect(
                            color = AccentClash,
                            topLeft = Offset(ob.x * size.width, ob.y * size.height),
                            size = Size(ob.width * size.width, ob.height * size.height),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }

                    // Player Shield
                    val pWidth = size.width * 0.14f
                    val pHeight = size.height * 0.08f
                    drawRoundRect(
                        color = AccentNeon,
                        topLeft = Offset(playerXRatio * size.width - pWidth / 2f, size.height * 0.84f),
                        size = Size(pWidth, pHeight),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }

                if (!isPlaying) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xDD0F172A),
                        border = BorderStroke(1.dp, AccentNeon.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isGameOver) "গেম ওভার! স্কোর: $score" else "ডানে-বামে স্লাইড করে এড়িয়ে চলুন",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    playerXRatio = 0.5f
                                    isPlaying = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentClash),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("cyber_dodge_start_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isGameOver) "আবার খেলুন" else "খেলা শুরু করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// GAME 3: REFLEX BLITZ 20s SPEED GRID
// ==========================================
@Composable
private fun ReflexBlitzArena(
    bestScore: Int,
    onGameOverScore: (Int) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var isRunning by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var activeCell by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        score = 0
        timeLeft = 20
        finished = false
        activeCell = Random.nextInt(9)

        while (timeLeft > 0 && isRunning) {
            delay(1000L)
            timeLeft -= 1
        }
        isRunning = false
        activeCell = -1
        finished = true
        onGameOverScore(score)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REFLEX BLITZ",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Text(
                    text = "সময়: ${timeLeft}s  |  স্কোর: $score",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = AccentBlip,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3x3 Neon Tap Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0..2) {
                            val idx = row * 3 + col
                            val isLit = isRunning && activeCell == idx
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isLit) AccentBlip else palette.background,
                                border = BorderStroke(
                                    width = if (isLit) 2.dp else 1.dp,
                                    color = if (isLit) AccentBlip else palette.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.3f)
                                    .clickable(enabled = isRunning) {
                                        if (idx == activeCell) {
                                            score += 10
                                            var next = Random.nextInt(9)
                                            if (next == activeCell) next = (next + 1) % 9
                                            activeCell = next
                                        }
                                    }
                                    .testTag("reflex_cell_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isLit) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "Tap target",
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!isRunning) {
                Button(
                    onClick = { isRunning = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlip),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reflex_start_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (finished) "আবার খেলুন (সেরা: ${maxOf(score, bestScore)})" else "২০ সেকেন্ডের চ্যালেঞ্জ শুরু করুন",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

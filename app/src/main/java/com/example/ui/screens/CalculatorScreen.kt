package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import java.math.BigDecimal
import java.math.RoundingMode

private data class CalcHistoryItem(
    val expression: String,
    val result: String
)

@Composable
fun CalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val palette = LocalBlicoraPalette.current

    var expression by remember { mutableStateOf("") }
    var lastEvaluatedExpr by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<CalcHistoryItem>() }

    val livePreview = remember(expression) {
        if (expression.isBlank()) ""
        else evaluateMathExpression(expression) ?: ""
    }

    fun appendToken(token: String) {
        errorText = null
        val ops = setOf("+", "-", "×", "÷", "%")
        if (token in ops) {
            if (expression.isEmpty()) {
                if (token == "-") expression = "-"
                return
            }
            val lastChar = expression.last().toString()
            if (lastChar in ops) {
                expression = expression.dropLast(1) + token
                return
            }
        }
        if (token == ".") {
            // Prevent two dots in the current number segment
            val segment = expression.takeLastWhile { it.isDigit() || it == '.' }
            if (segment.contains(".")) return
            if (segment.isEmpty()) {
                expression += "0."
                return
            }
        }
        expression += token
    }

    fun toggleParenthesis() {
        errorText = null
        val openCount = expression.count { it == '(' }
        val closeCount = expression.count { it == ')' }
        val last = expression.lastOrNull()
        if (openCount > closeCount && last != null && (last.isDigit() || last == ')')) {
            expression += ")"
        } else {
            if (last != null && (last.isDigit() || last == ')')) {
                expression += "×("
            } else {
                expression += "("
            }
        }
    }

    fun handleEquals() {
        if (expression.isBlank()) return
        val res = evaluateMathExpression(expression)
        if (res == null) {
            errorText = "ভুল হিসাব বা ০ দ্বারা ভাগ"
        } else {
            history.add(0, CalcHistoryItem(expression, res))
            lastEvaluatedExpr = "$expression ="
            expression = res
            errorText = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("calculator_screen")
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
                        .testTag("calculator_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textMain,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "সাধারণ ক্যালকুলেটর",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showHistory = !showHistory },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("calculator_history_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "হিসাবের ইতিহাস",
                        tint = if (showHistory) palette.accent else palette.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (showHistory) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "পূর্ববর্তী হিসাব (${history.size})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    if (history.isNotEmpty()) {
                        Text(
                            text = "সব মুছুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = AccentClash,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .clickable { history.clear() }
                                .padding(8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "এখনো কোনো হিসাব সংরক্ষিত নেই",
                            color = palette.textMuted
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history) { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expression = item.result
                                        lastEvaluatedExpr = "${item.expression} ="
                                        showHistory = false
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = item.expression,
                                        color = palette.textMuted,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        color = palette.textMain,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Display Panel
            Surface(
                color = palette.surface,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    if (lastEvaluatedExpr.isNotBlank()) {
                        Text(
                            text = lastEvaluatedExpr,
                            color = palette.textMuted,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = expression.ifEmpty { "0" },
                            color = palette.textMain,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val previewDisplay = errorText ?: if (livePreview.isNotBlank() && livePreview != expression) "= $livePreview" else ""
                    Text(
                        text = previewDisplay,
                        color = if (errorText != null) AccentClash else palette.accent,
                        fontSize = if (errorText != null) 15.sp else 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Keypad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rows = listOf(
                    listOf("AC", "( )", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "⌫", "=")
                )

                rows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isEquals = key == "="
                            val isClear = key == "AC"
                            val isOp = key in listOf("÷", "×", "-", "+", "%", "( )")
                            val bg = when {
                                isEquals -> AccentRipple
                                isClear -> AccentClash.copy(alpha = 0.14f)
                                isOp -> palette.accent.copy(alpha = 0.14f)
                                else -> palette.surface
                            }
                            val fg = when {
                                isEquals -> Color.White
                                isClear -> AccentClash
                                isOp -> palette.accent
                                else -> palette.textMain
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                border = if (!isEquals) BorderStroke(1.dp, palette.border) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clickable {
                                        when (key) {
                                            "AC" -> {
                                                expression = ""
                                                lastEvaluatedExpr = ""
                                                errorText = null
                                            }
                                            "⌫" -> {
                                                errorText = null
                                                if (expression.isNotEmpty()) {
                                                    expression = expression.dropLast(1)
                                                }
                                            }
                                            "( )" -> toggleParenthesis()
                                            "=" -> handleEquals()
                                            else -> appendToken(key)
                                        }
                                    }
                                    .testTag("calc_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "⌫") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Backspace",
                                            tint = AccentAmber,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            color = fg,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun evaluateMathExpression(raw: String): String? {
    val sanitized = raw
        .replace("×", "*")
        .replace("÷", "/")
        .replace(" ", "")
    if (sanitized.isEmpty()) return null

    return try {
        val parser = object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                pos++
                ch = if (pos < sanitized.length) sanitized[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < sanitized.length) throw IllegalArgumentException("Unexpected")
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    x = when {
                        eat('+'.code) -> x + parseTerm()
                        eat('-'.code) -> x - parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    x = when {
                        eat('*'.code) -> x * parseFactor()
                        eat('/'.code) -> {
                            val d = parseFactor()
                            if (d == 0.0) throw ArithmeticException("Divide by zero")
                            x / d
                        }
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    if (!eat(')'.code)) throw IllegalArgumentException("Missing )")
                } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = sanitized.substring(startPos, pos).toDouble()
                } else {
                    throw IllegalArgumentException("Unexpected char")
                }

                while (eat('%'.code)) {
                    x /= 100.0
                }
                return x
            }
        }

        val value = parser.parse()
        if (value.isNaN() || value.isInfinite()) return null
        val bd = BigDecimal.valueOf(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
        bd.toPlainString()
    } catch (_: Exception) {
        null
    }
}

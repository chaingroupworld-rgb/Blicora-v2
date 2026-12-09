package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

data class RichTextSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val fontSizeSp: Float = 0f // 0f = default (15sp), or explicit 5f..40f
) {
    fun hasAnyStyle(): Boolean {
        return bold || italic || underline || strikethrough || fontSizeSp >= 5f
    }

    fun sameStyle(other: RichTextSpan): Boolean {
        return bold == other.bold &&
            italic == other.italic &&
            underline == other.underline &&
            strikethrough == other.strikethrough &&
            kotlin.math.abs(fontSizeSp - other.fontSizeSp) < 0.1f
    }
}

data class RichStyleState(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val fontSizeSp: Float = 0f // 0f = default (15sp), or explicit 5f..40f
) {
    fun hasAnyStyle(): Boolean {
        return bold || italic || underline || strikethrough || fontSizeSp >= 5f
    }
}

enum class RichFormatAction {
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKETHROUGH,
    LARGE_SIZE,
    DEFAULT_SIZE
}

object RichTextNoteHelper {

    const val DEFAULT_NOTE_FONT_SP = 15f
    const val MIN_NOTE_FONT_SP = 5f
    const val MAX_NOTE_FONT_SP = 40f

    fun parseSpans(json: String): List<RichTextSpan> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            val result = mutableListOf<RichTextSpan>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val start = obj.optInt("s", 0)
                val end = obj.optInt("e", 0)
                if (end > start) {
                    val fsp = if (obj.has("fsp")) {
                        obj.optDouble("fsp", 0.0).toFloat().coerceIn(MIN_NOTE_FONT_SP, MAX_NOTE_FONT_SP)
                    } else if (obj.has("sz")) {
                        val scale = obj.optDouble("sz", 1.0).toFloat()
                        if (kotlin.math.abs(scale - 1.0f) >= 0.05f) {
                            (DEFAULT_NOTE_FONT_SP * scale).coerceIn(MIN_NOTE_FONT_SP, MAX_NOTE_FONT_SP)
                        } else 0f
                    } else 0f

                    result.add(
                        RichTextSpan(
                            start = start,
                            end = end,
                            bold = obj.optBoolean("b", false),
                            italic = obj.optBoolean("i", false),
                            underline = obj.optBoolean("u", false),
                            strikethrough = obj.optBoolean("k", false),
                            fontSizeSp = fsp
                        )
                    )
                }
            }
            normalizeSpans(result, Int.MAX_VALUE)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeSpans(spans: List<RichTextSpan>): String {
        val cleaned = normalizeSpans(spans, Int.MAX_VALUE)
        if (cleaned.isEmpty()) return ""
        val array = JSONArray()
        cleaned.forEach { span ->
            val obj = JSONObject().apply {
                put("s", span.start)
                put("e", span.end)
                if (span.bold) put("b", true)
                if (span.italic) put("i", true)
                if (span.underline) put("u", true)
                if (span.strikethrough) put("k", true)
                if (span.fontSizeSp >= MIN_NOTE_FONT_SP) {
                    put("fsp", span.fontSizeSp.toDouble())
                }
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun buildRichAnnotatedString(
        text: String,
        spans: List<RichTextSpan>,
        baseFontSizeSp: Float = DEFAULT_NOTE_FONT_SP
    ): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            val len = text.length
            spans.forEach { span ->
                val s = span.start.coerceIn(0, len)
                val e = span.end.coerceIn(0, len)
                if (e > s && span.hasAnyStyle()) {
                    val decorations = mutableListOf<TextDecoration>()
                    if (span.underline) decorations.add(TextDecoration.Underline)
                    if (span.strikethrough) decorations.add(TextDecoration.LineThrough)
                    val combinedDecoration = when (decorations.size) {
                        0 -> null
                        1 -> decorations.first()
                        else -> TextDecoration.combine(decorations)
                    }
                    val fontSizeUnit = if (span.fontSizeSp >= MIN_NOTE_FONT_SP) {
                        val ratio = span.fontSizeSp / DEFAULT_NOTE_FONT_SP
                        (baseFontSizeSp * ratio).coerceIn(MIN_NOTE_FONT_SP, 48f).sp
                    } else {
                        TextUnit.Unspecified
                    }
                    addStyle(
                        style = SpanStyle(
                            fontWeight = if (span.bold) FontWeight.Bold else null,
                            fontStyle = if (span.italic) FontStyle.Italic else null,
                            textDecoration = combinedDecoration,
                            fontSize = fontSizeUnit
                        ),
                        start = s,
                        end = e
                    )
                }
            }
        }
    }

    fun applyTextChange(
        oldText: String,
        newText: String,
        oldSpans: List<RichTextSpan>,
        activeStyle: RichStyleState
    ): List<RichTextSpan> {
        if (oldText == newText) return oldSpans
        if (newText.isEmpty()) return emptyList()

        val minLen = minOf(oldText.length, newText.length)
        var prefix = 0
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }
        var oldSuffixEnd = oldText.length
        var newSuffixEnd = newText.length
        while (oldSuffixEnd > prefix && newSuffixEnd > prefix &&
            oldText[oldSuffixEnd - 1] == newText[newSuffixEnd - 1]
        ) {
            oldSuffixEnd--
            newSuffixEnd--
        }

        val editStart = prefix
        val oldEditEnd = oldSuffixEnd
        val newEditEnd = newSuffixEnd
        val delta = newEditEnd - oldEditEnd

        val updated = mutableListOf<RichTextSpan>()

        for (span in oldSpans) {
            when {
                span.end <= editStart -> updated.add(span)
                span.start >= oldEditEnd -> updated.add(span.copy(start = span.start + delta, end = span.end + delta))
                else -> {
                    if (span.start < editStart) {
                        val beforeEnd = minOf(span.end, editStart)
                        if (beforeEnd > span.start) {
                            updated.add(span.copy(end = beforeEnd))
                        }
                    }
                    if (span.end > oldEditEnd) {
                        val afterStart = newEditEnd
                        val afterEnd = span.end + delta
                        if (afterEnd > afterStart) {
                            updated.add(span.copy(start = afterStart, end = afterEnd))
                        }
                    }
                }
            }
        }

        if (newEditEnd > editStart && activeStyle.hasAnyStyle()) {
            updated.add(
                RichTextSpan(
                    start = editStart,
                    end = newEditEnd,
                    bold = activeStyle.bold,
                    italic = activeStyle.italic,
                    underline = activeStyle.underline,
                    strikethrough = activeStyle.strikethrough,
                    fontSizeSp = activeStyle.fontSizeSp
                )
            )
        }

        return normalizeSpans(updated, newText.length)
    }

    private fun buildMergedSegments(
        spans: List<RichTextSpan>,
        rangeStart: Int,
        rangeEnd: Int,
        textLength: Int
    ): Pair<List<Triple<Int, Int, RichStyleState>>, IntRange> {
        val start = rangeStart.coerceIn(0, textLength)
        val end = rangeEnd.coerceIn(0, textLength)

        val points = sortedSetOf(0, textLength, start, end)
        spans.forEach {
            points.add(it.start.coerceIn(0, textLength))
            points.add(it.end.coerceIn(0, textLength))
        }
        val boundaries = points.toList()
        val segments = mutableListOf<Triple<Int, Int, RichStyleState>>()

        for (i in 0 until boundaries.size - 1) {
            val segS = boundaries[i]
            val segE = boundaries[i + 1]
            if (segE <= segS) continue

            // Merge ALL enclosing spans instead of just firstOrNull so Bold + Italic + Size combine cleanly!
            val matching = spans.filter { it.start <= segS && it.end >= segE }
            val mergedStyle = if (matching.isEmpty()) {
                RichStyleState()
            } else {
                RichStyleState(
                    bold = matching.any { it.bold },
                    italic = matching.any { it.italic },
                    underline = matching.any { it.underline },
                    strikethrough = matching.any { it.strikethrough },
                    fontSizeSp = matching.lastOrNull { it.fontSizeSp >= MIN_NOTE_FONT_SP }?.fontSizeSp ?: 0f
                )
            }
            segments.add(Triple(segS, segE, mergedStyle))
        }
        return segments to (start..end)
    }

    fun toggleFormattingOnRange(
        spans: List<RichTextSpan>,
        rangeStart: Int,
        rangeEnd: Int,
        action: RichFormatAction,
        textLength: Int
    ): List<RichTextSpan> {
        val start = rangeStart.coerceIn(0, textLength)
        val end = rangeEnd.coerceIn(0, textLength)
        if (end <= start) return spans

        val (segments, _) = buildMergedSegments(spans, start, end, textLength)
        val targetSegments = segments.filter { it.first >= start && it.second <= end }

        val shouldTurnOn = when (action) {
            RichFormatAction.BOLD -> targetSegments.any { !it.third.bold }
            RichFormatAction.ITALIC -> targetSegments.any { !it.third.italic }
            RichFormatAction.UNDERLINE -> targetSegments.any { !it.third.underline }
            RichFormatAction.STRIKETHROUGH -> targetSegments.any { !it.third.strikethrough }
            RichFormatAction.LARGE_SIZE -> targetSegments.any { it.third.fontSizeSp < 20f }
            RichFormatAction.DEFAULT_SIZE -> false
        }

        val updatedSpans = segments.mapNotNull { (segS, segE, oldSt) ->
            val st = if (segS >= start && segE <= end) {
                when (action) {
                    RichFormatAction.BOLD -> oldSt.copy(bold = shouldTurnOn)
                    RichFormatAction.ITALIC -> oldSt.copy(italic = shouldTurnOn)
                    RichFormatAction.UNDERLINE -> oldSt.copy(underline = shouldTurnOn)
                    RichFormatAction.STRIKETHROUGH -> oldSt.copy(strikethrough = shouldTurnOn)
                    RichFormatAction.LARGE_SIZE -> oldSt.copy(fontSizeSp = if (shouldTurnOn) 21f else 0f)
                    RichFormatAction.DEFAULT_SIZE -> oldSt.copy(fontSizeSp = 0f)
                }
            } else oldSt

            if (!st.hasAnyStyle()) null
            else RichTextSpan(
                start = segS,
                end = segE,
                bold = st.bold,
                italic = st.italic,
                underline = st.underline,
                strikethrough = st.strikethrough,
                fontSizeSp = st.fontSizeSp
            )
        }

        return normalizeSpans(updatedSpans, textLength)
    }

    fun setFontSizeOnRange(
        spans: List<RichTextSpan>,
        rangeStart: Int,
        rangeEnd: Int,
        targetFontSizeSp: Float,
        textLength: Int
    ): List<RichTextSpan> {
        val start = rangeStart.coerceIn(0, textLength)
        val end = rangeEnd.coerceIn(0, textLength)
        if (end <= start) return spans

        val effectiveSize = if (targetFontSizeSp <= 0f || kotlin.math.abs(targetFontSizeSp - DEFAULT_NOTE_FONT_SP) < 0.1f) {
            0f
        } else {
            targetFontSizeSp.coerceIn(MIN_NOTE_FONT_SP, MAX_NOTE_FONT_SP)
        }

        val (segments, _) = buildMergedSegments(spans, start, end, textLength)
        val updatedSpans = segments.mapNotNull { (segS, segE, oldSt) ->
            val st = if (segS >= start && segE <= end) {
                oldSt.copy(fontSizeSp = effectiveSize)
            } else oldSt

            if (!st.hasAnyStyle()) null
            else RichTextSpan(
                start = segS,
                end = segE,
                bold = st.bold,
                italic = st.italic,
                underline = st.underline,
                strikethrough = st.strikethrough,
                fontSizeSp = st.fontSizeSp
            )
        }

        return normalizeSpans(updatedSpans, textLength)
    }

    fun styleAtOffset(spans: List<RichTextSpan>, offset: Int): RichStyleState {
        val hits = spans.filter {
            (offset > it.start && offset <= it.end) || (offset >= it.start && offset < it.end)
        }
        return if (hits.isNotEmpty()) {
            RichStyleState(
                bold = hits.any { it.bold },
                italic = hits.any { it.italic },
                underline = hits.any { it.underline },
                strikethrough = hits.any { it.strikethrough },
                fontSizeSp = hits.lastOrNull { it.fontSizeSp >= MIN_NOTE_FONT_SP }?.fontSizeSp ?: 0f
            )
        } else {
            RichStyleState()
        }
    }

    private fun normalizeSpans(spans: List<RichTextSpan>, maxLen: Int): List<RichTextSpan> {
        val valid = spans
            .map {
                it.copy(
                    start = it.start.coerceIn(0, maxLen),
                    end = it.end.coerceIn(0, maxLen)
                )
            }
            .filter { it.end > it.start && it.hasAnyStyle() }
            .sortedWith(compareBy<RichTextSpan> { it.start }.thenBy { it.end })

        if (valid.isEmpty()) return emptyList()
        val merged = mutableListOf<RichTextSpan>()
        for (span in valid) {
            val last = merged.lastOrNull()
            if (last != null && last.end == span.start && last.sameStyle(span)) {
                merged[merged.lastIndex] = last.copy(end = span.end)
            } else {
                merged.add(span)
            }
        }
        return merged
    }
}

data class RichNoteVisualTransformation(
    private val spans: List<RichTextSpan>,
    private val baseFontSizeSp: Float = RichTextNoteHelper.DEFAULT_NOTE_FONT_SP
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val styled = RichTextNoteHelper.buildRichAnnotatedString(
            text = text.text,
            spans = spans,
            baseFontSizeSp = baseFontSizeSp
        )
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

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
    val sizeScale: Float = 1.0f
) {
    fun hasAnyStyle(): Boolean {
        return bold || italic || underline || strikethrough || sizeScale != 1.0f
    }

    fun sameStyle(other: RichTextSpan): Boolean {
        return bold == other.bold &&
            italic == other.italic &&
            underline == other.underline &&
            strikethrough == other.strikethrough &&
            kotlin.math.abs(sizeScale - other.sizeScale) < 0.01f
    }
}

data class RichStyleState(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val sizeScale: Float = 1.0f
) {
    fun hasAnyStyle(): Boolean {
        return bold || italic || underline || strikethrough || sizeScale != 1.0f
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
                    result.add(
                        RichTextSpan(
                            start = start,
                            end = end,
                            bold = obj.optBoolean("b", false),
                            italic = obj.optBoolean("i", false),
                            underline = obj.optBoolean("u", false),
                            strikethrough = obj.optBoolean("k", false),
                            sizeScale = obj.optDouble("sz", 1.0).toFloat().coerceIn(0.8f, 2.0f)
                        )
                    )
                }
            }
            result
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
                if (kotlin.math.abs(span.sizeScale - 1.0f) >= 0.01f) {
                    put("sz", span.sizeScale.toDouble())
                }
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun buildRichAnnotatedString(
        text: String,
        spans: List<RichTextSpan>,
        baseFontSizeSp: Float = 15f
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
                    addStyle(
                        style = SpanStyle(
                            fontWeight = if (span.bold) FontWeight.Bold else null,
                            fontStyle = if (span.italic) FontStyle.Italic else null,
                            textDecoration = combinedDecoration,
                            fontSize = if (kotlin.math.abs(span.sizeScale - 1.0f) >= 0.01f) {
                                (baseFontSizeSp * span.sizeScale).sp
                            } else {
                                androidx.compose.ui.unit.TextUnit.Unspecified
                            }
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

        // Find common prefix and suffix to locate exact edit region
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
                // Entirely before the edited region
                span.end <= editStart -> {
                    updated.add(span)
                }
                // Entirely after the edited region
                span.start >= oldEditEnd -> {
                    updated.add(span.copy(start = span.start + delta, end = span.end + delta))
                }
                // Encloses or overlaps the edited region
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

        // Apply active typing style to newly inserted characters
        if (newEditEnd > editStart && activeStyle.hasAnyStyle()) {
            updated.add(
                RichTextSpan(
                    start = editStart,
                    end = newEditEnd,
                    bold = activeStyle.bold,
                    italic = activeStyle.italic,
                    underline = activeStyle.underline,
                    strikethrough = activeStyle.strikethrough,
                    sizeScale = activeStyle.sizeScale
                )
            )
        }

        return normalizeSpans(updated, newText.length)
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

        // Collect all split boundaries inside [0..textLength]
        val points = sortedSetOf(0, textLength, start, end)
        spans.forEach {
            points.add(it.start.coerceIn(0, textLength))
            points.add(it.end.coerceIn(0, textLength))
        }
        val boundaries = points.toList()

        // Build per-segment style list
        data class Seg(val s: Int, val e: Int, var style: RichStyleState)

        val segments = mutableListOf<Seg>()
        for (i in 0 until boundaries.size - 1) {
            val segS = boundaries[i]
            val segE = boundaries[i + 1]
            if (segE <= segS) continue
            val matching = spans.firstOrNull { it.start <= segS && it.end >= segE }
            val style = if (matching != null) {
                RichStyleState(
                    bold = matching.bold,
                    italic = matching.italic,
                    underline = matching.underline,
                    strikethrough = matching.strikethrough,
                    sizeScale = matching.sizeScale
                )
            } else {
                RichStyleState()
            }
            segments.add(Seg(segS, segE, style))
        }

        val targetSegments = segments.filter { it.s >= start && it.e <= end }
        val shouldTurnOn = when (action) {
            RichFormatAction.BOLD -> targetSegments.any { !it.style.bold }
            RichFormatAction.ITALIC -> targetSegments.any { !it.style.italic }
            RichFormatAction.UNDERLINE -> targetSegments.any { !it.style.underline }
            RichFormatAction.STRIKETHROUGH -> targetSegments.any { !it.style.strikethrough }
            RichFormatAction.LARGE_SIZE -> targetSegments.any { it.style.sizeScale < 1.25f }
            RichFormatAction.DEFAULT_SIZE -> false
        }

        segments.forEach { seg ->
            if (seg.s >= start && seg.e <= end) {
                seg.style = when (action) {
                    RichFormatAction.BOLD -> seg.style.copy(bold = shouldTurnOn)
                    RichFormatAction.ITALIC -> seg.style.copy(italic = shouldTurnOn)
                    RichFormatAction.UNDERLINE -> seg.style.copy(underline = shouldTurnOn)
                    RichFormatAction.STRIKETHROUGH -> seg.style.copy(strikethrough = shouldTurnOn)
                    RichFormatAction.LARGE_SIZE -> seg.style.copy(sizeScale = if (shouldTurnOn) 1.35f else 1.0f)
                    RichFormatAction.DEFAULT_SIZE -> seg.style.copy(sizeScale = 1.0f)
                }
            }
        }

        val rawResult = segments.mapNotNull { seg ->
            val st = seg.style
            if (!st.hasAnyStyle()) null
            else RichTextSpan(
                start = seg.s,
                end = seg.e,
                bold = st.bold,
                italic = st.italic,
                underline = st.underline,
                strikethrough = st.strikethrough,
                sizeScale = st.sizeScale
            )
        }

        return normalizeSpans(rawResult, textLength)
    }

    fun styleAtOffset(spans: List<RichTextSpan>, offset: Int): RichStyleState {
        val hit = spans.firstOrNull { offset > it.start && offset <= it.end }
            ?: spans.firstOrNull { offset >= it.start && offset < it.end }
        return if (hit != null) {
            RichStyleState(
                bold = hit.bold,
                italic = hit.italic,
                underline = hit.underline,
                strikethrough = hit.strikethrough,
                sizeScale = hit.sizeScale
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

class RichNoteVisualTransformation(
    private val spans: List<RichTextSpan>,
    private val baseFontSizeSp: Float = 15f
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

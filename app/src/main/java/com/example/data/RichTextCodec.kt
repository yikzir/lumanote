package com.example.data

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.max
import kotlin.math.min

data class RichSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false
)

data class RichTextDocument(
    val plainText: String,
    val spans: List<RichSpan> = emptyList(),
    val isHeading: Boolean = false
)

object RichTextCodec {

    fun decode(storedText: String): RichTextDocument {
        if (storedText.isEmpty()) return RichTextDocument("")

        var working = storedText
        var isHeading = false
        if (working.startsWith("<h1>") && working.endsWith("</h1>") && working.length >= 9) {
            isHeading = true
            working = working.substring(4, working.length - 5)
        } else if (working.startsWith("# ")) {
            isHeading = true
            working = working.removePrefix("# ")
        }

        // Fast path if neither HTML tags nor legacy markdown symbols are present
        if (!working.contains('<') && !working.contains('*')) {
            return RichTextDocument(plainText = working, spans = emptyList(), isHeading = isHeading)
        }

        val sb = StringBuilder(working.length)
        val rawSpans = mutableListOf<RichSpan>()
        var boldDepth = 0
        var italicDepth = 0
        var boldStart = -1
        var italicStart = -1
        var i = 0

        fun emitStyledChar(ch: Char) {
            sb.append(ch)
        }

        while (i < working.length) {
            when {
                working.startsWith("<b>", i) -> {
                    if (boldDepth == 0) boldStart = sb.length
                    boldDepth++
                    i += 3
                }
                working.startsWith("</b>", i) -> {
                    if (boldDepth > 0) {
                        boldDepth--
                        if (boldDepth == 0 && boldStart in 0 until sb.length) {
                            rawSpans.add(RichSpan(boldStart, sb.length, bold = true))
                            boldStart = -1
                        }
                    }
                    i += 4
                }
                working.startsWith("<i>", i) -> {
                    if (italicDepth == 0) italicStart = sb.length
                    italicDepth++
                    i += 3
                }
                working.startsWith("</i>", i) -> {
                    if (italicDepth > 0) {
                        italicDepth--
                        if (italicDepth == 0 && italicStart in 0 until sb.length) {
                            rawSpans.add(RichSpan(italicStart, sb.length, italic = true))
                            italicStart = -1
                        }
                    }
                    i += 4
                }
                // Upgrade legacy **bold** transparently without ever displaying **
                working.startsWith("**", i) -> {
                    val closeIdx = working.indexOf("**", i + 2)
                    if (closeIdx != -1) {
                        val innerStart = sb.length
                        val inner = working.substring(i + 2, closeIdx)
                        sb.append(inner)
                        if (sb.length > innerStart) {
                            rawSpans.add(RichSpan(innerStart, sb.length, bold = true))
                        }
                        i = closeIdx + 2
                    } else {
                        // Strip stray unclosed ** marker cleanly
                        i += 2
                    }
                }
                // Upgrade legacy *italic* when paired on the same segment
                working[i] == '*' -> {
                    val closeIdx = working.indexOf('*', i + 1)
                    if (closeIdx > i + 1 && !working.substring(i + 1, closeIdx).contains('\n')) {
                        val innerStart = sb.length
                        val inner = working.substring(i + 1, closeIdx)
                        sb.append(inner)
                        if (sb.length > innerStart) {
                            rawSpans.add(RichSpan(innerStart, sb.length, italic = true))
                        }
                        i = closeIdx + 1
                    } else {
                        emitStyledChar(working[i])
                        i++
                    }
                }
                else -> {
                    emitStyledChar(working[i])
                    i++
                }
            }
        }

        if (boldDepth > 0 && boldStart in 0 until sb.length) {
            rawSpans.add(RichSpan(boldStart, sb.length, bold = true))
        }
        if (italicDepth > 0 && italicStart in 0 until sb.length) {
            rawSpans.add(RichSpan(italicStart, sb.length, italic = true))
        }

        val plain = sb.toString()
        val normalized = normalizeSpans(plain.length, rawSpans)
        return RichTextDocument(plainText = plain, spans = normalized, isHeading = isHeading)
    }

    fun encode(doc: RichTextDocument): String {
        val plain = doc.plainText
        val normalized = normalizeSpans(plain.length, doc.spans)
        val body = if (normalized.isEmpty()) {
            plain
        } else {
            val boldMask = BooleanArray(plain.length)
            val italicMask = BooleanArray(plain.length)
            normalized.forEach { span ->
                val s = span.start.coerceIn(0, plain.length)
                val e = span.end.coerceIn(0, plain.length)
                for (idx in s until e) {
                    if (span.bold) boldMask[idx] = true
                    if (span.italic) italicMask[idx] = true
                }
            }
            buildString(plain.length + 16) {
                var openBold = false
                var openItalic = false
                for (idx in plain.indices) {
                    val wantBold = boldMask[idx]
                    val wantItalic = italicMask[idx]
                    if (openItalic && !wantItalic) {
                        append("</i>")
                        openItalic = false
                    }
                    if (openBold && !wantBold) {
                        append("</b>")
                        openBold = false
                    }
                    if (!openBold && wantBold) {
                        append("<b>")
                        openBold = true
                    }
                    if (!openItalic && wantItalic) {
                        append("<i>")
                        openItalic = true
                    }
                    append(plain[idx])
                }
                if (openItalic) append("</i>")
                if (openBold) append("</b>")
            }
        }
        return if (doc.isHeading && body.isNotEmpty()) {
            "<h1>$body</h1>"
        } else {
            body
        }
    }

    fun toPlainText(storedText: String): String = decode(storedText).plainText

    fun toMarkdown(storedText: String): String {
        val doc = decode(storedText)
        val plain = doc.plainText
        val boldMask = BooleanArray(plain.length)
        val italicMask = BooleanArray(plain.length)
        doc.spans.forEach { span ->
            val s = span.start.coerceIn(0, plain.length)
            val e = span.end.coerceIn(0, plain.length)
            for (idx in s until e) {
                if (span.bold) boldMask[idx] = true
                if (span.italic) italicMask[idx] = true
            }
        }
        val formatted = buildString(plain.length + 8) {
            var openBold = false
            var openItalic = false
            for (idx in plain.indices) {
                val wantBold = boldMask[idx]
                val wantItalic = italicMask[idx]
                if (openItalic && !wantItalic) {
                    append('*')
                    openItalic = false
                }
                if (openBold && !wantBold) {
                    append("**")
                    openBold = false
                }
                if (!openBold && wantBold) {
                    append("**")
                    openBold = true
                }
                if (!openItalic && wantItalic) {
                    append('*')
                    openItalic = true
                }
                append(plain[idx])
            }
            if (openItalic) append('*')
            if (openBold) append("**")
        }
        return if (doc.isHeading && formatted.isNotEmpty()) "# $formatted" else formatted
    }

    fun toAnnotatedString(
        plainText: String,
        spans: List<RichSpan>,
        baseWeight: FontWeight? = null
    ): AnnotatedString {
        return buildAnnotatedString {
            append(plainText)
            if (baseWeight != null && plainText.isNotEmpty()) {
                addStyle(SpanStyle(fontWeight = baseWeight), 0, plainText.length)
            }
            spans.forEach { span ->
                val s = span.start.coerceIn(0, plainText.length)
                val e = span.end.coerceIn(0, plainText.length)
                if (s < e) {
                    addStyle(
                        style = SpanStyle(
                            fontWeight = if (span.bold) FontWeight.Bold else null,
                            fontStyle = if (span.italic) FontStyle.Italic else null
                        ),
                        start = s,
                        end = e
                    )
                }
            }
        }
    }

    fun toAnnotatedString(storedText: String): AnnotatedString {
        val doc = decode(storedText)
        return toAnnotatedString(
            plainText = doc.plainText,
            spans = doc.spans,
            baseWeight = if (doc.isHeading) FontWeight.SemiBold else null
        )
    }

    fun toggleSpan(
        textLength: Int,
        rangeStart: Int,
        rangeEnd: Int,
        spans: List<RichSpan>,
        toggleBold: Boolean = false,
        toggleItalic: Boolean = false
    ): List<RichSpan> {
        if (textLength <= 0) return emptyList()
        val s = rangeStart.coerceIn(0, textLength)
        val e = rangeEnd.coerceIn(0, textLength)
        if (s >= e) return normalizeSpans(textLength, spans)

        val boldMask = BooleanArray(textLength)
        val italicMask = BooleanArray(textLength)
        spans.forEach { span ->
            val a = span.start.coerceIn(0, textLength)
            val b = span.end.coerceIn(0, textLength)
            for (idx in a until b) {
                if (span.bold) boldMask[idx] = true
                if (span.italic) italicMask[idx] = true
            }
        }

        if (toggleBold) {
            val allBold = (s until e).all { boldMask[it] }
            val next = !allBold
            for (idx in s until e) boldMask[idx] = next
        }
        if (toggleItalic) {
            val allItalic = (s until e).all { italicMask[it] }
            val next = !allItalic
            for (idx in s until e) italicMask[idx] = next
        }

        return masksToSpans(textLength, boldMask, italicMask)
    }

    fun stylesAtCursor(
        textLength: Int,
        cursor: Int,
        spans: List<RichSpan>
    ): Pair<Boolean, Boolean> {
        if (textLength <= 0 || spans.isEmpty()) return false to false
        val probe = (cursor - 1).coerceIn(0, textLength - 1)
        var bold = false
        var italic = false
        spans.forEach { span ->
            if (probe in span.start until span.end) {
                if (span.bold) bold = true
                if (span.italic) italic = true
            }
        }
        return bold to italic
    }

    fun reconcileSpansOnEdit(
        oldText: String,
        newText: String,
        oldSpans: List<RichSpan>,
        activeBold: Boolean,
        activeItalic: Boolean
    ): List<RichSpan> {
        if (newText.isEmpty()) return emptyList()
        if (oldText == newText) return normalizeSpans(newText.length, oldSpans)

        var prefix = 0
        val minLen = min(oldText.length, newText.length)
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }

        var oldSuffix = oldText.length
        var newSuffix = newText.length
        while (oldSuffix > prefix && newSuffix > prefix && oldText[oldSuffix - 1] == newText[newSuffix - 1]) {
            oldSuffix--
            newSuffix--
        }

        val oldBold = BooleanArray(oldText.length)
        val oldItalic = BooleanArray(oldText.length)
        oldSpans.forEach { span ->
            val s = span.start.coerceIn(0, oldText.length)
            val e = span.end.coerceIn(0, oldText.length)
            for (idx in s until e) {
                if (span.bold) oldBold[idx] = true
                if (span.italic) oldItalic[idx] = true
            }
        }

        val newBold = BooleanArray(newText.length)
        val newItalic = BooleanArray(newText.length)

        // Copy untouched prefix
        for (idx in 0 until prefix) {
            newBold[idx] = oldBold[idx]
            newItalic[idx] = oldItalic[idx]
        }

        // Fill newly inserted middle region using active sticky formatting
        val insertedEnd = newSuffix
        for (idx in prefix until insertedEnd) {
            newBold[idx] = activeBold
            newItalic[idx] = activeItalic
        }

        // Copy untouched suffix shifted cleanly
        val tailCount = oldText.length - oldSuffix
        for (offset in 0 until tailCount) {
            newBold[newSuffix + offset] = oldBold[oldSuffix + offset]
            newItalic[newSuffix + offset] = oldItalic[oldSuffix + offset]
        }

        return masksToSpans(newText.length, newBold, newItalic)
    }

    fun splitDocumentAt(doc: RichTextDocument, splitIndex: Int): Pair<RichTextDocument, RichTextDocument> {
        val safeSplit = splitIndex.coerceIn(0, doc.plainText.length)
        val leftText = doc.plainText.substring(0, safeSplit)
        val rightText = doc.plainText.substring(safeSplit)

        val leftSpans = doc.spans.mapNotNull { span ->
            val s = max(0, span.start)
            val e = min(safeSplit, span.end)
            if (s < e) span.copy(start = s, end = e) else null
        }
        val rightSpans = doc.spans.mapNotNull { span ->
            val s = max(safeSplit, span.start) - safeSplit
            val e = min(doc.plainText.length, span.end) - safeSplit
            if (s < e) span.copy(start = s, end = e) else null
        }

        return RichTextDocument(
            plainText = leftText,
            spans = normalizeSpans(leftText.length, leftSpans),
            isHeading = doc.isHeading
        ) to RichTextDocument(
            plainText = rightText,
            spans = normalizeSpans(rightText.length, rightSpans),
            isHeading = false
        )
    }

    fun normalizeSpans(textLength: Int, spans: List<RichSpan>): List<RichSpan> {
        if (textLength <= 0 || spans.isEmpty()) return emptyList()
        val boldMask = BooleanArray(textLength)
        val italicMask = BooleanArray(textLength)
        spans.forEach { span ->
            val s = span.start.coerceIn(0, textLength)
            val e = span.end.coerceIn(0, textLength)
            for (idx in s until e) {
                if (span.bold) boldMask[idx] = true
                if (span.italic) italicMask[idx] = true
            }
        }
        return masksToSpans(textLength, boldMask, italicMask)
    }

    private fun masksToSpans(
        textLength: Int,
        boldMask: BooleanArray,
        italicMask: BooleanArray
    ): List<RichSpan> {
        val out = mutableListOf<RichSpan>()
        var runStart = -1
        var runBold = false
        var runItalic = false

        for (idx in 0 until textLength) {
            val b = boldMask[idx]
            val it = italicMask[idx]
            if (b || it) {
                if (runStart == -1) {
                    runStart = idx
                    runBold = b
                    runItalic = it
                } else if (runBold != b || runItalic != it) {
                    out.add(RichSpan(runStart, idx, runBold, runItalic))
                    runStart = idx
                    runBold = b
                    runItalic = it
                }
            } else if (runStart != -1) {
                out.add(RichSpan(runStart, idx, runBold, runItalic))
                runStart = -1
            }
        }
        if (runStart != -1) {
            out.add(RichSpan(runStart, textLength, runBold, runItalic))
        }
        return out
    }
}

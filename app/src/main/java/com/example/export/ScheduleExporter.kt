package com.example.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.AppLanguage
import com.example.data.EntryType
import com.example.data.ExportFormat
import com.example.data.RichTextCodec
import com.example.data.ScheduleEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ScheduleExporter {

    fun buildExportContent(
        dateIso: String,
        items: List<ScheduleEntity>,
        format: ExportFormat
    ): String {
        val headerDate = dateIso.ifBlank { "Overall" }
        return when (format) {
            ExportFormat.TXT -> buildString {
                appendLine("LumaNote — $headerDate")
                appendLine("================================")
                if (items.isEmpty()) {
                    appendLine("(Empty)")
                } else {
                    items.forEach { item ->
                        val check = if (item.isDone) "[x]" else "[ ]"
                        val star = if (item.isPriority) "★ " else ""
                        val typePrefix = if (item.parsedEntryType() == EntryType.SCHEDULE && item.timeText.isNotBlank()) {
                            "${item.timeText} "
                        } else {
                            "[Note] "
                        }
                        appendLine("$check $typePrefix$star${item.title}")
                        item.parsedBodyLines().forEach { line ->
                            val clean = RichTextCodec.toPlainText(line.text)
                            when {
                                line.isChecklist -> {
                                    val lineCheck = if (line.isDone) "[x]" else "[ ]"
                                    appendLine("    $lineCheck $clean")
                                }
                                line.isBullet -> {
                                    appendLine("    • $clean")
                                }
                                else -> {
                                    clean.lines().forEach { textLine ->
                                        appendLine("    $textLine")
                                    }
                                }
                            }
                        }
                        if (item.linkUrl.isNotBlank()) {
                            appendLine("    Link: ${item.linkUrl}")
                        }
                    }
                }
            }

            ExportFormat.MD -> buildString {
                appendLine("# LumaNote — $headerDate")
                appendLine()
                if (items.isEmpty()) {
                    appendLine("_Empty_")
                } else {
                    items.forEach { item ->
                        val badge = if (item.parsedEntryType() == EntryType.SCHEDULE && item.timeText.isNotBlank()) {
                            "`${item.timeText}` "
                        } else {
                            ""
                        }
                        val star = if (item.isPriority) "★ " else ""
                        val check = if (item.isDone) "[x]" else "[ ]"
                        appendLine("- $check $badge$star**${item.title}**")
                        item.parsedBodyLines().forEach { line ->
                            val mdText = RichTextCodec.toMarkdown(line.text)
                            when {
                                line.isChecklist -> {
                                    val lineCheck = if (line.isDone) "[x]" else "[ ]"
                                    appendLine("  - $lineCheck $mdText")
                                }
                                line.isBullet -> {
                                    appendLine("  - $mdText")
                                }
                                else -> {
                                    mdText.lines().forEach { textLine ->
                                        appendLine("  $textLine")
                                    }
                                }
                            }
                        }
                        if (item.linkUrl.isNotBlank()) {
                            appendLine("  - [${item.linkTitle.ifBlank { item.linkDomain }}](${item.linkUrl})")
                        }
                    }
                }
            }

            ExportFormat.JSON -> {
                val root = JSONObject().apply {
                    put("app", "LumaNote")
                    put("date", headerDate)
                    val arr = JSONArray()
                    items.forEach { item ->
                        val linesArr = JSONArray()
                        item.parsedBodyLines().forEach { line ->
                            linesArr.put(
                                JSONObject().apply {
                                    put("text", RichTextCodec.toPlainText(line.text))
                                    put("checklist", line.isChecklist)
                                    put("bullet", line.isBullet)
                                    put("done", line.isDone)
                                }
                            )
                        }
                        arr.put(
                            JSONObject().apply {
                                put("id", item.id)
                                put("type", item.parsedEntryType().name)
                                put("time", item.timeText)
                                put("title", item.title)
                                put("points", linesArr)
                                put("priority", item.isPriority)
                                put("pinned", item.isPinned)
                                put("done", item.isDone)
                            }
                        )
                    }
                    put("cards", arr)
                }
                root.toString(2)
            }

            ExportFormat.CSV -> buildString {
                appendLine("date,type,time,title,points,priority,done")
                items.forEach { item ->
                    val escapedTitle = "\"" + item.title.replace("\"", "\"\"") + "\""
                    val pointsJoined = item.parsedBodyLines().joinToString(" | ") { RichTextCodec.toPlainText(it.text) }
                    val escapedPoints = "\"" + pointsJoined.replace("\"", "\"\"") + "\""
                    appendLine(
                        "${item.dateIso},${item.parsedEntryType().name},${item.timeText},$escapedTitle,$escapedPoints,${item.isPriority},${item.isDone}"
                    )
                }
            }
        }
    }

    fun copyToClipboard(
        context: Context,
        dateIso: String,
        items: List<ScheduleEntity>
    ): Boolean {
        val safeDate = dateIso.ifBlank { "Overall" }
        return runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                ?: return false
            val text = buildExportContent(safeDate, items, ExportFormat.TXT)
            val clip = android.content.ClipData.newPlainText("LumaNote — $safeDate", text)
            clipboard.setPrimaryClip(clip)
            true
        }.getOrDefault(false)
    }

    fun exportAndShare(
        context: Context,
        dateIso: String,
        items: List<ScheduleEntity>,
        format: ExportFormat,
        language: AppLanguage
    ): Boolean {
        val safeDate = dateIso.ifBlank { "Overall" }
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "LumaNote_${safeDate}.${format.extension}"
            val file = File(exportDir, fileName)
            val content = buildExportContent(safeDate, items, format)
            file.writeText(content, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val mimeType = when (format) {
                ExportFormat.TXT -> "text/plain"
                ExportFormat.MD -> "text/markdown"
                ExportFormat.JSON -> "application/json"
                ExportFormat.CSV -> "text/csv"
            }

            val chooserTitle = if (language == AppLanguage.ID) {
                "Bagikan Catatan ($fileName)"
            } else {
                "Share Notes ($fileName)"
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "LumaNote — $dateIso")
                putExtra(Intent.EXTRA_TEXT, content)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}

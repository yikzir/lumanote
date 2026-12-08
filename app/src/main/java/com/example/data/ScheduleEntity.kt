package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EntryType {
    SCHEDULE,
    NOTE
}

enum class NoteCardColor {
    DEFAULT,
    VIOLET,
    PEACH,
    TEAL,
    BLUE,
    ROSE,
    SLATE
}

data class NoteLine(
    val text: String,
    val isDone: Boolean = false,
    val isChecklist: Boolean = true,
    val isBullet: Boolean = false
)

object NoteLineCodec {
    fun encode(lines: List<NoteLine>): String {
        if (lines.isEmpty()) return ""
        return lines
            .filter { it.text.isNotBlank() }
            .joinToString("\n") { line ->
                val flag = when {
                    line.isBullet -> "B"
                    !line.isChecklist -> "T"
                    line.isDone -> "1"
                    else -> "0"
                }
                val escaped = line.text
                    .replace("\\", "\\\\")
                    .replace("\n", "\\n")
                "$flag|$escaped"
            }
    }

    fun decode(encoded: String): List<NoteLine> {
        if (encoded.isBlank() || encoded == "[]") return emptyList()
        return encoded.lines().mapNotNull { raw ->
            if (raw.length < 3 || raw[1] != '|') return@mapNotNull null
            val prefix = raw[0]
            val text = raw.substring(2)
                .replace("\\n", "\n")
                .replace("\\\\", "\\")
            if (text.isBlank()) {
                null
            } else {
                when (prefix) {
                    'B' -> NoteLine(text = text, isDone = false, isChecklist = false, isBullet = true)
                    'T' -> NoteLine(text = text, isDone = false, isChecklist = false, isBullet = false)
                    '1' -> NoteLine(text = text, isDone = true, isChecklist = true, isBullet = false)
                    else -> NoteLine(text = text, isDone = false, isChecklist = true, isBullet = false)
                }
            }
        }
    }
}

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateIso: String,
    val entryType: String = EntryType.SCHEDULE.name,
    val timeText: String = "09:00",
    val title: String,
    val bodyLinesJson: String = "[]",
    val isPriority: Boolean = false,
    val isDone: Boolean = false,
    val isPinned: Boolean = false,
    val sortOrder: Int = 0,
    val isChecklist: Boolean = true,
    val cardColor: String = NoteCardColor.DEFAULT.name,
    val linkUrl: String = "",
    val linkTitle: String = "",
    val linkDomain: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun parsedEntryType(): EntryType =
        runCatching { EntryType.valueOf(entryType) }.getOrDefault(EntryType.SCHEDULE)

    fun isOverallNote(): Boolean = dateIso.isBlank()

    fun hasChecklistItems(): Boolean = parsedBodyLines().any { it.isChecklist }

    fun hasAttachedLink(): Boolean = linkUrl.isNotBlank()

    fun parsedBodyLines(): List<NoteLine> {
        val decoded = NoteLineCodec.decode(bodyLinesJson)
        val hasExplicitTextPrefix = bodyLinesJson.lines().any { it.startsWith("T|") }
        return if (!isChecklist && !hasExplicitTextPrefix) {
            decoded.map { it.copy(isChecklist = false, isDone = false) }
        } else {
            decoded
        }
    }

    fun hasUncheckedChecklistItems(): Boolean =
        parsedBodyLines().any { it.isChecklist && !it.isDone }

    fun parsedCardColor(): NoteCardColor =
        runCatching { NoteCardColor.valueOf(cardColor) }.getOrDefault(NoteCardColor.DEFAULT)
}

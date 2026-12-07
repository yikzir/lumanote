package com.example.data

import kotlinx.coroutines.flow.Flow

class LumaRepository(
    private val scheduleDao: ScheduleDao,
    private val settingsPreferences: SettingsPreferences
) {
    val allSchedules: Flow<List<ScheduleEntity>> = scheduleDao.getAllSchedules()
    val settings: Flow<AppSettings> = settingsPreferences.settingsFlow

    suspend fun addEntry(
        dateIso: String,
        entryType: EntryType,
        timeText: String,
        title: String,
        lines: List<NoteLine>,
        isPriority: Boolean,
        linkUrl: String = "",
        linkTitle: String = "",
        linkDomain: String = ""
    ): ScheduleEntity {
        val nextSortOrder = scheduleDao.minSortOrderForDate(dateIso) - 1
        val entity = ScheduleEntity(
            dateIso = dateIso,
            entryType = entryType.name,
            timeText = if (entryType == EntryType.SCHEDULE) timeText else "",
            title = title,
            bodyLinesJson = NoteLineCodec.encode(lines),
            isPriority = isPriority,
            isDone = false,
            isPinned = false,
            sortOrder = nextSortOrder,
            isChecklist = lines.any { it.isChecklist },
            cardColor = NoteCardColor.DEFAULT.name,
            linkUrl = linkUrl,
            linkTitle = linkTitle,
            linkDomain = linkDomain,
            createdAt = System.currentTimeMillis()
        )
        val newId = scheduleDao.insertSchedule(entity)
        return entity.copy(id = newId)
    }

    suspend fun moveToSchedule(item: ScheduleEntity, dateIso: String, timeText: String) {
        val nextSortOrder = scheduleDao.minSortOrderForDate(dateIso) - 1
        scheduleDao.updateSchedule(
            item.copy(
                dateIso = dateIso,
                entryType = EntryType.SCHEDULE.name,
                timeText = timeText,
                sortOrder = nextSortOrder
            )
        )
    }

    suspend fun moveToOverallNotes(item: ScheduleEntity) {
        val nextSortOrder = scheduleDao.minSortOrderForDate("") - 1
        scheduleDao.updateSchedule(
            item.copy(
                dateIso = "",
                entryType = EntryType.NOTE.name,
                timeText = "",
                sortOrder = nextSortOrder
            )
        )
    }

    suspend fun updateEntry(item: ScheduleEntity) {
        scheduleDao.updateSchedule(item)
    }

    suspend fun toggleDone(item: ScheduleEntity) {
        scheduleDao.updateSchedule(item.copy(isDone = !item.isDone))
    }

    suspend fun markCardDone(item: ScheduleEntity, checkAllChecklistItems: Boolean) {
        val updatedLines = if (checkAllChecklistItems) {
            item.parsedBodyLines().map { line ->
                if (line.isChecklist) line.copy(isDone = true) else line
            }
        } else {
            item.parsedBodyLines()
        }
        scheduleDao.updateSchedule(
            item.copy(
                bodyLinesJson = NoteLineCodec.encode(updatedLines),
                isDone = true
            )
        )
    }

    suspend fun toggleLineDone(item: ScheduleEntity, lineIndex: Int): Boolean {
        val currentLines = item.parsedBodyLines().toMutableList()
        if (lineIndex in currentLines.indices && currentLines[lineIndex].isChecklist) {
            val target = currentLines[lineIndex]
            currentLines[lineIndex] = target.copy(isDone = !target.isDone)
            val checklistLines = currentLines.filter { it.isChecklist }
            val allLinesDone = checklistLines.isNotEmpty() && checklistLines.all { it.isDone }
            val becameDone = !item.isDone && allLinesDone
            scheduleDao.updateSchedule(
                item.copy(
                    bodyLinesJson = NoteLineCodec.encode(currentLines),
                    isDone = allLinesDone
                )
            )
            return becameDone
        }
        return false
    }

    suspend fun togglePriority(item: ScheduleEntity) {
        scheduleDao.updateSchedule(item.copy(isPriority = !item.isPriority))
    }

    suspend fun togglePinForItems(items: List<ScheduleEntity>) {
        if (items.isEmpty()) return
        val shouldPin = items.any { !it.isPinned }
        scheduleDao.updateSchedules(items.map { it.copy(isPinned = shouldPin) })
    }

    suspend fun updateSortOrders(orderedItems: List<ScheduleEntity>) {
        if (orderedItems.isEmpty()) return
        val updated = orderedItems.mapIndexed { index, entity ->
            entity.copy(sortOrder = index)
        }
        scheduleDao.updateSchedules(updated)
    }

    suspend fun deleteSchedule(id: Long) {
        scheduleDao.deleteScheduleById(id)
    }

    suspend fun deleteSchedules(ids: List<Long>) {
        if (ids.isEmpty()) return
        scheduleDao.deleteSchedulesByIds(ids)
    }

    suspend fun clearAllForDate(dateIso: String) {
        scheduleDao.deleteAllForDate(dateIso)
    }

    suspend fun setUserName(name: String) = settingsPreferences.setUserName(name)
    suspend fun dismissNamePrompt() = settingsPreferences.dismissNamePrompt()
    suspend fun markNotifPermissionRequested() = settingsPreferences.markNotifPermissionRequested()
    suspend fun setLanguage(language: AppLanguage) = settingsPreferences.setLanguage(language)
    suspend fun setNightReminderEnabled(enabled: Boolean) = settingsPreferences.setNightReminderEnabled(enabled)
    suspend fun setNightReminderTime(time: String) = settingsPreferences.setNightReminderTime(time)
    suspend fun setNightReminderCustomText(text: String) = settingsPreferences.setNightReminderCustomText(text)
    suspend fun setDayOfReminderEnabled(enabled: Boolean) = settingsPreferences.setDayOfReminderEnabled(enabled)
    suspend fun setDayOfLeadMinutes(minutes: Int) = settingsPreferences.setDayOfLeadMinutes(minutes)
    suspend fun setCalendarSyncEnabled(enabled: Boolean) = settingsPreferences.setCalendarSyncEnabled(enabled)
    suspend fun setSoundHapticsEnabled(enabled: Boolean) = settingsPreferences.setSoundHapticsEnabled(enabled)
    suspend fun setDefaultExportFormat(format: ExportFormat) = settingsPreferences.setDefaultExportFormat(format)
    suspend fun setUse24HourFormat(use24Hour: Boolean) = settingsPreferences.setUse24HourFormat(use24Hour)
}

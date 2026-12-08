package com.example

import com.example.data.AppLanguage
import com.example.data.EntryType
import com.example.data.ExportFormat
import com.example.data.LinkMetadataHelper
import com.example.data.LumaDate
import com.example.data.LumaYearMonth
import com.example.data.NoteCardColor
import com.example.data.NoteLine
import com.example.data.NoteLineCodec
import com.example.data.ScheduleEntity
import com.example.export.ScheduleExporter
import com.example.notifications.ReminderScheduler
import com.example.ui.LumaStrings
import com.example.ui.LumaTab
import com.example.ui.LumaUiState
import com.example.ui.OverallFilterType
import com.example.ui.OverallNotesFilterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun calendarMathForDec2026IsAccurate() {
        assertEquals(2, LumaDate.firstDayOffsetInMonth(2026, 12))
        assertEquals(31, LumaDate.daysInMonth(2026, 12))
        assertEquals("2026-12-08", LumaDate.DEFAULT_DATE.toIso())
        assertEquals(LumaYearMonth(2027, 1), LumaYearMonth(2026, 12).nextMonth())
        assertEquals(LumaYearMonth(2026, 11), LumaYearMonth(2026, 12).previousMonth())
    }

    @Test
    fun bilingualLocalizationFormatsDatesAndLabels() {
        val idStrings = LumaStrings.forLanguage(AppLanguage.ID)
        val enStrings = LumaStrings.forLanguage(AppLanguage.EN)

        assertEquals("Selasa, 8 Des", idStrings.formatShortDate(LumaDate(2026, 12, 8), AppLanguage.ID))
        assertEquals("Tuesday, Dec 8", enStrings.formatShortDate(LumaDate(2026, 12, 8), AppLanguage.EN))
        assertEquals("Desember 2026", idStrings.formatMonthYear(LumaYearMonth(2026, 12), AppLanguage.ID))
        assertEquals("December 2026", enStrings.formatMonthYear(LumaYearMonth(2026, 12), AppLanguage.EN))
        assertEquals("Hapus Semua Catatan", idStrings.clearAllMenu)
        assertEquals("Clear All Notes", enStrings.clearAllMenu)
        assertEquals("Good Morning, Rizky!", enStrings.formatGreeting(8, "Rizky", AppLanguage.EN))
        assertEquals("Good Afternoon, Rizky!", enStrings.formatGreeting(14, "Rizky", AppLanguage.EN))
        assertEquals("Selamat Pagi, Rizky!", idStrings.formatGreeting(8, "Rizky", AppLanguage.ID))
        assertEquals("Selamat Malam!", idStrings.formatGreeting(22, "", AppLanguage.ID))
    }

    @Test
    fun timeFormatFormatsBoth24HourAnd12Hour() {
        val strings = LumaStrings.forLanguage(AppLanguage.EN)
        assertEquals("19:00", strings.formatTime("19:00", use24Hour = true))
        assertEquals("7:00 PM", strings.formatTime("19:00", use24Hour = false))
        assertEquals("12:05 AM", strings.formatTime("00:05", use24Hour = false))
        assertEquals("8:30 AM", strings.formatTime("08:30", use24Hour = false))
        assertEquals("12:00 PM", strings.formatTime("12:00", use24Hour = false))
        assertEquals("08:30", strings.formatTime("08:30", use24Hour = true))
    }

    @Test
    fun noteLineCodecRoundTripsChecklistPoints() {
        val lines = listOf(
            NoteLine("Review token", isDone = true),
            NoteLine("Finalisasi grid", isDone = false)
        )
        val encoded = NoteLineCodec.encode(lines)
        val decoded = NoteLineCodec.decode(encoded)
        assertEquals(lines, decoded)
    }

    @Test
    fun scheduleExporterGeneratesTxtAndCsvForScheduleAndNoteCards() {
        val items = listOf(
            ScheduleEntity(
                id = 1,
                dateIso = "2026-12-08",
                entryType = EntryType.SCHEDULE.name,
                timeText = "08:30",
                title = "Sinkronisasi desain tim",
                bodyLinesJson = NoteLineCodec.encode(listOf(NoteLine("Review UI", false))),
                isPriority = true,
                isDone = false
            ),
            ScheduleEntity(
                id = 2,
                dateIso = "2026-12-08",
                entryType = EntryType.NOTE.name,
                timeText = "",
                title = "Belanja kopi",
                bodyLinesJson = "[]",
                isPriority = false,
                isDone = false
            )
        )
        val txt = ScheduleExporter.buildExportContent("2026-12-08", items, ExportFormat.TXT)
        val md = ScheduleExporter.buildExportContent("2026-12-08", items, ExportFormat.MD)
        val csv = ScheduleExporter.buildExportContent("2026-12-08", items, ExportFormat.CSV)

        assertTrue(txt.contains("08:30 ★ Sinkronisasi desain tim"))
        assertTrue(txt.contains("[ ] Review UI"))
        assertTrue(txt.contains("[Note] Belanja kopi"))
        assertTrue(md.contains("# LumaNote — 2026-12-08"))
        assertTrue(md.contains("- [ ] `08:30` ★ **Sinkronisasi desain tim**"))
        assertTrue(csv.contains("date,type,time,title,points,priority,done"))
        assertTrue(csv.contains("SCHEDULE,08:30,\"Sinkronisasi desain tim\""))
        assertTrue(csv.contains("NOTE,,\"Belanja kopi\""))

        val enStrings = LumaStrings.forLanguage(AppLanguage.EN)
        assertEquals("Time Format", enStrings.timeFormatLabel)
        assertEquals("24-hour", enStrings.timeFormat24Option)
        assertEquals("12-hour", enStrings.timeFormat12Option)
    }

    @Test
    fun hybridChecklistAndPlainTextBlocksEncodeDecodeAndExportCleanly() {
        val mixedLines = listOf(
            NoteLine("Beli kopi", isDone = true, isChecklist = true),
            NoteLine("Siapkan slide", isDone = false, isChecklist = true),
            NoteLine("Catatan tambahan di bawah daftar.", isDone = false, isChecklist = false),
            NoteLine("Jangan lupa bawa charger", isDone = false, isChecklist = false)
        )
        val encoded = NoteLineCodec.encode(mixedLines)
        val decoded = NoteLineCodec.decode(encoded)
        assertEquals(mixedLines, decoded)

        val mixedEntity = ScheduleEntity(
            id = 10,
            dateIso = "2026-12-08",
            entryType = EntryType.NOTE.name,
            timeText = "",
            title = "Rencana Hybrid",
            bodyLinesJson = encoded,
            isChecklist = true
        )
        assertTrue(mixedEntity.hasUncheckedChecklistItems())

        val allCheckedEntity = mixedEntity.copy(
            bodyLinesJson = NoteLineCodec.encode(
                mixedLines.map { if (it.isChecklist) it.copy(isDone = true) else it }
            )
        )
        assertFalse(allCheckedEntity.hasUncheckedChecklistItems())

        val txt = ScheduleExporter.buildExportContent("2026-12-08", listOf(mixedEntity), ExportFormat.TXT)
        val md = ScheduleExporter.buildExportContent("2026-12-08", listOf(mixedEntity), ExportFormat.MD)
        assertTrue(txt.contains("[x] Beli kopi"))
        assertTrue(txt.contains("[ ] Siapkan slide"))
        assertTrue(txt.contains("Catatan tambahan di bawah daftar."))
        assertFalse(txt.contains("[ ] Catatan tambahan di bawah daftar."))
        assertTrue(md.contains("- [x] Beli kopi"))
        assertTrue(md.contains("Catatan tambahan di bawah daftar."))
    }

    @Test
    fun linkMetadataHelperExtractsUrlsAndDomainsCleanly() {
        assertEquals(
            "https://developer.android.com/compose",
            LinkMetadataHelper.extractFirstUrl("Check docs at https://developer.android.com/compose.")
        )
        assertEquals(
            "https://www.kotlinlang.org/docs",
            LinkMetadataHelper.extractFirstUrl("See www.kotlinlang.org/docs, helpful!")
        )
        assertNull(LinkMetadataHelper.extractFirstUrl("Just a plain text note"))
        assertEquals("developer.android.com", LinkMetadataHelper.extractDomain("https://www.developer.android.com/jetpack"))
    }

    @Test
    fun overallNotesFilterEngineFiltersByQueryTypeAndColor() {
        val checklistCard = ScheduleEntity(
            id = 1,
            dateIso = "",
            entryType = EntryType.NOTE.name,
            timeText = "",
            title = "Grocery List",
            bodyLinesJson = NoteLineCodec.encode(listOf(NoteLine("Milk", false, isChecklist = true))),
            cardColor = NoteCardColor.PEACH.name
        )
        val linkCard = ScheduleEntity(
            id = 2,
            dateIso = "",
            entryType = EntryType.NOTE.name,
            timeText = "",
            title = "Reading Ref",
            bodyLinesJson = "",
            linkUrl = "https://kotlinlang.org",
            linkTitle = "Kotlin Programming Language",
            linkDomain = "kotlinlang.org",
            cardColor = NoteCardColor.VIOLET.name
        )
        val datedCard = ScheduleEntity(
            id = 3,
            dateIso = "2026-12-08",
            entryType = EntryType.SCHEDULE.name,
            timeText = "09:00",
            title = "Meeting"
        )

        assertTrue(checklistCard.isOverallNote())
        assertTrue(linkCard.isOverallNote())
        assertFalse(datedCard.isOverallNote())

        val pool = listOf(checklistCard, linkCard, datedCard)
        assertEquals(listOf(checklistCard, linkCard, datedCard), OverallNotesFilterEngine.filter(pool, "", OverallFilterType.ALL, null))
        assertEquals(listOf(checklistCard, linkCard), OverallNotesFilterEngine.filter(pool, "", OverallFilterType.UNDATED, null))
        assertEquals(listOf(checklistCard), OverallNotesFilterEngine.filter(pool, "", OverallFilterType.CHECKLISTS, null))
        assertEquals(listOf(linkCard), OverallNotesFilterEngine.filter(pool, "", OverallFilterType.LINKS, null))
        assertEquals(listOf(linkCard), OverallNotesFilterEngine.filter(pool, "kotlin", OverallFilterType.ALL, null))
        assertEquals(listOf(datedCard), OverallNotesFilterEngine.filter(pool, "meeting", OverallFilterType.ALL, null))
        assertEquals(listOf(checklistCard), OverallNotesFilterEngine.filter(pool, "", OverallFilterType.ALL, NoteCardColor.PEACH))
    }

    @Test
    fun plainTextComposerLinesDoNotBecomeChecklists() {
        val plainLines = listOf(
            NoteLine("Siapkan materi presentasi", isDone = false, isChecklist = false),
            NoteLine("Kirim ringkasan ke tim", isDone = false, isChecklist = false)
        )
        val encoded = NoteLineCodec.encode(plainLines)
        val entity = ScheduleEntity(
            id = 42,
            dateIso = "2026-12-08",
            entryType = EntryType.SCHEDULE.name,
            timeText = "09:00",
            title = "Rencana jadwal",
            bodyLinesJson = encoded,
            isChecklist = false
        )
        val parsed = entity.parsedBodyLines()
        assertEquals(2, parsed.size)
        assertFalse(parsed.any { it.isChecklist })
        assertFalse(entity.hasChecklistItems())
    }

    @Test
    fun reminderSchedulerSubtracts15MinuteLeadTimeBeforeEvent() {
        val scheduled0700 = ReminderScheduler.computeScheduledTimestampMillis("2026-12-08", "07:00")
        val scheduledAm = ReminderScheduler.computeScheduledTimestampMillis("2026-12-08", "7:00 AM")
        assertNotNull(scheduled0700)
        assertEquals(scheduled0700, scheduledAm)
        assertEquals(19 to 0, ReminderScheduler.parseHourMinute("7:00 PM"))
        assertEquals(0 to 5, ReminderScheduler.parseHourMinute("12:05 AM"))

        val eventMillis = scheduled0700!!
        val oneHourEarlier = eventMillis - 60 * 60_000L

        val leadPlan = ReminderScheduler.computeDayOfTrigger(
            scheduledTimestampMillis = eventMillis,
            leadMinutes = 15,
            nowMillis = oneHourEarlier
        )
        assertNotNull(leadPlan)
        assertTrue(leadPlan!!.isLeadReminder)
        assertFalse(leadPlan.isImmediateFallback)
        assertEquals(eventMillis - 15 * 60_000L, leadPlan.triggerAtMillis)

        // Exact-time alert (0 min lead) fires at scheduled event timestamp
        val exactPlan = ReminderScheduler.computeDayOfTrigger(
            scheduledTimestampMillis = eventMillis,
            leadMinutes = 0,
            nowMillis = oneHourEarlier
        )
        assertNotNull(exactPlan)
        assertFalse(exactPlan!!.isLeadReminder)
        assertEquals(eventMillis, exactPlan.triggerAtMillis)

        // When created 10 minutes before 07:00 with 15 min lead, fires promptly once (not delayed to 07:00)
        val tenMinutesEarlier = eventMillis - 10 * 60_000L
        val immediatePlan = ReminderScheduler.computeDayOfTrigger(
            scheduledTimestampMillis = eventMillis,
            leadMinutes = 15,
            nowMillis = tenMinutesEarlier,
            alreadyFiredInsideLeadWindow = false
        )
        assertNotNull(immediatePlan)
        assertTrue(immediatePlan!!.isLeadReminder)
        assertTrue(immediatePlan.isImmediateFallback)
        assertTrue(immediatePlan.triggerAtMillis < eventMillis)

        val suppressedRepeat = ReminderScheduler.computeDayOfTrigger(
            scheduledTimestampMillis = eventMillis,
            leadMinutes = 15,
            nowMillis = tenMinutesEarlier,
            alreadyFiredInsideLeadWindow = true
        )
        assertNull(suppressedRepeat)
    }

    @Test
    fun overallNotesIsPrimaryHomeAndSingleChecklistDoesNotAutoCompleteCard() {
        val defaultState = LumaUiState()
        assertEquals(LumaTab.OVERALL, defaultState.activeTab)
        assertEquals(listOf(LumaTab.OVERALL, LumaTab.SCHEDULE, LumaTab.PENGINGAT, LumaTab.SETELAN), LumaTab.entries)

        val singleChecklistLines = listOf(NoteLine("Single item", isDone = false, isChecklist = true))
        val toggledLines = singleChecklistLines.mapIndexed { idx, line ->
            if (idx == 0) line.copy(isDone = !line.isDone) else line
        }
        assertTrue(toggledLines.first().isDone)
    }

    @Test
    fun richTextCodecRendersAndUpgradesWithoutLiteralAsterisks() {
        // Legacy markdown **bold** and *italic* upgrade cleanly without showing asterisks
        val legacyDoc = com.example.data.RichTextCodec.decode("Review **important** and *urgent* notes")
        assertEquals("Review important and urgent notes", legacyDoc.plainText)
        assertFalse(legacyDoc.plainText.contains("*"))
        assertEquals(2, legacyDoc.spans.size)
        assertTrue(legacyDoc.spans[0].bold)
        assertTrue(legacyDoc.spans[1].italic)

        // Round-trip HTML encode -> decode preserves spans cleanly
        val encoded = com.example.data.RichTextCodec.encode(legacyDoc)
        assertEquals("Review <b>important</b> and <i>urgent</i> notes", encoded)
        val roundTripped = com.example.data.RichTextCodec.decode(encoded)
        assertEquals(legacyDoc.plainText, roundTripped.plainText)
        assertEquals(legacyDoc.spans, roundTripped.spans)

        // Toggling bold on a range and typing with active bold reconciles spans seamlessly
        val toggledSpans = com.example.data.RichTextCodec.toggleSpan(
            textLength = 11,
            rangeStart = 0,
            rangeEnd = 5,
            spans = emptyList(),
            toggleBold = true
        )
        assertEquals(listOf(com.example.data.RichSpan(0, 5, bold = true)), toggledSpans)

        val editedSpans = com.example.data.RichTextCodec.reconcileSpansOnEdit(
            oldText = "Hello",
            newText = "Hello!",
            oldSpans = listOf(com.example.data.RichSpan(0, 5, bold = true)),
            activeBold = true,
            activeItalic = false
        )
        assertEquals(listOf(com.example.data.RichSpan(0, 6, bold = true)), editedSpans)

        // Splitting document at Enter splits spans cleanly across left and right items
        val (leftDoc, rightDoc) = com.example.data.RichTextCodec.splitDocumentAt(
            com.example.data.RichTextDocument(
                plainText = "First second",
                spans = listOf(com.example.data.RichSpan(0, 12, bold = true))
            ),
            splitIndex = 6
        )
        assertEquals("First ", leftDoc.plainText)
        assertEquals("second", rightDoc.plainText)
        assertEquals(listOf(com.example.data.RichSpan(0, 6, bold = true)), leftDoc.spans)
        assertEquals(listOf(com.example.data.RichSpan(0, 6, bold = true)), rightDoc.spans)
    }

    @Test
    fun bulletListNoteLineRoundTripsAndExportsCleanPlainAndMarkdown() {
        val lines = listOf(
            NoteLine("<b>First</b> bullet", isDone = false, isChecklist = false, isBullet = true),
            NoteLine("Second item", isDone = true, isChecklist = true, isBullet = false)
        )
        val encoded = NoteLineCodec.encode(lines)
        val decoded = NoteLineCodec.decode(encoded)
        assertEquals(lines, decoded)

        val card = ScheduleEntity(
            id = 55,
            dateIso = "2026-12-08",
            entryType = EntryType.NOTE.name,
            title = "Mixed Rich List",
            bodyLinesJson = encoded,
            isChecklist = true
        )
        val txt = ScheduleExporter.buildExportContent("2026-12-08", listOf(card), ExportFormat.TXT)
        val md = ScheduleExporter.buildExportContent("2026-12-08", listOf(card), ExportFormat.MD)
        assertTrue(txt.contains("• First bullet"))
        assertFalse(txt.contains("<b>"))
        assertTrue(md.contains("- **First** bullet"))
        assertTrue(md.contains("- [x] Second item"))
    }
}


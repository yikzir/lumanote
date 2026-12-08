package com.example.ui

import com.example.data.AppLanguage
import com.example.data.ExportFormat
import com.example.data.LumaDate
import com.example.data.LumaYearMonth

data class LumaStrings(
    val language: AppLanguage,

    // Bottom Navigation
    val navNotes: String,
    val navOverall: String,
    val navSchedule: String,
    val navCalendar: String,
    val navReminder: String,
    val navSettings: String,

    // Greeting & Name Onboarding
    val namePromptTitle: String,
    val namePromptSubtitle: String,
    val namePromptPlaceholder: String,
    val namePromptSave: String,
    val namePromptSkip: String,
    val profileNameSetting: String,
    val profileNameEmpty: String,

    // Catatan Screen
    val filterAll: String,
    val filterPriority: String,
    val priorityCountSuffix: String,
    val notepadDaily: String,
    val shareAs: String,
    val exportCardTitle: String,
    val shareTxtLabel: String,
    val shareMdLabel: String,
    val shareJsonLabel: String,
    val shareCsvLabel: String,
    val copyClipboardLabel: String,
    val sendDialogTitle: String,
    val clearAllMenu: String,
    val clearConfirmTitle: String,
    val clearConfirmBodyPrefix: String,
    val clearConfirmAction: String,
    val cancelBtn: String,
    val deleteCardBtn: String,
    val modeSchedule: String,
    val modeNote: String,
    val titlePlaceholderSchedule: String,
    val titlePlaceholderNote: String,
    val pointsPlaceholder: String,
    val doneBtn: String,
    val saveBtn: String,
    val newCardCollapseHint: String,
    val pickTimeTitle: String,
    val editCardTitle: String,
    val newNoteTitle: String,
    val newScheduleTitle: String,
    val completedLabel: String,
    val priorityLabel: String,
    val noteBadge: String,
    val morePointsSuffix: String,
    val emptyDayAgenda: String,
    val defaultBadge: String,
    val clearToast: String,

    // Contextual Multi-Select & Pinned Sections
    val selectedSuffix: String,
    val pinAction: String,
    val unpinAction: String,
    val sendAction: String,
    val deleteAction: String,
    val pinnedSectionLabel: String,
    val othersSectionLabel: String,
    val copiedToast: String,
    val pinnedToast: String,
    val unpinnedToast: String,
    val deletedSelectedToast: String,

    // Keep-style Note Editor Toolbar
    val toolbarChecklist: String,
    val toolbarFormat: String,
    val toolbarColor: String,
    val toolbarUndo: String,
    val toolbarRedo: String,
    val addChecklistItem: String,
    val formatBold: String,
    val formatItalic: String,
    val formatHeading: String,
    val formatBullet: String,
    val addTextNoteHint: String,
    val markDoneConfirmTitle: String,
    val markDoneConfirmYes: String,
    val markDoneConfirmNo: String,

    // Kalender Screen
    val calendarSyncLabel: String,
    val calendarSyncOffLabel: String,
    val weekdaysShort: List<String>,
    val legendNotes: String,
    val legendPriority: String,
    val openNotesBtn: String,

    // Pengingat Screen
    val reminderSubtitle: String,
    val reminderTitle: String,
    val agendaBadgeSuffix: String,
    val nightNotifTitle: String,
    val nightNotifDesc: String,
    val tomorrowLabel: String,
    val noTomorrowAgenda: String,
    val disabledLabel: String,
    val dayOfNotifTitle: String,
    val dayOfNotifDesc: String,
    val leadChip0: String,
    val leadChip15: String,
    val leadChip30: String,
    val leadChip60: String,
    val leadExactLabel: String,
    val leadPreviewSuffix: String,
    val leadUnitMinutes: String,
    val leadUnitHour: String,
    val noPrioritySchedule: String,
    val notifPermissionBanner: String,
    val notifAllowBtn: String,
    val exactAlarmBanner: String,
    val exactAlarmBtn: String,

    // Setelan Screen
    val settingsBrand: String,
    val settingsSubtitle: String,
    val settingsTitle: String,
    val languageLabel: String,
    val notifAndReminder: String,
    val calendarSyncSetting: String,
    val soundAndHaptics: String,
    val defaultShareFormat: String,
    val timeFormatLabel: String,
    val timeFormat24Option: String,
    val timeFormat12Option: String,
    val timeFormat24Short: String,
    val timeFormat12Short: String,
    val appVersionLabel: String,

    // Overall Notes, Search & Filters
    val overallNotesTitle: String,
    val overallNotesSubtitle: String,
    val overallSearchPlaceholder: String,
    val overallEmptyState: String,
    val overallEmptyFilterState: String,
    val overallNewNoteHint: String,
    val scheduleSectionTitle: String,
    val scheduleSectionSubtitle: String,
    val scheduleNewHint: String,
    val filterChecklists: String,
    val filterLinks: String,
    val filterUndated: String,
    val undatedBadge: String,

    // Custom Night Alert Message & Time Picker
    val nightCustomMsgLabel: String,
    val nightCustomMsgPlaceholder: String,
    val resetBtn: String,
    val customTimeBtn: String,

    // Bidirectional Move & Link Preview
    val moveToScheduleAction: String,
    val moveToOverallAction: String,
    val moveToScheduleTitle: String,
    val scheduleDateLabel: String,
    val scheduleBtn: String,
    val todayChip: String,
    val tomorrowChip: String,
    val nextWeekChip: String,
    val movedToScheduleToast: String,
    val movedToOverallToast: String,
    val openLinkChooser: String,
    val linkPreviewLabel: String,
    val removeLinkCd: String,
    val cardMoreMenuCd: String,
    val markDoneAction: String,
    val markUndoneAction: String
) {
    fun formatTime(time24: String, use24Hour: Boolean): String {
        if (time24.isBlank()) return ""
        val parts = time24.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return time24
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return time24
        if (use24Hour) {
            return String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
        }
        val amPm = if (hour < 12) "AM" else "PM"
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return if (minute == 0) {
            "$hour12:00 $amPm"
        } else {
            String.format(java.util.Locale.US, "%d:%02d %s", hour12, minute, amPm)
        }
    }
    fun formatMarkDoneRemaining(count: Int, lang: AppLanguage): String {
        return if (lang == AppLanguage.ID) {
            "$count item daftar centang di kartu ini belum dicentang."
        } else {
            "$count unchecked checklist item${if (count == 1) "" else "s"} remaining."
        }
    }

    fun formatGreeting(hourOfDay: Int, userName: String, lang: AppLanguage): String {
        val greeting = if (lang == AppLanguage.EN) {
            when (hourOfDay) {
                in 5..11 -> "Good Morning"
                in 12..16 -> "Good Afternoon"
                in 17..20 -> "Good Evening"
                else -> "Good Night"
            }
        } else {
            when (hourOfDay) {
                in 5..10 -> "Selamat Pagi"
                in 11..14 -> "Selamat Siang"
                in 15..18 -> "Selamat Sore"
                else -> "Selamat Malam"
            }
        }
        val cleanName = userName.trim()
        return if (cleanName.isNotEmpty()) "$greeting, $cleanName!" else "$greeting!"
    }

    fun formatShortDate(date: LumaDate, lang: AppLanguage): String {
        val dayNames = if (lang == AppLanguage.ID) {
            listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        } else {
            listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        }
        val monthShort = if (lang == AppLanguage.ID) {
            listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        } else {
            listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        }
        val dow = dayNames[date.dayOfWeekIndex()]
        val mon = monthShort[(date.month - 1).coerceIn(0, 11)]
        return if (lang == AppLanguage.ID) {
            "$dow, ${date.day} $mon"
        } else {
            "$dow, $mon ${date.day}"
        }
    }

    fun formatCompactDate(dateIso: String): String {
        if (dateIso.isBlank()) return ""
        val date = LumaDate.fromIso(dateIso)
        val monthShort = if (language == AppLanguage.ID) {
            listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        } else {
            listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        }
        val mon = monthShort[(date.month - 1).coerceIn(0, 11)]
        return if (language == AppLanguage.ID) "${date.day} $mon" else "$mon ${date.day}"
    }

    fun formatMonthYear(ym: LumaYearMonth, lang: AppLanguage): String {
        val months = if (lang == AppLanguage.ID) {
            listOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )
        } else {
            listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
        }
        return "${months[(ym.month - 1).coerceIn(0, 11)]} ${ym.year}"
    }

    fun formatShareToast(format: ExportFormat, lang: AppLanguage): String {
        return if (lang == AppLanguage.ID) {
            "Catatan disiapkan sebagai .${format.extension}"
        } else {
            "Note prepared as .${format.extension}"
        }
    }

    fun formatLeadChip(minutes: Int): String = when (minutes) {
        0 -> leadChip0
        15 -> leadChip15
        30 -> leadChip30
        else -> leadChip60
    }

    fun formatLeadLabel(minutes: Int): String = when (minutes) {
        0 -> leadExactLabel
        15 -> "15 $leadUnitMinutes $leadPreviewSuffix"
        30 -> "30 $leadUnitMinutes $leadPreviewSuffix"
        else -> "1 $leadUnitHour $leadPreviewSuffix"
    }

    companion object {
        fun forLanguage(lang: AppLanguage): LumaStrings = when (lang) {
            AppLanguage.ID -> LumaStrings(
                language = AppLanguage.ID,
                navNotes = "Catatan",
                navOverall = "Catatan",
                navSchedule = "Jadwal",
                navCalendar = "Kalender",
                navReminder = "Pengingat",
                navSettings = "Setelan",
                namePromptTitle = "Boleh kupanggil siapa?",
                namePromptSubtitle = "Nama panggilanmu akan tampil di sapaan harian LumaNote.",
                namePromptPlaceholder = "Contoh: Rizky",
                namePromptSave = "Mulai",
                namePromptSkip = "Nanti saja",
                profileNameSetting = "Nama Panggilan",
                profileNameEmpty = "Atur nama",
                filterAll = "Semua",
                filterPriority = "Prioritas",
                priorityCountSuffix = "prioritas",
                notepadDaily = "Notepad Harian",
                shareAs = "Bagikan sebagai",
                exportCardTitle = "Ekspor Kartu Ini",
                shareTxtLabel = "Teks Biasa",
                shareMdLabel = "Markdown",
                shareJsonLabel = "Data JSON",
                shareCsvLabel = "Tabel CSV",
                copyClipboardLabel = "Salin ke Clipboard",
                sendDialogTitle = "Pilih Format Kirim",
                clearAllMenu = "Hapus Semua Catatan",
                clearConfirmTitle = "Hapus Semua Catatan?",
                clearConfirmBodyPrefix = "Semua kartu catatan & jadwal untuk",
                clearConfirmAction = "Hapus Semua",
                cancelBtn = "Batal",
                deleteCardBtn = "Hapus Kartu",
                modeSchedule = "Jadwal",
                modeNote = "Catatan",
                titlePlaceholderSchedule = "Tulis rencana jadwal...",
                titlePlaceholderNote = "Tulis judul atau catatan...",
                pointsPlaceholder = "Tambah catatan atau detail...",
                doneBtn = "Selesai",
                saveBtn = "Simpan",
                newCardCollapseHint = "Tulis catatan atau jadwal baru...",
                pickTimeTitle = "Pilih Jam Jadwal",
                editCardTitle = "Edit Kartu",
                newNoteTitle = "Catatan Baru",
                newScheduleTitle = "Jadwal Baru",
                completedLabel = "Selesai",
                priorityLabel = "Prioritas",
                noteBadge = "Catatan",
                morePointsSuffix = "poin lagi",
                emptyDayAgenda = "Belum ada kartu catatan atau jadwal.",
                defaultBadge = "Default",
                clearToast = "Semua catatan hari ini telah dihapus",
                selectedSuffix = "dipilih",
                pinAction = "Sematkan",
                unpinAction = "Lepas sematan",
                sendAction = "Kirim",
                deleteAction = "Hapus",
                pinnedSectionLabel = "Disematkan",
                othersSectionLabel = "Lainnya",
                copiedToast = "Catatan disalin ke clipboard",
                pinnedToast = "Kartu disematkan",
                unpinnedToast = "Sematan dilepas",
                deletedSelectedToast = "Kartu terpilih dihapus",
                toolbarChecklist = "Daftar Centang",
                toolbarFormat = "Format Teks",
                toolbarColor = "Warna Kartu",
                toolbarUndo = "Urungkan",
                toolbarRedo = "Ulangi",
                addChecklistItem = "Tambah item",
                formatBold = "Tebal",
                formatItalic = "Miring",
                formatHeading = "Judul",
                formatBullet = "Poin",
                addTextNoteHint = "Tulis catatan teks biasa...",
                markDoneConfirmTitle = "Centang semua item di catatan ini juga?",
                markDoneConfirmYes = "Ya, centang semua",
                markDoneConfirmNo = "Tidak, biarkan",
                calendarSyncLabel = "Google Calendar Sync",
                calendarSyncOffLabel = "Kalender Lokal",
                weekdaysShort = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"),
                legendNotes = "Catatan",
                legendPriority = "Prioritas",
                openNotesBtn = "Buka Catatan",
                reminderSubtitle = "Sistem Otomatis",
                reminderTitle = "Pengingat",
                agendaBadgeSuffix = "Agenda",
                nightNotifTitle = "Notif Malam (H-1)",
                nightNotifDesc = "Rekap jadwal besok",
                tomorrowLabel = "Besok",
                noTomorrowAgenda = "Belum ada jadwal untuk besok.",
                disabledLabel = "Nonaktif",
                dayOfNotifTitle = "Notif Hari H",
                dayOfNotifDesc = "Pengingat sebelum acara",
                leadChip0 = "Tepat",
                leadChip15 = "-15m",
                leadChip30 = "-30m",
                leadChip60 = "-1j",
                leadExactLabel = "Tepat waktu · Prioritas",
                leadPreviewSuffix = "lagi · Prioritas",
                leadUnitMinutes = "mnt",
                leadUnitHour = "jam",
                noPrioritySchedule = "Belum ada jadwal prioritas",
                notifPermissionBanner = "Izinkan notifikasi agar pengingat masuk ke bilah status HP.",
                notifAllowBtn = "Izinkan",
                exactAlarmBanner = "Izinkan alarm tepat waktu agar pengingat -15 mnt tidak terlambat.",
                exactAlarmBtn = "Atur",
                settingsBrand = "LumaNote",
                settingsSubtitle = "Preferensi Aplikasi",
                settingsTitle = "Pengaturan",
                languageLabel = "Bahasa",
                notifAndReminder = "Notifikasi & Pengingat",
                calendarSyncSetting = "Sinkronisasi Kalender",
                soundAndHaptics = "Suara & Getar",
                defaultShareFormat = "Format Bagikan Default",
                timeFormatLabel = "Format Waktu",
                timeFormat24Option = "24-hour",
                timeFormat12Option = "12-hour",
                timeFormat24Short = "24h",
                timeFormat12Short = "12h",
                appVersionLabel = "Versi Aplikasi",
                overallNotesTitle = "Semua Catatan",
                overallNotesSubtitle = "Seluruh Catatan & Jadwal",
                overallSearchPlaceholder = "Cari judul, isi, atau tautan...",
                overallEmptyState = "Belum ada catatan. Ketuk Buat Catatan untuk mulai menulis.",
                overallEmptyFilterState = "Tidak ada catatan yang cocok dengan pencarian atau filter ini.",
                overallNewNoteHint = "Buat Catatan",
                scheduleSectionTitle = "Jadwal",
                scheduleSectionSubtitle = "Linimasa & Kalender",
                scheduleNewHint = "Buat Jadwal",
                filterChecklists = "Daftar Centang",
                filterLinks = "Tautan",
                filterUndated = "Bebas Tanggal",
                undatedBadge = "Bebas Tanggal",
                nightCustomMsgLabel = "Pesan Kustom Notif Malam",
                nightCustomMsgPlaceholder = "Opsional: tulis pesan pengingat malam versimu...",
                resetBtn = "Reset",
                customTimeBtn = "Waktu Kustom",
                moveToScheduleAction = "Hubungkan ke Jadwal",
                moveToOverallAction = "Pindah ke Semua Catatan",
                moveToScheduleTitle = "Hubungkan ke Jadwal",
                scheduleDateLabel = "Tanggal Jadwal",
                scheduleBtn = "Jadwalkan",
                todayChip = "Hari Ini",
                tomorrowChip = "Besok",
                nextWeekChip = "+7 Hari",
                movedToScheduleToast = "Terhubung ke Jadwal",
                movedToOverallToast = "Dipindahkan ke Semua Catatan",
                openLinkChooser = "Buka di...",
                linkPreviewLabel = "Pratinjau Tautan",
                removeLinkCd = "Hapus tautan",
                cardMoreMenuCd = "Opsi kartu",
                markDoneAction = "Tandai Selesai",
                markUndoneAction = "Batalkan Selesai"
            )

            AppLanguage.EN -> LumaStrings(
                language = AppLanguage.EN,
                navNotes = "Notes",
                navOverall = "Overall Notes",
                navSchedule = "Schedule",
                navCalendar = "Calendar",
                navReminder = "Reminders",
                navSettings = "Settings",
                namePromptTitle = "What should I call you?",
                namePromptSubtitle = "Your name will personalize your daily greeting in LumaNote.",
                namePromptPlaceholder = "e.g., Rizky",
                namePromptSave = "Continue",
                namePromptSkip = "Skip",
                profileNameSetting = "Display Name",
                profileNameEmpty = "Set name",
                filterAll = "All",
                filterPriority = "Priority",
                priorityCountSuffix = "priority",
                notepadDaily = "Daily Notepad",
                shareAs = "Share as",
                exportCardTitle = "Export This Card",
                shareTxtLabel = "Plain Text",
                shareMdLabel = "Markdown",
                shareJsonLabel = "JSON Data",
                shareCsvLabel = "CSV Table",
                copyClipboardLabel = "Copy to Clipboard",
                sendDialogTitle = "Send As",
                clearAllMenu = "Clear All Notes",
                clearConfirmTitle = "Clear All Notes?",
                clearConfirmBodyPrefix = "All note & schedule cards for",
                clearConfirmAction = "Clear All",
                cancelBtn = "Cancel",
                deleteCardBtn = "Delete Card",
                modeSchedule = "Schedule",
                modeNote = "Note",
                titlePlaceholderSchedule = "Write schedule plan...",
                titlePlaceholderNote = "Write title or quick note...",
                pointsPlaceholder = "Add note or details...",
                doneBtn = "Done",
                saveBtn = "Save",
                newCardCollapseHint = "Write a new note or schedule...",
                pickTimeTitle = "Select Schedule Time",
                editCardTitle = "Edit Card",
                newNoteTitle = "New Note",
                newScheduleTitle = "New Schedule",
                completedLabel = "Done",
                priorityLabel = "Priority",
                noteBadge = "Note",
                morePointsSuffix = "more",
                emptyDayAgenda = "No notes or schedules yet.",
                defaultBadge = "Default",
                clearToast = "Cleared all notes for this date",
                selectedSuffix = "selected",
                pinAction = "Pin",
                unpinAction = "Unpin",
                sendAction = "Send",
                deleteAction = "Delete",
                pinnedSectionLabel = "Pinned",
                othersSectionLabel = "Others",
                copiedToast = "Copied note to clipboard",
                pinnedToast = "Pinned selection",
                unpinnedToast = "Unpinned selection",
                deletedSelectedToast = "Deleted selected cards",
                toolbarChecklist = "Checklist",
                toolbarFormat = "Formatting",
                toolbarColor = "Background",
                toolbarUndo = "Undo",
                toolbarRedo = "Redo",
                addChecklistItem = "List item",
                formatBold = "Bold",
                formatItalic = "Italic",
                formatHeading = "Heading",
                formatBullet = "Bullet",
                addTextNoteHint = "Write plain text notes...",
                markDoneConfirmTitle = "Check all items in this note as well?",
                markDoneConfirmYes = "Yes, check all",
                markDoneConfirmNo = "No, keep as is",
                calendarSyncLabel = "Google Calendar Sync",
                calendarSyncOffLabel = "Local Calendar",
                weekdaysShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
                legendNotes = "Notes",
                legendPriority = "Priority",
                openNotesBtn = "Open Notes",
                reminderSubtitle = "Automated System",
                reminderTitle = "Reminders",
                agendaBadgeSuffix = "Agenda",
                nightNotifTitle = "Night Alert (D-1)",
                nightNotifDesc = "Tomorrow schedule recap",
                tomorrowLabel = "Tomorrow",
                noTomorrowAgenda = "No schedules for tomorrow yet.",
                disabledLabel = "Off",
                dayOfNotifTitle = "Day-of Alert",
                dayOfNotifDesc = "Reminder before event",
                leadChip0 = "On time",
                leadChip15 = "-15m",
                leadChip30 = "-30m",
                leadChip60 = "-1h",
                leadExactLabel = "On time · Priority",
                leadPreviewSuffix = "left · Priority",
                leadUnitMinutes = "min",
                leadUnitHour = "hr",
                noPrioritySchedule = "No priority schedules yet",
                notifPermissionBanner = "Allow notifications so reminders appear in your phone's notification bar.",
                notifAllowBtn = "Allow",
                exactAlarmBanner = "Allow exact alarms so -15 min reminders fire right on time.",
                exactAlarmBtn = "Allow",
                settingsBrand = "LumaNote",
                settingsSubtitle = "App Preferences",
                settingsTitle = "Settings",
                languageLabel = "Language",
                notifAndReminder = "Notifications & Reminders",
                calendarSyncSetting = "Calendar Sync",
                soundAndHaptics = "Sound & Haptics",
                defaultShareFormat = "Default Share Format",
                timeFormatLabel = "Time Format",
                timeFormat24Option = "24-hour",
                timeFormat12Option = "12-hour",
                timeFormat24Short = "24h",
                timeFormat12Short = "12h",
                appVersionLabel = "App Version",
                overallNotesTitle = "Overall Notes",
                overallNotesSubtitle = "All Notes & Schedules",
                overallSearchPlaceholder = "Search titles, notes, or links...",
                overallEmptyState = "No notes yet. Tap Create Note to start writing.",
                overallEmptyFilterState = "No notes match this search or filter.",
                overallNewNoteHint = "Create Note",
                scheduleSectionTitle = "Schedule",
                scheduleSectionSubtitle = "Timeline & Calendar",
                scheduleNewHint = "Add Schedule",
                filterChecklists = "Checklists",
                filterLinks = "Links",
                filterUndated = "Undated",
                undatedBadge = "Undated",
                nightCustomMsgLabel = "Custom Night Alert Message",
                nightCustomMsgPlaceholder = "Optional: write your own night reminder note...",
                resetBtn = "Reset",
                customTimeBtn = "Custom Time",
                moveToScheduleAction = "Connect to Schedule",
                moveToOverallAction = "Move to Overall Notes",
                moveToScheduleTitle = "Connect to Schedule",
                scheduleDateLabel = "Schedule Date",
                scheduleBtn = "Schedule",
                todayChip = "Today",
                tomorrowChip = "Tomorrow",
                nextWeekChip = "+7 Days",
                movedToScheduleToast = "Connected to Schedule",
                movedToOverallToast = "Moved to Overall Notes",
                openLinkChooser = "Open in...",
                linkPreviewLabel = "Link Preview",
                removeLinkCd = "Remove link",
                cardMoreMenuCd = "Card options",
                markDoneAction = "Mark as Done",
                markUndoneAction = "Mark Undone"
            )
        }
    }
}

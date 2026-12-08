package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.EntryType
import com.example.data.ExportFormat
import com.example.data.LinkMetadataHelper
import com.example.data.LumaDatabase
import com.example.data.LumaDate
import com.example.data.LumaRepository
import com.example.data.LumaYearMonth
import com.example.data.NoteCardColor
import com.example.data.NoteLine
import com.example.data.NoteLineCodec
import com.example.data.RichTextCodec
import com.example.data.ScheduleEntity
import com.example.data.SettingsPreferences
import com.example.export.ScheduleExporter
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LumaTab {
    OVERALL,
    SCHEDULE,
    PENGINGAT,
    SETELAN
}

enum class ScheduleFilter {
    ALL,
    PRIORITY
}

enum class OverallFilterType {
    ALL,
    UNDATED,
    CHECKLISTS,
    LINKS
}

data class DayMarkers(
    val hasRegular: Boolean = false,
    val hasPriority: Boolean = false
)

data class ComposerState(
    val isExpanded: Boolean = true,
    val mode: EntryType = EntryType.SCHEDULE,
    val timeText: String = "09:00",
    val title: String = "",
    val pointsText: String = "",
    val isPriority: Boolean = false
)

data class OverallComposerState(
    val isExpanded: Boolean = false,
    val title: String = "",
    val pointsText: String = "",
    val isPriority: Boolean = false
)

data class LumaUiState(
    val activeTab: LumaTab = LumaTab.OVERALL,
    val selectedDate: LumaDate = LumaDate.today(),
    val displayedMonth: LumaYearMonth = LumaYearMonth.current(),
    val filter: ScheduleFilter = ScheduleFilter.ALL,
    val composer: ComposerState = ComposerState(),
    val overallComposer: OverallComposerState = OverallComposerState(),
    val overallSearchQuery: String = "",
    val overallFilterType: OverallFilterType = OverallFilterType.ALL,
    val overallColorFilter: NoteCardColor? = null,
    val editingCard: ScheduleEntity? = null,
    val movingCardToSchedule: ScheduleEntity? = null,
    val pendingCompletionCard: ScheduleEntity? = null,
    val selectedCardIds: Set<Long> = emptySet(),
    val showBatchShareFormatDialog: Boolean = false,
    val showClearConfirmDialog: Boolean = false,
    val showNameEditDialog: Boolean = false,
    val settingsLoaded: Boolean = false,
    val allSchedules: List<ScheduleEntity> = emptyList(),
    val selectedDateSchedules: List<ScheduleEntity> = emptyList(),
    val filteredSchedules: List<ScheduleEntity> = emptyList(),
    val overallNotes: List<ScheduleEntity> = emptyList(),
    val filteredOverallNotes: List<ScheduleEntity> = emptyList(),
    val overallUsedColors: List<NoteCardColor> = emptyList(),
    val selectedDatePriorityCount: Int = 0,
    val markersByDateIso: Map<String, DayMarkers> = emptyMap(),
    val tomorrowSchedules: List<ScheduleEntity> = emptyList(),
    val nextPrioritySchedule: ScheduleEntity? = null,
    val settings: AppSettings = AppSettings(),
    val feedbackToast: String? = null
)

object OverallNotesFilterEngine {
    fun filter(
        notes: List<ScheduleEntity>,
        query: String,
        filterType: OverallFilterType,
        colorFilter: NoteCardColor?
    ): List<ScheduleEntity> {
        val q = query.trim().lowercase()
        return notes.filter { card ->
            val typeOk = when (filterType) {
                OverallFilterType.ALL -> true
                OverallFilterType.UNDATED -> card.isOverallNote()
                OverallFilterType.CHECKLISTS -> card.hasChecklistItems()
                OverallFilterType.LINKS -> card.hasAttachedLink()
            }
            val colorOk = colorFilter == null || card.parsedCardColor() == colorFilter
            val queryOk = if (q.isEmpty()) {
                true
            } else {
                card.title.lowercase().contains(q) ||
                    card.dateIso.lowercase().contains(q) ||
                    card.linkUrl.lowercase().contains(q) ||
                    card.linkDomain.lowercase().contains(q) ||
                    card.linkTitle.lowercase().contains(q) ||
                    card.parsedBodyLines().any { RichTextCodec.toPlainText(it.text).lowercase().contains(q) }
            }
            typeOk && colorOk && queryOk
        }
    }
}

class LumaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LumaRepository(
        scheduleDao = LumaDatabase.getInstance(application).scheduleDao(),
        settingsPreferences = SettingsPreferences(application)
    )

    private val activeTab = MutableStateFlow(LumaTab.OVERALL)
    private val selectedDate = MutableStateFlow(LumaDate.today())
    private val displayedMonth = MutableStateFlow(LumaYearMonth.current())
    private val filter = MutableStateFlow(ScheduleFilter.ALL)
    private val composerState = MutableStateFlow(ComposerState())
    private val overallComposerState = MutableStateFlow(OverallComposerState())
    private val overallSearchQuery = MutableStateFlow("")
    private val overallFilterType = MutableStateFlow(OverallFilterType.ALL)
    private val overallColorFilter = MutableStateFlow<NoteCardColor?>(null)
    private val editingCard = MutableStateFlow<ScheduleEntity?>(null)
    private val movingCardToSchedule = MutableStateFlow<ScheduleEntity?>(null)
    private val pendingCompletionCard = MutableStateFlow<ScheduleEntity?>(null)
    private val selectedCardIds = MutableStateFlow<Set<Long>>(emptySet())
    private val showBatchShareFormatDialog = MutableStateFlow(false)
    private val showClearConfirmDialog = MutableStateFlow(false)
    private val showNameEditDialog = MutableStateFlow(false)
    private val initialNamePromptHandled = MutableStateFlow(false)
    private val feedbackToast = MutableStateFlow<String?>(null)

    private val effectiveSettingsFlow = combine(
        repository.settings,
        initialNamePromptHandled
    ) { settings, handled ->
        if (handled && !settings.hasPromptedName) {
            settings.copy(hasPromptedName = true)
        } else {
            settings
        }
    }

    private data class NavSlice(
        val activeTab: LumaTab,
        val selectedDate: LumaDate,
        val displayedMonth: LumaYearMonth,
        val filter: ScheduleFilter,
        val composer: ComposerState
    )

    private data class OverallSlice(
        val composer: OverallComposerState,
        val searchQuery: String,
        val filterType: OverallFilterType,
        val colorFilter: NoteCardColor?
    )

    private data class DialogSlice(
        val pendingCompletionCard: ScheduleEntity?,
        val showBatchShareDialog: Boolean,
        val showClearConfirmDialog: Boolean,
        val showNameEditDialog: Boolean
    )

    private data class ModalSlice(
        val editingCard: ScheduleEntity?,
        val movingCardToSchedule: ScheduleEntity?,
        val selectedIds: Set<Long>,
        val dialogs: DialogSlice,
        val feedbackToast: String?
    )

    private val navSliceFlow = combine(
        activeTab,
        selectedDate,
        displayedMonth,
        filter,
        composerState
    ) { tab, date, month, flt, comp ->
        NavSlice(tab, date, month, flt, comp)
    }

    private val overallSliceFlow = combine(
        overallComposerState,
        overallSearchQuery,
        overallFilterType,
        overallColorFilter
    ) { comp, query, flt, clr ->
        OverallSlice(comp, query, flt, clr)
    }

    private val dialogSliceFlow = combine(
        pendingCompletionCard,
        showBatchShareFormatDialog,
        showClearConfirmDialog,
        showNameEditDialog
    ) { pendingComplete, batchShare, clearDlg, nameDlg ->
        DialogSlice(pendingComplete, batchShare, clearDlg, nameDlg)
    }

    private val modalSliceFlow = combine(
        editingCard,
        movingCardToSchedule,
        selectedCardIds,
        dialogSliceFlow,
        feedbackToast
    ) { edit, moving, selected, dialogs, toast ->
        ModalSlice(
            editingCard = edit,
            movingCardToSchedule = moving,
            selectedIds = selected,
            dialogs = dialogs,
            feedbackToast = toast
        )
    }

    val uiState: StateFlow<LumaUiState> = combine(
        navSliceFlow,
        overallSliceFlow,
        modalSliceFlow,
        repository.allSchedules,
        effectiveSettingsFlow
    ) { nav, overall, modal, schedules, settings ->
        val selectedIso = nav.selectedDate.toIso()
        val forSelected = schedules.filter { it.dateIso == selectedIso }
        val filtered = if (nav.filter == ScheduleFilter.PRIORITY) {
            forSelected.filter { it.isPriority }
        } else {
            forSelected
        }

        val overallNotes = schedules
        val usedColors = overallNotes
            .map { it.parsedCardColor() }
            .filter { it != NoteCardColor.DEFAULT }
            .distinct()
        val activeColorFilter = overall.colorFilter?.takeIf { it in usedColors }
        val filteredOverall = OverallNotesFilterEngine.filter(
            notes = overallNotes,
            query = overall.searchQuery,
            filterType = overall.filterType,
            colorFilter = activeColorFilter
        )

        val markers = schedules
            .filter { it.dateIso.isNotBlank() }
            .groupBy { it.dateIso }
            .mapValues { (_, list) ->
                DayMarkers(
                    hasRegular = list.any { !it.isPriority },
                    hasPriority = list.any { it.isPriority }
                )
            }

        val allSchedulePlans = schedules
            .filter { it.dateIso.isNotBlank() && it.parsedEntryType() == EntryType.SCHEDULE }
            .sortedWith(compareBy<ScheduleEntity> { it.dateIso }.thenBy { it.timeText })

        val selectedPlans = forSelected
            .filter { it.parsedEntryType() == EntryType.SCHEDULE }
            .sortedBy { it.timeText }

        val nextIso = nav.selectedDate.plusDays(1).toIso()
        val tomorrowPlans = allSchedulePlans.filter { it.dateIso == nextIso && !it.isDone }

        val nextPriority = selectedPlans.firstOrNull { it.isPriority && !it.isDone }
            ?: selectedPlans.firstOrNull { !it.isDone }
            ?: allSchedulePlans.firstOrNull { it.isPriority && !it.isDone }
            ?: allSchedulePlans.firstOrNull { !it.isDone }

        val activeSelectableIds = if (nav.activeTab == LumaTab.OVERALL) {
            overallNotes.map { it.id }.toSet()
        } else {
            forSelected.map { it.id }.toSet()
        }

        LumaUiState(
            activeTab = nav.activeTab,
            selectedDate = nav.selectedDate,
            displayedMonth = nav.displayedMonth,
            filter = nav.filter,
            composer = nav.composer,
            overallComposer = overall.composer,
            overallSearchQuery = overall.searchQuery,
            overallFilterType = overall.filterType,
            overallColorFilter = activeColorFilter,
            editingCard = modal.editingCard,
            movingCardToSchedule = modal.movingCardToSchedule,
            pendingCompletionCard = modal.dialogs.pendingCompletionCard,
            selectedCardIds = modal.selectedIds.intersect(activeSelectableIds),
            showBatchShareFormatDialog = modal.dialogs.showBatchShareDialog,
            showClearConfirmDialog = modal.dialogs.showClearConfirmDialog,
            showNameEditDialog = modal.dialogs.showNameEditDialog,
            settingsLoaded = true,
            allSchedules = schedules,
            selectedDateSchedules = forSelected,
            filteredSchedules = filtered,
            overallNotes = overallNotes,
            filteredOverallNotes = filteredOverall,
            overallUsedColors = usedColors,
            selectedDatePriorityCount = forSelected.count { it.isPriority },
            markersByDateIso = markers,
            tomorrowSchedules = tomorrowPlans,
            nextPrioritySchedule = nextPriority,
            settings = settings,
            feedbackToast = modal.feedbackToast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LumaUiState()
    )

    init {
        viewModelScope.launch {
            combine(repository.allSchedules, repository.settings) { schedules, settings ->
                schedules to settings
            }.collect { (schedules, settings) ->
                ReminderScheduler.syncAlarms(
                    context = getApplication(),
                    settings = settings,
                    allSchedules = schedules
                )
            }
        }
    }

    fun selectTab(tab: LumaTab) {
        selectedCardIds.value = emptySet()
        showBatchShareFormatDialog.value = false
        activeTab.value = tab
    }

    fun selectDate(date: LumaDate) {
        selectedCardIds.value = emptySet()
        showBatchShareFormatDialog.value = false
        selectedDate.value = date
        displayedMonth.value = LumaYearMonth(date.year, date.month)
    }

    fun openNotesForSelectedDate() {
        activeTab.value = LumaTab.SCHEDULE
    }

    fun previousMonth() {
        displayedMonth.value = displayedMonth.value.previousMonth()
    }

    fun nextMonth() {
        displayedMonth.value = displayedMonth.value.nextMonth()
    }

    fun setFilter(newFilter: ScheduleFilter) {
        filter.value = newFilter
    }

    // Overall Notes Search & Filters
    fun setOverallSearchQuery(query: String) {
        overallSearchQuery.value = query
    }

    fun setOverallFilterType(type: OverallFilterType) {
        overallFilterType.value = type
    }

    fun setOverallColorFilter(color: NoteCardColor?) {
        overallColorFilter.value = if (overallColorFilter.value == color) null else color
    }

    // Overall Quick Composer Controls
    fun expandOverallComposer(expanded: Boolean = true) {
        overallComposerState.value = overallComposerState.value.copy(isExpanded = expanded)
    }

    fun updateOverallComposerTitle(title: String) {
        overallComposerState.value = overallComposerState.value.copy(title = title, isExpanded = true)
    }

    fun updateOverallComposerPoints(points: String) {
        overallComposerState.value = overallComposerState.value.copy(pointsText = points)
    }

    fun toggleOverallComposerPriority() {
        overallComposerState.value = overallComposerState.value.copy(
            isPriority = !overallComposerState.value.isPriority
        )
    }

    fun commitOverallComposerCard() {
        val current = overallComposerState.value
        val rawTitle = current.title.trim()
        val rawLines = current.pointsText
            .lines()
            .map { it.trim().removePrefix("- ").removePrefix("* ").trim() }
            .filter { it.isNotEmpty() }

        if (rawTitle.isEmpty() && rawLines.isEmpty()) {
            overallComposerState.value = current.copy(isExpanded = false)
            return
        }

        val finalTitle = if (rawTitle.isNotEmpty()) rawTitle else rawLines.first()
        val finalLines = if (rawTitle.isNotEmpty()) {
            rawLines.map { NoteLine(it, isDone = false, isChecklist = false) }
        } else {
            rawLines.drop(1).map { NoteLine(it, isDone = false, isChecklist = false) }
        }
        val detectedUrl = LinkMetadataHelper.extractFirstUrl("$rawTitle\n${current.pointsText}")
        val initialDomain = detectedUrl?.let { LinkMetadataHelper.extractDomain(it) }.orEmpty()
        val isPriority = current.isPriority

        overallComposerState.value = OverallComposerState()

        viewModelScope.launch {
            val inserted = repository.addEntry(
                dateIso = "",
                entryType = EntryType.NOTE,
                timeText = "",
                title = finalTitle,
                lines = finalLines,
                isPriority = isPriority,
                linkUrl = detectedUrl.orEmpty(),
                linkTitle = initialDomain,
                linkDomain = initialDomain
            )
            if (detectedUrl != null) {
                enrichLinkMetadataAsync(inserted, detectedUrl)
            }
        }
    }

    // Name Onboarding & Profile Edit
    fun saveUserName(name: String) {
        initialNamePromptHandled.value = true
        showNameEditDialog.value = false
        viewModelScope.launch {
            repository.setUserName(name)
        }
    }

    fun dismissNamePrompt() {
        initialNamePromptHandled.value = true
        showNameEditDialog.value = false
        viewModelScope.launch {
            repository.dismissNamePrompt()
        }
    }

    fun openNameEditDialog() {
        showNameEditDialog.value = true
    }

    fun markNotifPermissionRequested() {
        viewModelScope.launch {
            repository.markNotifPermissionRequested()
        }
    }

    // Daily Composer Controls
    fun expandComposer(expanded: Boolean = true) {
        composerState.value = composerState.value.copy(isExpanded = expanded)
    }

    fun setComposerMode(mode: EntryType) {
        composerState.value = composerState.value.copy(mode = mode)
    }

    fun setComposerTime(time: String) {
        composerState.value = composerState.value.copy(timeText = time)
    }

    fun updateComposerTitle(title: String) {
        composerState.value = composerState.value.copy(title = title, isExpanded = true)
    }

    fun updateComposerPointsText(pointsText: String) {
        composerState.value = composerState.value.copy(pointsText = pointsText)
    }

    fun toggleComposerPriority() {
        composerState.value = composerState.value.copy(isPriority = !composerState.value.isPriority)
    }

    fun commitComposerCard() {
        val current = composerState.value
        val rawTitle = current.title.trim()
        val rawLines = current.pointsText
            .lines()
            .map { it.trim().removePrefix("- ").removePrefix("* ").trim() }
            .filter { it.isNotEmpty() }

        if (rawTitle.isEmpty() && rawLines.isEmpty()) {
            composerState.value = current.copy(isExpanded = false)
            return
        }

        val finalTitle = if (rawTitle.isNotEmpty()) rawTitle else rawLines.first()
        val finalLines = if (rawTitle.isNotEmpty()) {
            rawLines.map { NoteLine(it, isDone = false, isChecklist = false) }
        } else {
            rawLines.drop(1).map { NoteLine(it, isDone = false, isChecklist = false) }
        }
        val detectedUrl = LinkMetadataHelper.extractFirstUrl("$rawTitle\n${current.pointsText}")
        val initialDomain = detectedUrl?.let { LinkMetadataHelper.extractDomain(it) }.orEmpty()

        val dateIso = selectedDate.value.toIso()
        val mode = current.mode
        val timeText = current.timeText
        val isPriority = current.isPriority

        composerState.value = ComposerState(
            isExpanded = false,
            mode = mode,
            timeText = timeText,
            title = "",
            pointsText = "",
            isPriority = false
        )

        viewModelScope.launch {
            val inserted = repository.addEntry(
                dateIso = dateIso,
                entryType = mode,
                timeText = timeText,
                title = finalTitle,
                lines = finalLines,
                isPriority = isPriority,
                linkUrl = detectedUrl.orEmpty(),
                linkTitle = initialDomain,
                linkDomain = initialDomain
            )
            if (detectedUrl != null) {
                enrichLinkMetadataAsync(inserted, detectedUrl)
            }
            syncReminders()
        }
    }

    private fun enrichLinkMetadataAsync(entity: ScheduleEntity, url: String) {
        viewModelScope.launch {
            val preview = LinkMetadataHelper.fetchLinkPreview(url)
            if (preview.title.isNotBlank() && preview.title != entity.linkTitle) {
                repository.updateEntry(
                    entity.copy(
                        linkUrl = preview.url,
                        linkTitle = preview.title,
                        linkDomain = preview.domain
                    )
                )
            }
        }
    }

    // Bidirectional Move: Overall <-> Schedule
    fun requestMoveToSchedule(card: ScheduleEntity) {
        movingCardToSchedule.value = card
    }

    fun dismissMoveToSchedule() {
        movingCardToSchedule.value = null
    }

    fun confirmMoveToSchedule(date: LumaDate, timeText: String) {
        val card = movingCardToSchedule.value ?: return
        movingCardToSchedule.value = null
        val strings = LumaStrings.forLanguage(uiState.value.settings.language)
        selectedDate.value = date
        displayedMonth.value = LumaYearMonth(date.year, date.month)
        if (card.id == 0L) {
            if (editingCard.value?.id == 0L) {
                editingCard.value = editingCard.value?.copy(
                    dateIso = date.toIso(),
                    entryType = EntryType.SCHEDULE.name,
                    timeText = timeText
                )
            }
            return
        }
        if (editingCard.value?.id == card.id) {
            editingCard.value = null
        }
        viewModelScope.launch {
            repository.moveToSchedule(card, date.toIso(), timeText)
            syncReminders()
            showToast(strings.movedToScheduleToast)
        }
    }

    fun moveToOverallNotes(card: ScheduleEntity) {
        if (card.id == 0L) {
            if (editingCard.value?.id == 0L) {
                editingCard.value = editingCard.value?.copy(
                    dateIso = "",
                    entryType = EntryType.NOTE.name,
                    timeText = ""
                )
            }
            return
        }
        if (editingCard.value?.id == card.id) {
            editingCard.value = null
        }
        val strings = LumaStrings.forLanguage(uiState.value.settings.language)
        viewModelScope.launch {
            repository.moveToOverallNotes(card)
            syncReminders()
            showToast(strings.movedToOverallToast)
        }
    }

    // Full-Screen Creation & Edit Mode, Multi-Select Contextual Actions, and Drag Reordering
    fun startNewOverallNote() {
        editingCard.value = ScheduleEntity(
            id = 0L,
            dateIso = "",
            entryType = EntryType.NOTE.name,
            timeText = "",
            title = "",
            bodyLinesJson = "",
            isChecklist = false
        )
    }

    fun startNewScheduleForSelectedDate() {
        editingCard.value = ScheduleEntity(
            id = 0L,
            dateIso = selectedDate.value.toIso(),
            entryType = EntryType.SCHEDULE.name,
            timeText = "09:00",
            title = "",
            bodyLinesJson = "",
            isChecklist = false
        )
    }

    fun openCardForEdit(card: ScheduleEntity) {
        editingCard.value = card
    }

    fun dismissEditCard() {
        editingCard.value = null
    }

    fun enterSelectionMode(cardId: Long) {
        selectedCardIds.value = selectedCardIds.value + cardId
    }

    fun toggleCardSelection(cardId: Long) {
        val current = selectedCardIds.value
        selectedCardIds.value = if (cardId in current) current - cardId else current + cardId
    }

    fun clearSelectionMode() {
        selectedCardIds.value = emptySet()
        showBatchShareFormatDialog.value = false
    }

    private fun currentSelectionPool(state: LumaUiState): List<ScheduleEntity> {
        return if (state.activeTab == LumaTab.OVERALL) {
            state.overallNotes
        } else {
            state.selectedDateSchedules
        }
    }

    fun pinSelectedCards() {
        val state = uiState.value
        val strings = LumaStrings.forLanguage(state.settings.language)
        val targets = currentSelectionPool(state).filter { it.id in state.selectedCardIds }
        if (targets.isEmpty()) return
        val willPin = targets.any { !it.isPinned }
        selectedCardIds.value = emptySet()
        viewModelScope.launch {
            repository.togglePinForItems(targets)
            showToast(if (willPin) strings.pinnedToast else strings.unpinnedToast)
        }
    }

    fun deleteSelectedCards() {
        val state = uiState.value
        val strings = LumaStrings.forLanguage(state.settings.language)
        val ids = state.selectedCardIds.toList()
        if (ids.isEmpty()) return
        selectedCardIds.value = emptySet()
        showBatchShareFormatDialog.value = false
        viewModelScope.launch {
            repository.deleteSchedules(ids)
            syncReminders()
            showToast(strings.deletedSelectedToast)
        }
    }

    fun openBatchShareFormatDialog() {
        showBatchShareFormatDialog.value = true
    }

    fun dismissBatchShareFormatDialog() {
        showBatchShareFormatDialog.value = false
    }

    fun shareSelectedCards(format: ExportFormat) {
        val state = uiState.value
        val strings = LumaStrings.forLanguage(state.settings.language)
        val targets = currentSelectionPool(state).filter { it.id in state.selectedCardIds }
        val exportDateLabel = if (state.activeTab == LumaTab.OVERALL) "Overall" else state.selectedDate.toIso()
        showBatchShareFormatDialog.value = false
        selectedCardIds.value = emptySet()
        if (targets.isEmpty()) return
        ScheduleExporter.exportAndShare(
            context = getApplication(),
            dateIso = exportDateLabel,
            items = targets,
            format = format,
            language = state.settings.language
        )
        showToast(strings.formatShareToast(format, state.settings.language))
    }

    fun copySelectedCardsToClipboard() {
        val state = uiState.value
        val strings = LumaStrings.forLanguage(state.settings.language)
        val targets = currentSelectionPool(state).filter { it.id in state.selectedCardIds }
        val exportDateLabel = if (state.activeTab == LumaTab.OVERALL) "Overall" else state.selectedDate.toIso()
        showBatchShareFormatDialog.value = false
        selectedCardIds.value = emptySet()
        if (targets.isEmpty()) return
        ScheduleExporter.copyToClipboard(
            context = getApplication(),
            dateIso = exportDateLabel,
            items = targets
        )
        showToast(strings.copiedToast)
    }

    fun reorderCards(orderedCards: List<ScheduleEntity>) {
        if (orderedCards.isEmpty()) return
        viewModelScope.launch {
            repository.updateSortOrders(orderedCards)
        }
    }

    fun saveEditedCard(
        original: ScheduleEntity,
        mode: EntryType,
        timeText: String,
        title: String,
        lines: List<NoteLine>,
        isPriority: Boolean,
        isDone: Boolean,
        isPinned: Boolean,
        isChecklist: Boolean,
        cardColor: NoteCardColor,
        linkUrl: String = original.linkUrl,
        linkTitle: String = original.linkTitle,
        linkDomain: String = original.linkDomain
    ) {
        val cleanTitle = title.trim()
        val cleanLines = lines.mapNotNull { line ->
            val t = line.text.trim()
            if (t.isEmpty()) null else line.copy(text = t)
        }

        if (cleanTitle.isEmpty() && cleanLines.isEmpty() && linkUrl.isBlank()) {
            editingCard.value = null
            return
        }

        val resolvedTitle = cleanTitle.ifEmpty {
            cleanLines.firstOrNull()?.let { RichTextCodec.toPlainText(it.text) }
                ?: linkDomain.ifBlank { linkUrl }
        }
        val resolvedLines = if (cleanTitle.isNotEmpty()) cleanLines else cleanLines.drop(1)

        val resolvedEntryType = if (original.isOverallNote()) EntryType.NOTE else mode
        val resolvedTime = if (resolvedEntryType == EntryType.SCHEDULE && !original.isOverallNote()) timeText else ""
        editingCard.value = null

        viewModelScope.launch {
            if (original.id == 0L) {
                val detectedUrl = linkUrl.ifBlank {
                    LinkMetadataHelper.extractFirstUrl(
                        buildString {
                            append(resolvedTitle)
                            resolvedLines.forEach {
                                append('\n').append(RichTextCodec.toPlainText(it.text))
                            }
                        }
                    ).orEmpty()
                }
                val resolvedDomain = linkDomain.ifBlank {
                    if (detectedUrl.isNotBlank()) LinkMetadataHelper.extractDomain(detectedUrl) else ""
                }
                val resolvedLinkTitle = linkTitle.ifBlank { resolvedDomain }
                val inserted = repository.addEntry(
                    dateIso = original.dateIso,
                    entryType = resolvedEntryType,
                    timeText = resolvedTime,
                    title = resolvedTitle,
                    lines = resolvedLines,
                    isPriority = isPriority,
                    isDone = isDone,
                    isPinned = isPinned,
                    cardColor = cardColor,
                    linkUrl = detectedUrl,
                    linkTitle = resolvedLinkTitle,
                    linkDomain = resolvedDomain
                )
                if (detectedUrl.isNotBlank()) {
                    enrichLinkMetadataAsync(inserted, detectedUrl)
                }
            } else {
                val updated = original.copy(
                    entryType = resolvedEntryType.name,
                    timeText = resolvedTime,
                    title = resolvedTitle,
                    bodyLinesJson = NoteLineCodec.encode(resolvedLines),
                    isPriority = isPriority,
                    isDone = isDone,
                    isPinned = isPinned,
                    isChecklist = resolvedLines.any { it.isChecklist },
                    cardColor = cardColor.name,
                    linkUrl = linkUrl,
                    linkTitle = linkTitle,
                    linkDomain = linkDomain
                )
                repository.updateEntry(updated)
            }
            syncReminders()
        }
    }

    fun deleteCard(id: Long) {
        editingCard.value = null
        if (id == 0L) return
        viewModelScope.launch {
            repository.deleteSchedule(id)
            syncReminders()
        }
    }

    fun toggleDone(item: ScheduleEntity) {
        if (!item.isDone && item.hasUncheckedChecklistItems()) {
            pendingCompletionCard.value = item
            return
        }
        viewModelScope.launch {
            repository.toggleDone(item)
            syncReminders()
        }
    }

    fun dismissMarkDoneConfirmation() {
        pendingCompletionCard.value = null
    }

    fun confirmMarkDoneConfirmation(checkAllChecklistItems: Boolean) {
        val target = pendingCompletionCard.value ?: return
        pendingCompletionCard.value = null
        viewModelScope.launch {
            repository.markCardDone(target, checkAllChecklistItems)
            syncReminders()
        }
    }

    fun toggleLineDone(item: ScheduleEntity, lineIndex: Int) {
        viewModelScope.launch {
            repository.toggleLineDone(item, lineIndex)
            syncReminders()
        }
    }

    fun togglePriority(item: ScheduleEntity) {
        viewModelScope.launch {
            repository.togglePriority(item)
            syncReminders()
        }
    }

    // Clear All Notes for Selected Date
    fun requestClearAllForSelectedDate() {
        showClearConfirmDialog.value = true
    }

    fun dismissClearAllDialog() {
        showClearConfirmDialog.value = false
    }

    fun confirmClearAllForSelectedDate() {
        showClearConfirmDialog.value = false
        val dateIso = selectedDate.value.toIso()
        val strings = LumaStrings.forLanguage(uiState.value.settings.language)
        viewModelScope.launch {
            repository.clearAllForDate(dateIso)
            syncReminders()
            showToast(strings.clearToast)
        }
    }

    fun shareSchedules(format: ExportFormat) {
        val state = uiState.value
        val strings = LumaStrings.forLanguage(state.settings.language)
        ScheduleExporter.exportAndShare(
            context = getApplication(),
            dateIso = state.selectedDate.toIso(),
            items = state.selectedDateSchedules,
            format = format,
            language = state.settings.language
        )
        showToast(strings.formatShareToast(format, state.settings.language))
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            feedbackToast.value = message
            delay(2500)
            feedbackToast.value = null
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
            syncReminders()
        }
    }

    fun toggleNightReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNightReminderEnabled(enabled)
            syncReminders()
        }
    }

    fun setNightReminderTime(time: String) {
        viewModelScope.launch {
            repository.setNightReminderTime(time)
            syncReminders()
        }
    }

    fun setNightReminderCustomText(text: String) {
        viewModelScope.launch {
            repository.setNightReminderCustomText(text)
            syncReminders()
        }
    }

    fun toggleDayOfReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDayOfReminderEnabled(enabled)
            syncReminders()
        }
    }

    fun setDayOfLeadMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.setDayOfLeadMinutes(minutes)
            syncReminders()
        }
    }

    fun toggleCalendarSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCalendarSyncEnabled(enabled)
        }
    }

    fun toggleSoundHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundHapticsEnabled(enabled)
        }
    }

    fun setDefaultExportFormat(format: ExportFormat) {
        viewModelScope.launch {
            repository.setDefaultExportFormat(format)
        }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch {
            repository.setUse24HourFormat(use24Hour)
        }
    }

    private fun syncReminders() {
        // Handled reactively via combine(repository.allSchedules, repository.settings) in init
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.R
import com.example.data.AppLanguage
import com.example.data.EntryType
import com.example.data.LinkMetadataHelper
import com.example.data.LumaDate
import com.example.data.NoteCardColor
import com.example.data.NoteLine
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.components.CardConfettiOverlay
import com.example.ui.components.CompletionSoundPlayer
import com.example.ui.components.GlassCard
import com.example.ui.components.LinkPreviewCard
import com.example.ui.components.ObsidianVioletBackdrop
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.VioletOnPrimary
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.noteCardPalette

private enum class EditorToolbarPanel {
    NONE,
    FORMAT,
    COLOR
}

private data class EditorBlock(
    val key: Long,
    val isChecklist: Boolean,
    val isDone: Boolean,
    val text: TextFieldValue
)

private data class EditorSnapshot(
    val title: String,
    val blocks: List<NoteLine>,
    val cardColor: NoteCardColor
)

private fun buildBlocksFromLines(
    lines: List<NoteLine>,
    nextKey: () -> Long
): List<EditorBlock> {
    if (lines.isEmpty()) {
        return listOf(
            EditorBlock(
                key = nextKey(),
                isChecklist = false,
                isDone = false,
                text = TextFieldValue("")
            )
        )
    }

    val result = mutableListOf<EditorBlock>()
    val plainBuffer = mutableListOf<String>()

    fun flushPlainBuffer() {
        if (plainBuffer.isNotEmpty()) {
            val joined = plainBuffer.joinToString("\n")
            result.add(
                EditorBlock(
                    key = nextKey(),
                    isChecklist = false,
                    isDone = false,
                    text = TextFieldValue(joined, TextRange(joined.length))
                )
            )
            plainBuffer.clear()
        }
    }

    lines.forEach { line ->
        if (line.isChecklist) {
            flushPlainBuffer()
            result.add(
                EditorBlock(
                    key = nextKey(),
                    isChecklist = true,
                    isDone = line.isDone,
                    text = TextFieldValue(line.text, TextRange(line.text.length))
                )
            )
        } else {
            plainBuffer.add(line.text)
        }
    }
    flushPlainBuffer()

    // Ensure there is always a plain-text area below a trailing checklist so users can seamlessly mix paragraphs
    if (result.lastOrNull()?.isChecklist == true) {
        result.add(
            EditorBlock(
                key = nextKey(),
                isChecklist = false,
                isDone = false,
                text = TextFieldValue("")
            )
        )
    }
    return result
}

private fun flattenBlocksToLines(blocks: List<EditorBlock>): List<NoteLine> {
    val lines = mutableListOf<NoteLine>()
    blocks.forEach { block ->
        if (block.isChecklist) {
            val trimmed = block.text.text.trim()
            if (trimmed.isNotEmpty()) {
                lines.add(NoteLine(text = trimmed, isDone = block.isDone, isChecklist = true))
            }
        } else {
            block.text.text
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { paragraphLine ->
                    lines.add(NoteLine(text = paragraphLine, isDone = false, isChecklist = false))
                }
        }
    }
    return lines
}

@Composable
fun FullScreenCardEditor(
    card: ScheduleEntity,
    language: AppLanguage,
    use24HourFormat: Boolean,
    soundHapticsEnabled: Boolean,
    strings: LumaStrings,
    onToggleTimeFormat: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onMoveCardAction: () -> Unit,
    onSave: (
        mode: EntryType,
        timeText: String,
        title: String,
        lines: List<NoteLine>,
        isPriority: Boolean,
        isDone: Boolean,
        isPinned: Boolean,
        isChecklist: Boolean,
        cardColor: NoteCardColor,
        linkUrl: String,
        linkTitle: String,
        linkDomain: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    var blockKeyCounter by remember(card.id) { mutableLongStateOf(1L) }
    fun nextBlockKey(): Long {
        val current = blockKeyCounter
        blockKeyCounter += 1L
        return current
    }

    val initialLines = remember(card.id) { card.parsedBodyLines() }
    val initialBlocks = remember(card.id) {
        buildBlocksFromLines(initialLines, ::nextBlockKey)
    }
    val initialSnapshot = remember(card.id) {
        EditorSnapshot(
            title = card.title,
            blocks = flattenBlocksToLines(initialBlocks),
            cardColor = card.parsedCardColor()
        )
    }

    var mode by remember(card.id) { mutableStateOf(card.parsedEntryType()) }
    var timeText by remember(card.id) { mutableStateOf(card.timeText.ifBlank { "09:00" }) }
    var isPriority by remember(card.id) { mutableStateOf(card.isPriority) }
    var isDone by remember(card.id) { mutableStateOf(card.isDone) }
    var isPinned by remember(card.id) { mutableStateOf(card.isPinned) }

    var title by remember(card.id) { mutableStateOf(initialSnapshot.title) }
    var blocks by remember(card.id) { mutableStateOf(initialBlocks) }
    var focusedBlockKey by remember(card.id) { mutableStateOf(initialBlocks.firstOrNull()?.key) }
    var cardColor by remember(card.id) { mutableStateOf(initialSnapshot.cardColor) }
    var linkUrl by remember(card.id) { mutableStateOf(card.linkUrl) }
    var linkTitle by remember(card.id) { mutableStateOf(card.linkTitle) }
    var linkDomain by remember(card.id) { mutableStateOf(card.linkDomain) }
    var dismissedUrl by remember(card.id) { mutableStateOf<String?>(null) }
    var editorMenuExpanded by remember { mutableStateOf(false) }

    val history = remember(card.id) { mutableStateListOf(initialSnapshot) }
    var historyIndex by remember(card.id) { mutableIntStateOf(0) }

    var activePanel by remember { mutableStateOf(EditorToolbarPanel.NONE) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showMarkDoneConfirm by remember { mutableStateOf(false) }
    var editorConfettiKey by remember(card.id) { mutableIntStateOf(0) }
    val titleFocusRequester = remember(card.id) { FocusRequester() }
    val trailingTextFocusRequester = remember(card.id) { FocusRequester() }

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dismissThresholdPx = remember(density) { with(density) { 110.dp.toPx() } }
    val swipeDismissOffset = remember(card.id) { Animatable(0f) }

    LaunchedEffect(card.id, card.entryType, card.timeText) {
        mode = card.parsedEntryType()
        if (card.timeText.isNotBlank()) {
            timeText = card.timeText
        }
    }

    LaunchedEffect(card.id) {
        if (card.id == 0L) {
            delay(140)
            runCatching { titleFocusRequester.requestFocus() }
        }
    }

    val combinedNoteText = remember(title, blocks) {
        buildString {
            append(title)
            blocks.forEach {
                append('\n')
                append(it.text.text)
            }
        }
    }

    LaunchedEffect(combinedNoteText) {
        val detected = LinkMetadataHelper.extractFirstUrl(combinedNoteText)
        if (detected != null && detected != dismissedUrl && detected != linkUrl && linkUrl.isBlank()) {
            val domain = LinkMetadataHelper.extractDomain(detected)
            linkUrl = detected
            linkDomain = domain
            linkTitle = domain
        }
    }

    LaunchedEffect(linkUrl) {
        val currentUrl = linkUrl
        if (currentUrl.isNotBlank() && (linkTitle.isBlank() || linkTitle == linkDomain)) {
            val preview = LinkMetadataHelper.fetchLinkPreview(currentUrl)
            if (linkUrl == currentUrl) {
                linkDomain = preview.domain
                linkTitle = preview.title
            }
        }
    }

    val focusedBlock = blocks.firstOrNull { it.key == focusedBlockKey } ?: blocks.lastOrNull()
    val isFocusedChecklist = focusedBlock?.isChecklist == true

    fun pushSnapshot(
        newTitle: String = title,
        newBlocks: List<EditorBlock> = blocks,
        newColor: NoteCardColor = cardColor
    ) {
        val snap = EditorSnapshot(
            title = newTitle,
            blocks = flattenBlocksToLines(newBlocks),
            cardColor = newColor
        )
        val current = history.getOrNull(historyIndex)
        if (current != null &&
            current.title == snap.title &&
            current.blocks == snap.blocks &&
            current.cardColor == snap.cardColor
        ) {
            return
        }
        while (history.size > historyIndex + 1) {
            history.removeAt(history.lastIndex)
        }
        history.add(snap)
        if (history.size > 40) {
            history.removeAt(0)
        } else {
            historyIndex++
        }
    }

    fun applySnapshot(snap: EditorSnapshot) {
        title = snap.title
        val rebuilt = buildBlocksFromLines(snap.blocks, ::nextBlockKey)
        blocks = rebuilt
        focusedBlockKey = rebuilt.firstOrNull()?.key
        cardColor = snap.cardColor
    }

    fun performUndo() {
        if (historyIndex > 0) {
            historyIndex--
            applySnapshot(history[historyIndex])
        }
    }

    fun performRedo() {
        if (historyIndex < history.lastIndex) {
            historyIndex++
            applySnapshot(history[historyIndex])
        }
    }

    fun toggleChecklistAtFocusedBlock() {
        val targetIdx = blocks.indexOfFirst { it.key == focusedBlockKey }.takeIf { it >= 0 } ?: blocks.lastIndex
        if (targetIdx !in blocks.indices) return
        val target = blocks[targetIdx]

        if (target.isChecklist) {
            // Convert only the focused checklist block into plain text, preserving all other checklist blocks
            val updated = blocks.toMutableList()
            updated[targetIdx] = target.copy(isChecklist = false, isDone = false)
            blocks = updated
            focusedBlockKey = updated[targetIdx].key
            pushSnapshot(newBlocks = updated)
        } else {
            // Split plain-text block at the active cursor line into plain text (before) -> checklist item -> plain text (after)
            val text = target.text.text
            val cursor = target.text.selection.start.coerceIn(0, text.length)
            val lineStart = text.lastIndexOf('\n', startIndex = (cursor - 1).coerceAtLeast(0)).let {
                if (it == -1) 0 else it + 1
            }
            val lineEnd = text.indexOf('\n', startIndex = cursor).let {
                if (it == -1) text.length else it
            }

            val beforeText = text.substring(0, lineStart).trimEnd('\n')
            val activeLine = text.substring(lineStart, lineEnd)
                .trim()
                .removePrefix("• ")
                .removePrefix("- ")
                .trim()
            val afterText = text.substring(lineEnd).trimStart('\n')

            val replacement = mutableListOf<EditorBlock>()
            if (beforeText.isNotEmpty()) {
                replacement.add(
                    EditorBlock(
                        key = nextBlockKey(),
                        isChecklist = false,
                        isDone = false,
                        text = TextFieldValue(beforeText, TextRange(beforeText.length))
                    )
                )
            }
            val newChecklistKey = nextBlockKey()
            replacement.add(
                EditorBlock(
                    key = newChecklistKey,
                    isChecklist = true,
                    isDone = false,
                    text = TextFieldValue(activeLine, TextRange(activeLine.length))
                )
            )
            if (afterText.isNotEmpty()) {
                replacement.add(
                    EditorBlock(
                        key = nextBlockKey(),
                        isChecklist = false,
                        isDone = false,
                        text = TextFieldValue(afterText, TextRange(afterText.length))
                    )
                )
            }

            val updated = blocks.toMutableList()
            updated.removeAt(targetIdx)
            updated.addAll(targetIdx, replacement)
            if (updated.lastOrNull()?.isChecklist == true) {
                updated.add(
                    EditorBlock(
                        key = nextBlockKey(),
                        isChecklist = false,
                        isDone = false,
                        text = TextFieldValue("")
                    )
                )
            }

            blocks = updated
            focusedBlockKey = newChecklistKey
            pushSnapshot(newBlocks = updated)
        }
    }

    fun applyWrapFormat(marker: String) {
        val targetIdx = blocks.indexOfFirst { it.key == focusedBlockKey }.takeIf { it >= 0 } ?: blocks.lastIndex
        if (targetIdx !in blocks.indices) return
        val target = blocks[targetIdx]
        val text = target.text.text
        val sel = target.text.selection
        val start = sel.min.coerceIn(0, text.length)
        val end = sel.max.coerceIn(0, text.length)
        val updatedValue = if (start < end) {
            val selected = text.substring(start, end)
            val newText = text.substring(0, start) + marker + selected + marker + text.substring(end)
            val cursor = end + marker.length * 2
            TextFieldValue(newText, TextRange(cursor))
        } else {
            val placeholder = if (marker == "**") "bold" else "italic"
            val insertion = "$marker$placeholder$marker"
            val newText = text.substring(0, start) + insertion + text.substring(end)
            TextFieldValue(newText, TextRange(start + marker.length, start + marker.length + placeholder.length))
        }
        val updated = blocks.toMutableList()
        updated[targetIdx] = target.copy(text = updatedValue)
        blocks = updated
        pushSnapshot(newBlocks = updated)
    }

    fun applyLinePrefixFormat(prefix: String) {
        val targetIdx = blocks.indexOfFirst { it.key == focusedBlockKey }.takeIf { it >= 0 } ?: blocks.lastIndex
        if (targetIdx !in blocks.indices) return
        val target = blocks[targetIdx]
        val text = target.text.text
        val cursor = target.text.selection.start.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', startIndex = (cursor - 1).coerceAtLeast(0)).let {
            if (it == -1) 0 else it + 1
        }
        val lineEnd = text.indexOf('\n', startIndex = cursor).let {
            if (it == -1) text.length else it
        }
        val currentLine = text.substring(lineStart, lineEnd)
        val updatedLine = if (currentLine.startsWith(prefix)) {
            currentLine.removePrefix(prefix)
        } else {
            prefix + currentLine.removePrefix("# ").removePrefix("• ")
        }
        val newText = text.substring(0, lineStart) + updatedLine + text.substring(lineEnd)
        val updatedValue = TextFieldValue(newText, TextRange(lineStart + updatedLine.length))
        val updated = blocks.toMutableList()
        updated[targetIdx] = target.copy(text = updatedValue)
        blocks = updated
        pushSnapshot(newBlocks = updated)
    }

    if (showTimePicker) {
        GlassTimePickerDialog(
            initialTime = timeText,
            use24HourFormat = use24HourFormat,
            strings = strings,
            onToggleTimeFormat = onToggleTimeFormat,
            onDismiss = { showTimePicker = false },
            onTimeSelected = { chosen ->
                timeText = chosen
                showTimePicker = false
            }
        )
    }

    if (showMarkDoneConfirm) {
        val uncheckedCount = blocks.count { it.isChecklist && !it.isDone && it.text.text.isNotBlank() }
        MarkCardDoneConfirmDialog(
            uncheckedCount = uncheckedCount,
            language = language,
            strings = strings,
            onDismiss = { showMarkDoneConfirm = false },
            onConfirmKeepAsIs = {
                showMarkDoneConfirm = false
                isDone = true
                editorConfettiKey++
                CompletionSoundPlayer.playSoftChime(soundHapticsEnabled)
            },
            onConfirmCheckAll = {
                showMarkDoneConfirm = false
                val updated = blocks.map { block ->
                    if (block.isChecklist) block.copy(isDone = true) else block
                }
                blocks = updated
                isDone = true
                editorConfettiKey++
                CompletionSoundPlayer.playSoftChime(soundHapticsEnabled)
                pushSnapshot(newBlocks = updated)
            }
        )
    }

    val palette = noteCardPalette(cardColor)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val offsetY = swipeDismissOffset.value
                val dismissScale = 1f - (offsetY / 2200f).coerceIn(0f, 0.05f)
                translationY = offsetY
                scaleX = dismissScale
                scaleY = dismissScale
            }
            .testTag("full_screen_card_editor"),
        contentAlignment = Alignment.TopCenter
    ) {
        ObsidianVioletBackdrop()
        if (cardColor != NoteCardColor.DEFAULT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.surface.copy(alpha = 0.55f))
            )
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Swipe-to-Dismiss Drag Handle Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(card.id) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                val next = (swipeDismissOffset.value + dragAmount).coerceAtLeast(0f)
                                scope.launch { swipeDismissOffset.snapTo(next) }
                            },
                            onDragEnd = {
                                if (swipeDismissOffset.value > dismissThresholdPx) {
                                    onDismiss()
                                } else {
                                    scope.launch {
                                        swipeDismissOffset.animateTo(
                                            0f,
                                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    swipeDismissOffset.animateTo(
                                        0f,
                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                                    )
                                }
                            }
                        )
                    }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(ObsidianOnSurfaceVariant.copy(alpha = 0.35f))
                )
            }

            // Top Full-Screen Editor Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(card.id) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                val next = (swipeDismissOffset.value + dragAmount).coerceAtLeast(0f)
                                scope.launch { swipeDismissOffset.snapTo(next) }
                            },
                            onDragEnd = {
                                if (swipeDismissOffset.value > dismissThresholdPx) {
                                    onDismiss()
                                } else {
                                    scope.launch {
                                        swipeDismissOffset.animateTo(
                                            0f,
                                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    swipeDismissOffset.animateTo(
                                        0f,
                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                                    )
                                }
                            }
                        )
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("full_editor_back_btn"),
                        shape = CircleShape,
                        color = ObsidianSurfaceLow.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_notes),
                                tint = ObsidianOnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = if (card.isOverallNote()) {
                                "${strings.overallNotesTitle} · ${strings.undatedBadge}"
                            } else {
                                strings.formatShortDate(LumaDate.fromIso(card.dateIso), language)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = VioletPrimary
                        )
                        Text(
                            text = when {
                                card.id == 0L && card.isOverallNote() -> strings.newNoteTitle
                                card.id == 0L -> strings.newScheduleTitle
                                else -> strings.editCardTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianOnSurface
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { isPinned = !isPinned },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("full_editor_pin_btn"),
                        shape = CircleShape,
                        color = if (isPinned) VioletPrimaryContainer.copy(alpha = 0.38f) else ObsidianSurfaceLow.copy(alpha = 0.80f),
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) VioletPrimary else ObsidianOutlineVariant.copy(alpha = 0.60f)
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (isPinned) strings.unpinAction else strings.pinAction,
                                tint = if (isPinned) VioletPrimary else ObsidianOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { editorMenuExpanded = true },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("full_editor_more_btn"),
                            shape = CircleShape,
                            color = ObsidianSurfaceLow.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = strings.cardMoreMenuCd,
                                    tint = ObsidianOnSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = editorMenuExpanded,
                            onDismissRequest = { editorMenuExpanded = false },
                            containerColor = ObsidianSurface.copy(alpha = 0.97f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f))
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (card.isOverallNote()) {
                                                Icons.Filled.CalendarMonth
                                            } else {
                                                Icons.Filled.StickyNote2
                                            },
                                            contentDescription = null,
                                            tint = VioletPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (card.isOverallNote()) {
                                                strings.moveToScheduleAction
                                            } else {
                                                strings.moveToOverallAction
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ObsidianOnSurface
                                        )
                                    }
                                },
                                onClick = {
                                    editorMenuExpanded = false
                                    onMoveCardAction()
                                },
                                modifier = Modifier.testTag("full_editor_move_btn")
                            )

                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = null,
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = strings.deleteCardBtn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ErrorRed
                                        )
                                    }
                                },
                                onClick = {
                                    editorMenuExpanded = false
                                    onDelete()
                                },
                                modifier = Modifier.testTag("full_editor_delete_btn")
                            )
                        }
                    }

                    val saveInteraction = remember { MutableInteractionSource() }
                    val isSavePressed by saveInteraction.collectIsPressedAsState()
                    val saveScale by animateFloatAsState(
                        targetValue = if (isSavePressed) 0.97f else 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        label = "savePressScale"
                    )
                    Surface(
                        onClick = {
                            val finalLines = flattenBlocksToLines(blocks)
                            onSave(
                                mode,
                                timeText,
                                title,
                                finalLines,
                                isPriority,
                                isDone,
                                isPinned,
                                finalLines.any { it.isChecklist },
                                cardColor,
                                linkUrl,
                                linkTitle,
                                linkDomain
                            )
                        },
                        interactionSource = saveInteraction,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = saveScale
                                scaleY = saveScale
                            }
                            .testTag("full_editor_save_btn")
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(999.dp),
                                ambientColor = VioletPrimaryContainer.copy(alpha = 0.50f),
                                spotColor = VioletPrimaryContainer.copy(alpha = 0.50f)
                            ),
                        shape = RoundedCornerShape(999.dp),
                        color = VioletPrimaryContainer,
                        border = BorderStroke(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = VioletOnPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.saveBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = VioletOnPrimaryContainer
                            )
                        }
                    }
                }
            }

            if (!card.isOverallNote()) {
                // Proportional Mode Toggle
                EntryModeSegmentedToggle(
                    selectedMode = mode,
                    strings = strings,
                    onSelectMode = { mode = it }
                )
            }

            // Secondary Action Chips Row: Time (if Schedule) + Priority + Done
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == EntryType.SCHEDULE) {
                    val timeInteraction = remember { MutableInteractionSource() }
                    val isTimePressed by timeInteraction.collectIsPressedAsState()
                    val timeScale by animateFloatAsState(
                        targetValue = if (isTimePressed) 0.97f else 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        label = "timePressScale"
                    )
                    Surface(
                        onClick = { showTimePicker = true },
                        interactionSource = timeInteraction,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = timeScale
                                scaleY = timeScale
                            }
                            .testTag("full_editor_time_pill"),
                        shape = RoundedCornerShape(999.dp),
                        color = ObsidianSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.formatTime(timeText, use24HourFormat),
                                style = LumaMonoTimeStyle,
                                color = VioletPrimary
                            )
                        }
                    }
                }

                val priInteraction = remember { MutableInteractionSource() }
                val isPriPressed by priInteraction.collectIsPressedAsState()
                val priScale by animateFloatAsState(
                    targetValue = if (isPriPressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "priPressScale"
                )
                Surface(
                    onClick = { isPriority = !isPriority },
                    interactionSource = priInteraction,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = priScale
                            scaleY = priScale
                        }
                        .testTag("full_editor_priority_chip"),
                    shape = RoundedCornerShape(999.dp),
                    color = if (isPriority) PeachPriority.copy(alpha = 0.16f) else ObsidianSurface.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (isPriority) PeachPriority else ObsidianOutlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isPriority) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (isPriority) PeachPriority else ObsidianOnSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.priorityLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPriority) PeachPriority else ObsidianOnSurfaceVariant
                        )
                    }
                }

                val doneInteraction = remember { MutableInteractionSource() }
                val isDonePressed by doneInteraction.collectIsPressedAsState()
                val doneScale by animateFloatAsState(
                    targetValue = if (isDonePressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "donePressScale"
                )
                Surface(
                    onClick = {
                        if (isDone) {
                            isDone = false
                        } else {
                            val uncheckedCount = blocks.count { it.isChecklist && !it.isDone && it.text.text.isNotBlank() }
                            if (uncheckedCount > 0) {
                                showMarkDoneConfirm = true
                            } else {
                                isDone = true
                                editorConfettiKey++
                                CompletionSoundPlayer.playSoftChime(soundHapticsEnabled)
                            }
                        }
                    },
                    interactionSource = doneInteraction,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = doneScale
                            scaleY = doneScale
                        }
                        .testTag("full_editor_done_chip"),
                    shape = RoundedCornerShape(999.dp),
                    color = if (isDone) VioletPrimaryContainer.copy(alpha = 0.35f) else ObsidianSurface.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (isDone) VioletPrimary else ObsidianOutlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDone) VioletPrimary else ObsidianOnSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.completedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDone) VioletPrimary else ObsidianOnSurfaceVariant
                        )
                    }
                }
            }

            // Full-Height Spacious Glass Writing Sheet with Hybrid Block Editor + Localized Confetti Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 24.dp,
                    surfaceColor = palette.surface.copy(alpha = 0.82f),
                    borderColor = palette.accentBorder,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (title.isEmpty()) {
                                Text(
                                    text = if (mode == EntryType.SCHEDULE) {
                                        strings.titlePlaceholderSchedule
                                    } else {
                                        strings.titlePlaceholderNote
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ObsidianOnSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                            BasicTextField(
                                value = title,
                                onValueChange = {
                                    title = it
                                    pushSnapshot(newTitle = it)
                                },
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.headlineMedium.copy(color = ObsidianOnSurface),
                                cursorBrush = SolidColor(VioletPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(titleFocusRequester)
                                    .testTag("full_editor_title_field")
                            )
                        }

                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = ObsidianOutlineVariant.copy(alpha = 0.40f)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("full_editor_hybrid_blocks_container"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val hasAnyChecklist = blocks.any { it.isChecklist }
                            blocks.forEachIndexed { idx, block ->
                                key(block.key) {
                                    if (block.isChecklist) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (block.isDone) VioletPrimary else Color.Transparent)
                                                    .border(
                                                        1.6.dp,
                                                        if (block.isDone) VioletPrimary else ObsidianOutlineVariant,
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable(role = Role.Checkbox) {
                                                        val updated = blocks.toMutableList()
                                                        updated[idx] = block.copy(isDone = !block.isDone)
                                                        blocks = updated
                                                        pushSnapshot(newBlocks = updated)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (block.isDone) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = VioletOnPrimary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }

                                            Box(modifier = Modifier.weight(1f)) {
                                                if (block.text.text.isEmpty()) {
                                                    Text(
                                                        text = strings.addChecklistItem,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = ObsidianOnSurfaceVariant.copy(alpha = 0.48f)
                                                    )
                                                }
                                                BasicTextField(
                                                    value = block.text,
                                                    onValueChange = { nextValue ->
                                                        val textChanged = nextValue.text != block.text.text
                                                        val updated = blocks.toMutableList()
                                                        updated[idx] = block.copy(text = nextValue)
                                                        blocks = updated
                                                        if (textChanged) {
                                                            pushSnapshot(newBlocks = updated)
                                                        }
                                                    },
                                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                        color = if (block.isDone) ObsidianOnSurfaceVariant else ObsidianOnSurface,
                                                        textDecoration = if (block.isDone) TextDecoration.LineThrough else TextDecoration.None
                                                    ),
                                                    cursorBrush = SolidColor(VioletPrimary),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .onFocusChanged { if (it.isFocused) focusedBlockKey = block.key }
                                                        .testTag("checklist_item_input_$idx")
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    val updated = blocks.toMutableList().apply {
                                                        removeAt(idx)
                                                    }
                                                    val finalBlocks = if (updated.isEmpty()) {
                                                        listOf(
                                                            EditorBlock(
                                                                key = nextBlockKey(),
                                                                isChecklist = false,
                                                                isDone = false,
                                                                text = TextFieldValue("")
                                                            )
                                                        )
                                                    } else {
                                                        updated
                                                    }
                                                    blocks = finalBlocks
                                                    if (focusedBlockKey == block.key) {
                                                        focusedBlockKey = finalBlocks.firstOrNull()?.key
                                                    }
                                                    pushSnapshot(newBlocks = finalBlocks)
                                                },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = null,
                                                    tint = ObsidianOnSurfaceVariant.copy(alpha = 0.65f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }

                                        // Show "+ Add item" right at the end of each contiguous checklist group
                                        val nextIsChecklist = blocks.getOrNull(idx + 1)?.isChecklist == true
                                        if (!nextIsChecklist) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        val newKey = nextBlockKey()
                                                        val updated = blocks.toMutableList()
                                                        updated.add(
                                                            idx + 1,
                                                            EditorBlock(
                                                                key = newKey,
                                                                isChecklist = true,
                                                                isDone = false,
                                                                text = TextFieldValue("")
                                                            )
                                                        )
                                                        blocks = updated
                                                        focusedBlockKey = newKey
                                                        pushSnapshot(newBlocks = updated)
                                                    }
                                                    .padding(vertical = 3.dp)
                                                    .testTag("add_checklist_item_btn"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(20.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Add,
                                                        contentDescription = null,
                                                        tint = VioletPrimary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Text(
                                                    text = strings.addChecklistItem,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = VioletPrimary
                                                )
                                            }
                                        }
                                    } else {
                                        val interactionSource = remember(block.key) { MutableInteractionSource() }
                                        val isHovered by interactionSource.collectIsHoveredAsState()
                                        var isBlockFocused by remember(block.key) { mutableStateOf(false) }
                                        val isBottomTrailing = hasAnyChecklist && idx == blocks.lastIndex && idx > 0
                                        val placeholderAlpha = when {
                                            isBlockFocused || isHovered -> 0.55f
                                            isBottomTrailing -> 0.22f
                                            else -> 0.55f
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .hoverable(interactionSource)
                                                .padding(vertical = 2.dp)
                                        ) {
                                            if (block.text.text.isEmpty()) {
                                                Text(
                                                    text = if (hasAnyChecklist) strings.addTextNoteHint else strings.pointsPlaceholder,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = ObsidianOnSurfaceVariant.copy(alpha = placeholderAlpha)
                                                )
                                            }
                                            BasicTextField(
                                                value = block.text,
                                                onValueChange = { nextValue ->
                                                    val textChanged = nextValue.text != block.text.text
                                                    val updated = blocks.toMutableList()
                                                    updated[idx] = block.copy(text = nextValue)
                                                    blocks = updated
                                                    if (textChanged) {
                                                        pushSnapshot(newBlocks = updated)
                                                    }
                                                },
                                                minLines = 1,
                                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianOnSurface),
                                                cursorBrush = SolidColor(VioletPrimary),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .then(
                                                        if (idx == blocks.lastIndex) {
                                                            Modifier.focusRequester(trailingTextFocusRequester)
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                                    .onFocusChanged { focusState ->
                                                        isBlockFocused = focusState.isFocused
                                                        if (focusState.isFocused) {
                                                            focusedBlockKey = block.key
                                                        }
                                                    }
                                                    .testTag(if (idx == blocks.lastIndex) "full_editor_points_field" else "hybrid_text_block_$idx")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (linkUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinkPreviewCard(
                                linkUrl = linkUrl,
                                linkTitle = linkTitle,
                                linkDomain = linkDomain,
                                strings = strings,
                                showRemove = true,
                                onRemove = {
                                    dismissedUrl = linkUrl
                                    linkUrl = ""
                                    linkTitle = ""
                                    linkDomain = ""
                                }
                            )
                        }

                        // Tapping empty lower sheet area naturally focuses the trailing text block
                        val sheetTapSource = remember { MutableInteractionSource() }
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clickable(
                                    interactionSource = sheetTapSource,
                                    indication = null
                                ) {
                                    if (blocks.lastOrNull()?.isChecklist == false) {
                                        runCatching { trailingTextFocusRequester.requestFocus() }
                                    }
                                }
                        )
                    }
                }

                // Localized non-blocking confetti burst across the card sheet
                CardConfettiOverlay(
                    triggerKey = editorConfettiKey,
                    modifier = Modifier.matchParentSize()
                )
            }

            // Expandable Google Keep-style Sub-Panels (Formatting or Color Picker)
            AnimatedVisibility(
                visible = activePanel == EditorToolbarPanel.FORMAT,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_format_panel"),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurfaceLow.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FormatChipButton(
                            icon = Icons.Filled.FormatBold,
                            label = strings.formatBold,
                            testTag = "format_bold_btn",
                            onClick = { applyWrapFormat("**") }
                        )
                        FormatChipButton(
                            icon = Icons.Filled.FormatItalic,
                            label = strings.formatItalic,
                            testTag = "format_italic_btn",
                            onClick = { applyWrapFormat("*") }
                        )
                        FormatChipButton(
                            icon = Icons.Filled.Title,
                            label = strings.formatHeading,
                            testTag = "format_heading_btn",
                            onClick = { applyLinePrefixFormat("# ") }
                        )
                        FormatChipButton(
                            icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                            label = strings.formatBullet,
                            testTag = "format_bullet_btn",
                            onClick = { applyLinePrefixFormat("• ") }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = activePanel == EditorToolbarPanel.COLOR,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_color_panel"),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurfaceLow.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NoteCardColor.entries.forEach { option ->
                            val optionPalette = noteCardPalette(option)
                            val selected = cardColor == option
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(optionPalette.swatch)
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) VioletPrimary else ObsidianOutlineVariant.copy(alpha = 0.70f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        cardColor = option
                                        pushSnapshot(newColor = option)
                                    }
                                    .testTag("color_swatch_${option.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Google Keep-style Bottom Formatting & Action Toolbar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("keep_editor_bottom_toolbar"),
                shape = RoundedCornerShape(999.dp),
                color = ObsidianSurfaceLow.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.65f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolbarIconButton(
                            icon = if (isFocusedChecklist) Icons.Filled.CheckBox else Icons.Outlined.CheckBox,
                            contentDescription = strings.toolbarChecklist,
                            active = isFocusedChecklist,
                            testTag = "toolbar_checklist_btn",
                            onClick = { toggleChecklistAtFocusedBlock() }
                        )
                        ToolbarIconButton(
                            icon = Icons.Filled.TextFormat,
                            contentDescription = strings.toolbarFormat,
                            active = activePanel == EditorToolbarPanel.FORMAT,
                            testTag = "toolbar_format_btn",
                            onClick = {
                                activePanel = if (activePanel == EditorToolbarPanel.FORMAT) {
                                    EditorToolbarPanel.NONE
                                } else {
                                    EditorToolbarPanel.FORMAT
                                }
                            }
                        )
                        ToolbarIconButton(
                            icon = if (activePanel == EditorToolbarPanel.COLOR) Icons.Filled.Palette else Icons.Outlined.Palette,
                            contentDescription = strings.toolbarColor,
                            active = activePanel == EditorToolbarPanel.COLOR || cardColor != NoteCardColor.DEFAULT,
                            testTag = "toolbar_color_btn",
                            onClick = {
                                activePanel = if (activePanel == EditorToolbarPanel.COLOR) {
                                    EditorToolbarPanel.NONE
                                } else {
                                    EditorToolbarPanel.COLOR
                                }
                            }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolbarIconButton(
                            icon = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = strings.toolbarUndo,
                            active = false,
                            enabled = historyIndex > 0,
                            testTag = "toolbar_undo_btn",
                            onClick = { performUndo() }
                        )
                        ToolbarIconButton(
                            icon = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = strings.toolbarRedo,
                            active = false,
                            enabled = historyIndex < history.lastIndex,
                            testTag = "toolbar_redo_btn",
                            onClick = { performRedo() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(40.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .testTag(testTag),
        shape = CircleShape,
        color = if (active) VioletPrimaryContainer.copy(alpha = 0.35f) else Color.Transparent,
        border = if (active) BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.45f)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) VioletPrimary else ObsidianOnSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FormatChipButton(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = ObsidianSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ObsidianOnSurface
            )
        }
    }
}

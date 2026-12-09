package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.StudyNote
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PolyTopBar
import com.example.ui.components.RichFormatAction
import com.example.ui.components.RichNoteVisualTransformation
import com.example.ui.components.RichStyleState
import com.example.ui.components.RichTextNoteHelper
import com.example.ui.components.RichTextSpan
import com.example.ui.components.getCategoryColor
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(
    viewModel: PolyViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val filterCategory by viewModel.notesFilterCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.notesSearchQuery.collectAsStateWithLifecycle()

    var isEditorOpen by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var noteToDelete by remember { mutableStateOf<StudyNote?>(null) }

    val categories = listOf("সকল", "ল্যাব রিপোর্ট", "অ্যাসাইনমেন্ট", "থিওরি নোট", "পরীক্ষার প্রস্তুতি")

    if (isEditorOpen) {
        RichNoteEditorScreen(
            initialNote = editingNote,
            viewModel = viewModel,
            onClose = {
                isEditorOpen = false
                editingNote = null
            }
        )
        return
    }

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            PolyTopBar(
                title = "Notebook",
                subtitle = "অ্যাসাইনমেন্ট, ল্যাব রিপোর্ট ও ক্লাস নোট",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    isEditorOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_note_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setNotesSearchQuery(it) },
                placeholder = { Text("নোট বা টাস্ক খুঁজুন...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setNotesSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("notes_search_field")
            )

            // Category Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == filterCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setNotesFilterCategory(cat) },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("note_filter_$cat")
                    )
                }
            }

            // Notes List
            if (filteredNotes.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.EditNote,
                    title = "কোনো নোট খুঁজে পাওয়া যায়নি",
                    description = "নতুন নোট তৈরি করতে নিচের '+' বাটনে ট্যাপ করুন।"
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        NoteCardItem(
                            note = note,
                            onClick = {
                                editingNote = note
                                isEditorOpen = true
                            },
                            onToggleComplete = { viewModel.toggleNoteCompleted(note) },
                            onDelete = { noteToDelete = note }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    if (noteToDelete != null) {
        val note = noteToDelete!!
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("নোট মুছে ফেলতে চান?") },
            text = { Text("\"${note.title}\" নোটটি স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteNote(note.id)
                        noteToDelete = null
                    }
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
fun RichNoteEditorScreen(
    initialNote: StudyNote?,
    viewModel: PolyViewModel,
    onClose: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentNoteId by remember(initialNote) { mutableLongStateOf(initialNote?.id ?: 0L) }
    var title by remember(initialNote) { mutableStateOf(initialNote?.title ?: "") }
    var subjectCode by remember(initialNote) { mutableStateOf(initialNote?.subjectCode ?: "") }
    var selectedCategory by remember(initialNote) {
        mutableStateOf(initialNote?.category?.ifBlank { "থিওরি নোট" } ?: "থিওরি নোট")
    }
    var spans by remember(initialNote) {
        mutableStateOf(RichTextNoteHelper.parseSpans(initialNote?.formattedSpansJson.orEmpty()))
    }
    var contentField by remember(initialNote) {
        val text = initialNote?.content ?: ""
        mutableStateOf(TextFieldValue(text = text))
    }
    var activeStyle by remember { mutableStateOf(RichStyleState()) }
    var isSaving by remember { mutableStateOf(false) }

    val noteCategories = listOf("থিওরি নোট", "ল্যাব রিপোর্ট", "অ্যাসাইনমেন্ট", "পরীক্ষার প্রস্তুতি")

    fun buildNoteToSave(): StudyNote? {
        val trimmedTitle = title.trim()
        val bodyText = contentField.text
        if (trimmedTitle.isBlank() && bodyText.isBlank()) return null

        val effectiveTitle = if (trimmedTitle.isNotBlank()) {
            trimmedTitle
        } else {
            bodyText.trim().lineSequence().firstOrNull { it.isNotBlank() }?.take(45) ?: "শিরোনামহীন নোট"
        }

        return StudyNote(
            id = currentNoteId,
            title = effectiveTitle,
            content = bodyText,
            category = selectedCategory,
            subjectCode = subjectCode.trim(),
            timestamp = System.currentTimeMillis(),
            isImportant = initialNote?.isImportant ?: false,
            isCompleted = initialNote?.isCompleted ?: false,
            formattedSpansJson = RichTextNoteHelper.serializeSpans(spans)
        )
    }

    fun performSave(isAutoSave: Boolean) {
        if (isSaving) return
        val note = buildNoteToSave()
        if (note == null) {
            if (!isAutoSave) {
                Toast.makeText(context, "দয়া করে শিরোনাম বা নোট লিখুন", Toast.LENGTH_SHORT).show()
            } else {
                onClose()
            }
            return
        }

        isSaving = true
        scope.launch {
            val savedId = viewModel.saveNoteFromEditor(note)
            currentNoteId = savedId
            isSaving = false
            val toastMsg = if (isAutoSave) "অটো-সেভ সম্পন্ন হয়েছে" else "নোট সেভ হয়েছে"
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            onClose()
        }
    }

    BackHandler {
        performSave(isAutoSave = true)
    }

    fun applyRichAction(action: RichFormatAction) {
        val sel = contentField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)

        if (end > start) {
            // Apply formatting specifically to the selected word/range
            spans = RichTextNoteHelper.toggleFormattingOnRange(
                spans = spans,
                rangeStart = start,
                rangeEnd = end,
                action = action,
                textLength = contentField.text.length
            )
            activeStyle = RichTextNoteHelper.styleAtOffset(spans, end)
        } else {
            // Toggle active style for upcoming typing at cursor
            activeStyle = when (action) {
                RichFormatAction.BOLD -> activeStyle.copy(bold = !activeStyle.bold)
                RichFormatAction.ITALIC -> activeStyle.copy(italic = !activeStyle.italic)
                RichFormatAction.UNDERLINE -> activeStyle.copy(underline = !activeStyle.underline)
                RichFormatAction.STRIKETHROUGH -> activeStyle.copy(strikethrough = !activeStyle.strikethrough)
                RichFormatAction.LARGE_SIZE -> activeStyle.copy(
                    sizeScale = if (activeStyle.sizeScale < 1.25f) 1.35f else 1.0f
                )
                RichFormatAction.DEFAULT_SIZE -> activeStyle.copy(sizeScale = 1.0f)
            }
        }
    }

    // Visual indicator state based on selection or active typing style
    val indicatorStyle = remember(contentField.selection, spans, activeStyle) {
        val sel = contentField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)
        if (end > start) {
            RichTextNoteHelper.styleAtOffset(spans, start + 1)
        } else {
            activeStyle
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("rich_note_editor_screen")
    ) {
        // Top Bar: Back Button + "নতুন নোট তৈরি হচ্ছে" + Save Icon
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { performSave(isAutoSave = true) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("note_editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back and Auto Save",
                        tint = palette.textMain
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = if (initialNote == null) "নতুন নোট তৈরি হচ্ছে" else "নোট এডিট হচ্ছে",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 17.sp
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { performSave(isAutoSave = false) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("note_editor_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Save Note",
                        tint = palette.accent
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 1. Title label + input box
            Text(
                text = "শিরোনাম লিখুন",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("নোটের শিরোনাম...", color = palette.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.border,
                    focusedTextColor = palette.textMain,
                    unfocusedTextColor = palette.textMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_editor_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Subject Code (Optional)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "বিষয় কোড লিখুন",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "(অপশনাল)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.textMuted
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = subjectCode,
                onValueChange = { subjectCode = it },
                placeholder = { Text("যেমন: 66621", color = palette.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.border,
                    focusedTextColor = palette.textMain,
                    unfocusedTextColor = palette.textMain
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_editor_subject_code_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(noteCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.5.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Full note body + right-side formatting toolbar separated by 8.dp
            Text(
                text = "সম্পূর্ণ note লিখুন",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "কোনো অংশ বা ওয়ার্ড সিলেক্ট করে ডান পাশের টুলবার থেকে আলাদা স্টাইল দিন",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Note comment/editor box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.2.dp, palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 320.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        if (contentField.text.isEmpty()) {
                            Text(
                                text = "এখানে আপনার সম্পূর্ণ নোট লিখুন...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = palette.textMuted,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        BasicTextField(
                            value = contentField,
                            onValueChange = { newVal ->
                                val oldText = contentField.text
                                if (newVal.text != oldText) {
                                    spans = RichTextNoteHelper.applyTextChange(
                                        oldText = oldText,
                                        newText = newVal.text,
                                        oldSpans = spans,
                                        activeStyle = activeStyle
                                    )
                                }
                                contentField = newVal
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.textMain,
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            visualTransformation = RichNoteVisualTransformation(
                                spans = spans,
                                baseFontSizeSp = 15f
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 290.dp)
                                .testTag("note_editor_body_input")
                        )
                    }
                }

                // Exact 8dp separation between the start of the comment/note box and the right-side toolbar
                Spacer(modifier = Modifier.width(8.dp))

                // Right-side Rich Text Formatting Toolbar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.width(54.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FormatToolIconButton(
                            icon = Icons.Default.FormatBold,
                            contentDescription = "বোল্ড",
                            isActive = indicatorStyle.bold,
                            tag = "format_bold_btn",
                            onClick = { applyRichAction(RichFormatAction.BOLD) }
                        )
                        FormatToolIconButton(
                            icon = Icons.Default.FormatItalic,
                            contentDescription = "ইটালিক",
                            isActive = indicatorStyle.italic,
                            tag = "format_italic_btn",
                            onClick = { applyRichAction(RichFormatAction.ITALIC) }
                        )
                        FormatToolIconButton(
                            icon = Icons.Default.FormatUnderlined,
                            contentDescription = "আন্ডারলাইন",
                            isActive = indicatorStyle.underline,
                            tag = "format_underline_btn",
                            onClick = { applyRichAction(RichFormatAction.UNDERLINE) }
                        )
                        FormatToolIconButton(
                            icon = Icons.Default.FormatStrikethrough,
                            contentDescription = "কাটা টেক্সট",
                            isActive = indicatorStyle.strikethrough,
                            tag = "format_strike_btn",
                            onClick = { applyRichAction(RichFormatAction.STRIKETHROUGH) }
                        )

                        // Large Size button ("সাইজ বড়")
                        FormatToolTextButton(
                            label = "বড়",
                            subLabel = "A+",
                            isActive = indicatorStyle.sizeScale >= 1.25f,
                            tag = "format_large_size_btn",
                            onClick = { applyRichAction(RichFormatAction.LARGE_SIZE) }
                        )

                        // Default Size button ("ডিফল্ট সাইজ")
                        FormatToolTextButton(
                            label = "ডিফল্ট",
                            subLabel = "A",
                            isActive = indicatorStyle.sizeScale in 0.95f..1.05f,
                            tag = "format_default_size_btn",
                            onClick = { applyRichAction(RichFormatAction.DEFAULT_SIZE) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FormatToolIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) palette.accent else palette.background,
        border = BorderStroke(1.dp, if (isActive) palette.accent else palette.border),
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) palette.onAccent else palette.textMain,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FormatToolTextButton(
    label: String,
    subLabel: String,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) palette.accent.copy(alpha = 0.16f) else palette.background,
        border = BorderStroke(1.dp, if (isActive) palette.accent else palette.border),
        modifier = Modifier
            .size(width = 44.dp, height = 46.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = subLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) palette.accent else palette.textMain
            )
            Text(
                text = label,
                fontSize = 8.5.sp,
                color = if (isActive) palette.accent else palette.textMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NoteCardItem(
    note: StudyNote,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val spans = remember(note.formattedSpansJson) {
        RichTextNoteHelper.parseSpans(note.formattedSpansJson)
    }
    val annotatedBody = remember(note.content, spans) {
        RichTextNoteHelper.buildRichAnnotatedString(note.content, spans, baseFontSizeSp = 14f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("note_card_${note.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (note.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (note.isCompleted) 0.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = getCategoryColor(note.category).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = note.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = getCategoryColor(note.category),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (note.subjectCode.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "কোড: ${note.subjectCode}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (note.isImportant) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Important",
                            tint = Color(0xFFFFA000),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = note.isCompleted,
                        onCheckedChange = { onToggleComplete() },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (note.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (note.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface
            )

            if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = annotatedBody,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = if (note.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

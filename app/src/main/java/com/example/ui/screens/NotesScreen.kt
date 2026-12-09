package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentClash
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import com.example.util.GoogleDriveBackupHelper
import kotlinx.coroutines.launch

private fun truncateToWords(text: String, maxWords: Int): String {
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.size <= maxWords) return text
    return words.take(maxWords).joinToString(" ") + "..."
}

@Composable
fun NotesScreen(
    viewModel: PolyViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalBlicoraPalette.current

    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val filterCategory by viewModel.notesFilterCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.notesSearchQuery.collectAsStateWithLifecycle()

    var isEditorOpen by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var viewingNote by remember { mutableStateOf<StudyNote?>(null) }
    var choiceDialogNote by remember { mutableStateOf<StudyNote?>(null) }
    var noteToDelete by remember { mutableStateOf<StudyNote?>(null) }
    var isBackingUpToDrive by remember { mutableStateOf(false) }

    // Dynamic chips: সকল + Favorite + distinct subject names
    val filterChips = remember(allNotes) {
        val dynamicSubjects = allNotes
            .map { it.subjectName.ifBlank { it.subjectCode }.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        listOf("সকল", "Favorite") + dynamicSubjects
    }

    val driveResolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val activity = context as? Activity
        if (result.resultCode == Activity.RESULT_OK && activity != null) {
            GoogleDriveBackupHelper.extractTokenFromResolutionResult(
                activity = activity,
                data = result.data,
                onTokenReady = { token ->
                    scope.launch {
                        val uploadRes = GoogleDriveBackupHelper.uploadNotesBackupToDrive(token, allNotes)
                        isBackingUpToDrive = false
                        val msg = uploadRes.getOrElse {
                            it.localizedMessage ?: "Google Drive আপলোড ব্যর্থ হয়েছে"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                },
                onError = { err ->
                    isBackingUpToDrive = false
                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                }
            )
        } else {
            isBackingUpToDrive = false
            Toast.makeText(context, "Google Drive অনুমোদন বাতিল হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    fun startGoogleDriveBackup() {
        val activity = context as? Activity
        if (activity == null) {
            Toast.makeText(context, "অ্যাক্টিভিটি পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        if (allNotes.isEmpty()) {
            Toast.makeText(context, "ব্যাকআপ করার মতো কোনো নোট নেই", Toast.LENGTH_SHORT).show()
            return
        }
        isBackingUpToDrive = true
        GoogleDriveBackupHelper.requestDriveAuthorization(
            activity = activity,
            onNeedResolution = { intentSenderReq ->
                driveResolutionLauncher.launch(intentSenderReq)
            },
            onTokenReady = { token ->
                scope.launch {
                    val uploadRes = GoogleDriveBackupHelper.uploadNotesBackupToDrive(token, allNotes)
                    isBackingUpToDrive = false
                    val msg = uploadRes.getOrElse {
                        it.localizedMessage ?: "Google Drive আপলোড ব্যর্থ হয়েছে"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onError = { err ->
                isBackingUpToDrive = false
                Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            }
        )
    }

    if (viewingNote != null) {
        RichNoteViewerScreen(
            note = viewingNote!!,
            onBack = { viewingNote = null },
            onEdit = {
                editingNote = viewingNote
                viewingNote = null
                isEditorOpen = true
            }
        )
        return
    }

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
                subtitle = "আপনার সকল স্টাডি নোট নিরাপদ ভল্টে",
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
                modifier = Modifier
                    .size(48.dp)
                    .testTag("add_note_fab")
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
            // 30% Smaller Search Input with exact placeholder "নোট খুঁজুন..."
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "নোট খুঁজুন...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setNotesSearchQuery(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textMain,
                                fontSize = 12.5.sp
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notes_search_field")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.setNotesSearchQuery("") },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = palette.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Dynamic Filter Chips: সকল + Favorite + Subject Names
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterChips) { chip ->
                    val isSelected = chip == filterCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setNotesFilterCategory(chip) },
                        label = { Text(chip, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("note_filter_$chip")
                    )
                }
            }

            // Notes List + Bottom Red Warning + Google Drive Backup
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredNotes.isEmpty()) {
                    item(key = "empty_notes_card") {
                        EmptyStateCard(
                            icon = Icons.Default.EditNote,
                            title = "কোনো নোট খুঁজে পাওয়া যায়নি",
                            description = "নতুন নোট তৈরি করতে নিচের '+' বাটনে ট্যাপ করুন।"
                        )
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        NoteCardItem(
                            note = note,
                            onClick = { choiceDialogNote = note },
                            onTogglePin = { viewModel.toggleNotePinned(note, context) },
                            onToggleFavorite = { viewModel.toggleNoteFavorite(note, context) },
                            onDelete = { noteToDelete = note }
                        )
                    }
                }

                // Bottom Red Warning + Google Drive Cloud Backup Card
                item(key = "notes_cloud_warning_footer") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_cloud_warning_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = AccentClash.copy(alpha = 0.09f)
                        ),
                        border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = AccentClash,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "আপনার সকল নোট আমাদের সার্ভার এ সংরক্ষণ করা হয় না। অ্যাপস ডিলিট করলে আপনার নোট ডিলিট হয়ে যাবে।",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = AccentClash,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { if (!isBackingUpToDrive) startGoogleDriveBackup() },
                                enabled = !isBackingUpToDrive,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("notes_cloud_backup_btn")
                            ) {
                                if (isBackingUpToDrive) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cloud-এ পাঠানো হচ্ছে...", fontSize = 12.sp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = "Send to Cloud",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cloud এ পাঠান", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(74.dp))
                }
            }
        }
    }

    // View / Edit Choice Dialog on tapping Note Card
    if (choiceDialogNote != null) {
        val target = choiceDialogNote!!
        AlertDialog(
            onDismissRequest = { choiceDialogNote = null },
            containerColor = palette.surface,
            title = {
                Text(
                    text = target.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Text(
                    text = "নোটটি পড়তে (View) অথবা পরিবর্তন করতে (Edit) নিচের একটি অপশন বেছে নিন।",
                    style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingNote = target
                        choiceDialogNote = null
                        isEditorOpen = true
                    },
                    modifier = Modifier.testTag("note_choice_edit_btn")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewingNote = target
                        choiceDialogNote = null
                    },
                    modifier = Modifier.testTag("note_choice_view_btn")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View")
                }
            }
        )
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
                        viewModel.deleteNote(note.id, context)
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
fun RichNoteViewerScreen(
    note: StudyNote,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalBlicoraPalette.current
    val spans = remember(note.formattedSpansJson) {
        RichTextNoteHelper.parseSpans(note.formattedSpansJson)
    }
    val richBody = remember(note.content, spans) {
        RichTextNoteHelper.buildRichAnnotatedString(note.content, spans, baseFontSizeSp = 15f)
    }
    val effectiveSubject = note.subjectName.ifBlank { note.subjectCode }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("rich_note_viewer_screen")
    ) {
        // 35% Smaller Header
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textMain,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "নোট ভিউ",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("note_viewer_edit_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Note",
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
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
            if (effectiveSubject.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = effectiveSubject,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.accent,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Text(
                text = note.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = richBody,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = palette.textMain,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    ),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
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
    // Empty initial Title and Subject for new notes
    var title by remember(initialNote) { mutableStateOf(initialNote?.title ?: "") }
    var subjectName by remember(initialNote) {
        mutableStateOf(
            initialNote?.let { it.subjectName.ifBlank { it.subjectCode } } ?: ""
        )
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
            category = initialNote?.category ?: "",
            subjectCode = initialNote?.subjectCode ?: "",
            subjectName = subjectName.trim(),
            timestamp = System.currentTimeMillis(),
            isImportant = initialNote?.isImportant ?: false,
            isCompleted = initialNote?.isCompleted ?: false,
            isPinned = initialNote?.isPinned ?: false,
            isFavorite = initialNote?.isFavorite ?: false,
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
            val savedId = viewModel.saveNoteFromEditor(note, context)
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
            spans = RichTextNoteHelper.toggleFormattingOnRange(
                spans = spans,
                rangeStart = start,
                rangeEnd = end,
                action = action,
                textLength = contentField.text.length
            )
            activeStyle = RichTextNoteHelper.styleAtOffset(spans, end)
        } else {
            activeStyle = when (action) {
                RichFormatAction.BOLD -> activeStyle.copy(bold = !activeStyle.bold)
                RichFormatAction.ITALIC -> activeStyle.copy(italic = !activeStyle.italic)
                RichFormatAction.UNDERLINE -> activeStyle.copy(underline = !activeStyle.underline)
                RichFormatAction.STRIKETHROUGH -> activeStyle.copy(strikethrough = !activeStyle.strikethrough)
                RichFormatAction.LARGE_SIZE -> activeStyle.copy(fontSizeSp = 21f)
                RichFormatAction.DEFAULT_SIZE -> activeStyle.copy(fontSizeSp = 0f)
            }
        }
    }

    fun applyFontSize(targetSizeSp: Float) {
        val clamped = targetSizeSp.coerceIn(
            RichTextNoteHelper.MIN_NOTE_FONT_SP,
            RichTextNoteHelper.MAX_NOTE_FONT_SP
        )
        val sel = contentField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)

        if (end > start) {
            spans = RichTextNoteHelper.setFontSizeOnRange(
                spans = spans,
                rangeStart = start,
                rangeEnd = end,
                targetFontSizeSp = clamped,
                textLength = contentField.text.length
            )
            activeStyle = RichTextNoteHelper.styleAtOffset(spans, end)
        } else {
            activeStyle = activeStyle.copy(fontSizeSp = clamped)
        }
    }

    // Indicator reflects selected range style OR current typing style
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

    val currentDisplayedFontSize = if (indicatorStyle.fontSizeSp >= RichTextNoteHelper.MIN_NOTE_FONT_SP) {
        indicatorStyle.fontSizeSp.toInt()
    } else {
        RichTextNoteHelper.DEFAULT_NOTE_FONT_SP.toInt()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .testTag("rich_note_editor_screen")
    ) {
        // 35% Smaller Top Bar
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { performSave(isAutoSave = true) },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("note_editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back and Auto Save",
                        tint = palette.textMain,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = if (initialNote == null) "নতুন নোট তৈরি হচ্ছে" else "নোট এডিট হচ্ছে",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { performSave(isAutoSave = false) },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("note_editor_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Save Note",
                        tint = palette.accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Scrollable Editor with Sticky Formatting Toolbar pinned right above Note Body
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "editor_title_subject") {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    // 1. 40% Smaller Title Input Box
                    Text(
                        text = "শিরোনাম লিখুন",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 11.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp)
                        ) {
                            if (title.isEmpty()) {
                                Text(
                                    text = "নোটের শিরোনাম...",
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                            BasicTextField(
                                value = title,
                                onValueChange = { title = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMain,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                cursorBrush = SolidColor(palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("note_editor_title_input")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. 40% Smaller Subject Name Input Box ("বিষয়ের নাম")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "বিষয়ের নাম",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 11.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "(অপশনাল)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMuted,
                                fontSize = 10.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp)
                        ) {
                            if (subjectName.isEmpty()) {
                                Text(
                                    text = "যেমন: C++ প্রোগ্রামিং, ফিজিক্স-২...",
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                            BasicTextField(
                                value = subjectName,
                                onValueChange = { subjectName = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMain,
                                    fontSize = 12.5.sp
                                ),
                                cursorBrush = SolidColor(palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("note_editor_subject_name_input")
                            )
                        }
                    }
                }
            }

            // Sticky Formatting Toolbar ABOVE Note Body (Stays fixed when keyboard opens & Title scrolls away)
            stickyHeader(key = "sticky_format_toolbar") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.background)
                        .padding(vertical = 4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_formatting_sticky_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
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
                            }

                            // Font Size Stepper (5..40) + Reset on Chip Tap
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.background,
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            applyFontSize((currentDisplayedFontSize - 2).toFloat())
                                        }
                                        .testTag("format_size_down_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Font Size Down",
                                            tint = palette.textMain,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (indicatorStyle.fontSizeSp >= RichTextNoteHelper.MIN_NOTE_FONT_SP) {
                                        palette.accent.copy(alpha = 0.16f)
                                    } else {
                                        palette.background
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (indicatorStyle.fontSizeSp >= RichTextNoteHelper.MIN_NOTE_FONT_SP) palette.accent else palette.border
                                    ),
                                    modifier = Modifier
                                        .height(30.dp)
                                        .clickable {
                                            applyRichAction(RichFormatAction.DEFAULT_SIZE)
                                        }
                                        .testTag("format_size_chip")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        Text(
                                            text = "${currentDisplayedFontSize}sp",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textMain,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.background,
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            applyFontSize((currentDisplayedFontSize + 2).toFloat())
                                        }
                                        .testTag("format_size_up_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Font Size Up",
                                            tint = palette.textMain,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Full Note Body Box
            item(key = "note_editor_body_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.2.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 360.dp)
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
                                val oldSel = contentField.selection
                                if (newVal.text != oldText) {
                                    spans = RichTextNoteHelper.applyTextChange(
                                        oldText = oldText,
                                        newText = newVal.text,
                                        oldSpans = spans,
                                        activeStyle = activeStyle
                                    )
                                } else if (newVal.selection != oldSel) {
                                    // Sync cursor style ONLY when user moves cursor/selection without typing
                                    val pos = minOf(newVal.selection.start, newVal.selection.end)
                                    activeStyle = RichTextNoteHelper.styleAtOffset(spans, pos)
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
                                baseFontSizeSp = RichTextNoteHelper.DEFAULT_NOTE_FONT_SP
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 330.dp)
                                .testTag("note_editor_body_input")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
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
        shape = RoundedCornerShape(8.dp),
        color = if (isActive) palette.accent else palette.background,
        border = BorderStroke(1.dp, if (isActive) palette.accent else palette.border),
        modifier = Modifier
            .size(32.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) palette.onAccent else palette.textMain,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun NoteCardItem(
    note: StudyNote,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val effectiveSubject = note.subjectName.ifBlank { note.subjectCode }
    val preview25Words = remember(note.content) { truncateToWords(note.content, 25) }
    val spans = remember(note.formattedSpansJson) {
        RichTextNoteHelper.parseSpans(note.formattedSpansJson)
    }
    val annotatedBody = remember(preview25Words, spans) {
        RichTextNoteHelper.buildRichAnnotatedString(preview25Words, spans, baseFontSizeSp = 13.5f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("note_card_${note.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(
            1.dp,
            if (note.isPinned) palette.accent.copy(alpha = 0.45f) else palette.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (note.isPinned) 2.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (effectiveSubject.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = palette.accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = effectiveSubject,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "সাধারণ নোট",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Pin, Star (Favorite), Delete Icons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("note_pin_${note.id}")
                    ) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (note.isPinned) palette.accent else palette.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("note_fav_${note.id}")
                    ) {
                        Icon(
                            imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite Note",
                            tint = if (note.isFavorite) AccentAmber else palette.textMuted,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("note_delete_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = AccentClash.copy(alpha = 0.78f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = palette.textMain
            )

            if (preview25Words.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = annotatedBody,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMuted,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}

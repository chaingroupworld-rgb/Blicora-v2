package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DailyRoutineTask
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import java.util.Locale

@Composable
fun DailyRoutineScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val allTasks by viewModel.allDailyTasks.collectAsStateWithLifecycle()
    val sevenDays = viewModel.allSevenDays

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyRoutineTask?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            viewModel.syncRoutineNotifications(context)
            Toast.makeText(context, "রুটিন এলার্ট চালু হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(allTasks) {
        viewModel.syncRoutineNotifications(context)
    }

    val sortedTasks = remember(allTasks, sevenDays) {
        allTasks.sortedWith(
            compareBy<DailyRoutineTask> { task ->
                val idx = sevenDays.indexOf(task.dayOfWeek)
                if (idx == -1) Int.MAX_VALUE else idx
            }.thenBy { it.startMinutesFromMidnight() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("daily_routine_screen")
    ) {
        // 35% Smaller Top Header with Back Button returning to Three-Line Menu
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("daily_routine_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Menu",
                        tint = palette.textMain,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "দৈনিক রুটিন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "প্রতিদিনের কাজ ও সময়সূচী (${sortedTasks.size}টি) • অফলাইন এলার্ট",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    TextButton(
                        onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("daily_routine_notif_perm_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Enable Notification",
                            tint = AccentBlip,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "এলার্ট দিন",
                            color = AccentBlip,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // "+ Add Routine" Bar directly below Header
        Surface(
            color = palette.surface,
            border = BorderStroke(1.dp, AccentBlip.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .clickable {
                    editingTask = null
                    showEditorDialog = true
                }
                .testTag("daily_routine_add_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AccentBlip)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "রুটিন যুক্ত করুন",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "রুটিন যুক্ত করুন",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.5.sp
                        )
                    )
                    Text(
                        text = "দিন, শুরুর সময় ও কাজ যোগ করতে + আইকনে ক্লিক করুন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }

        // Full-Line Daily Routine Entries List
        if (sortedTasks.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.EventNote,
                title = "কোনো দৈনিক রুটিন যুক্ত করা হয়নি",
                description = "উপরের '+' বাটনে ক্লিক করে আপনার প্রতিদিনের রুটিন যুক্ত করুন।"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sortedTasks, key = { it.id }) { task ->
                    DailyRoutineFullLineRow(
                        task = task,
                        onEditClick = {
                            editingTask = task
                            showEditorDialog = true
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    if (showEditorDialog) {
        DailyRoutineEditorDialog(
            sevenDays = sevenDays,
            initialTask = editingTask,
            onDismiss = {
                showEditorDialog = false
                editingTask = null
            },
            onSave = { savedTask ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.saveDailyRoutineTask(savedTask)
                viewModel.syncRoutineNotifications(context)
                showEditorDialog = false
                editingTask = null
            },
            onDelete = if (editingTask != null) {
                {
                    editingTask?.let { viewModel.deleteDailyRoutineTask(it.id) }
                    viewModel.syncRoutineNotifications(context)
                    showEditorDialog = false
                    editingTask = null
                }
            } else null
        )
    }
}

@Composable
private fun DailyRoutineFullLineRow(
    task: DailyRoutineTask,
    onEditClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_routine_row_${task.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentRipple.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = task.dayOfWeek,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentRipple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentBlip.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AccentBlip,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = task.formattedTimeRange(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AccentBlip,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = task.taskDescription,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textMain,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp
                    )
                )
            }

            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("daily_routine_edit_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "রুটিন এডিট করুন",
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyRoutineEditorDialog(
    sevenDays: List<String>,
    initialTask: DailyRoutineTask?,
    onDismiss: () -> Unit,
    onSave: (DailyRoutineTask) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val palette = LocalBlicoraPalette.current
    val isEditing = initialTask != null

    var selectedDay by remember { mutableStateOf(initialTask?.dayOfWeek ?: "") }
    var showDayPickerPopup by remember { mutableStateOf(false) }

    var startHourText by remember {
        mutableStateOf(initialTask?.startHour?.let { String.format(Locale.ENGLISH, "%02d", it) } ?: "")
    }
    var startMinuteText by remember {
        mutableStateOf(initialTask?.startMinute?.let { String.format(Locale.ENGLISH, "%02d", it) } ?: "")
    }
    var startAmPm by remember { mutableStateOf(initialTask?.startAmPm ?: "AM") }

    var endHourText by remember {
        mutableStateOf(initialTask?.endHour?.let { String.format(Locale.ENGLISH, "%02d", it) } ?: "")
    }
    var endMinuteText by remember {
        mutableStateOf(initialTask?.endMinute?.let { String.format(Locale.ENGLISH, "%02d", it) } ?: "")
    }
    var endAmPm by remember { mutableStateOf(initialTask?.endAmPm ?: "AM") }

    var taskText by remember { mutableStateOf(initialTask?.taskDescription ?: "") }

    val parsedStartHour = startHourText.toIntOrNull()
    val parsedStartMinute = if (startHourText.isNotBlank() && startMinuteText.isBlank()) {
        0
    } else {
        startMinuteText.toIntOrNull()
    }
    val isStartTimeValid = parsedStartHour != null && parsedStartHour in 1..12 &&
        parsedStartMinute != null && parsedStartMinute in 0..59

    val hasAnyEndInput = endHourText.isNotBlank() || endMinuteText.isNotBlank()
    val parsedEndHour = endHourText.toIntOrNull()
    val parsedEndMinute = if (endHourText.isNotBlank() && endMinuteText.isBlank()) {
        0
    } else {
        endMinuteText.toIntOrNull()
    }
    val isEndTimeValid = !hasAnyEndInput || (
        parsedEndHour != null && parsedEndHour in 1..12 &&
            parsedEndMinute != null && parsedEndMinute in 0..59
        )

    val canSubmit = selectedDay.isNotBlank() &&
        isStartTimeValid &&
        isEndTimeValid &&
        taskText.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = if (isEditing) "আপনার রুটিন এডিট করুন" else "আপনার রুটিন যুক্ত করুন",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. দিন নির্বাচন করুন -> Custom Select Box -> 7-day Popup
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "দিন নির্বাচন করুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.background,
                        border = BorderStroke(
                            1.dp,
                            if (selectedDay.isNotBlank()) palette.accent else palette.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDayPickerPopup = true }
                            .testTag("daily_day_select_box")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = if (selectedDay.isNotBlank()) palette.accent else palette.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedDay.ifBlank { "শনিবার - শুক্রবার নির্বাচন করুন" },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedDay.isNotBlank()) palette.textMain else palette.textMuted,
                                        fontWeight = if (selectedDay.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select day",
                                tint = palette.textMuted
                            )
                        }
                    }
                }

                // 2. কাজ শুরু করার সময় নির্বাচন করুন (AM/PM + ঘণ্টা + মিনিট)
                TimeInputSection(
                    label = "কাজ শুরু করার সময় নির্বাচন করুন",
                    hourText = startHourText,
                    minuteText = startMinuteText,
                    amPm = startAmPm,
                    onHourChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        val num = digits.toIntOrNull()
                        if (digits.isEmpty() || (num != null && num <= 12)) {
                            startHourText = digits
                        }
                    },
                    onMinuteChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        val num = digits.toIntOrNull()
                        if (digits.isEmpty() || (num != null && num <= 59)) {
                            startMinuteText = digits
                        }
                    },
                    onAmPmChange = { startAmPm = it },
                    hourTestTag = "daily_start_hour",
                    minuteTestTag = "daily_start_minute"
                )

                // 3. কাজ শেষ করার সময় নির্বাচন করুন (Optional, same layout)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "কাজ শেষ করার সময় নির্বাচন করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (hasAnyEndInput) "বাদ দিন" else "(ঐচ্ছিক)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (hasAnyEndInput) AccentClash else palette.textMuted,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = hasAnyEndInput) {
                                    endHourText = ""
                                    endMinuteText = ""
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    TimeInputFieldsRow(
                        hourText = endHourText,
                        minuteText = endMinuteText,
                        amPm = endAmPm,
                        onHourChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            val num = digits.toIntOrNull()
                            if (digits.isEmpty() || (num != null && num <= 12)) {
                                endHourText = digits
                            }
                        },
                        onMinuteChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            val num = digits.toIntOrNull()
                            if (digits.isEmpty() || (num != null && num <= 59)) {
                                endMinuteText = digits
                            }
                        },
                        onAmPmChange = { endAmPm = it },
                        hourTestTag = "daily_end_hour",
                        minuteTestTag = "daily_end_minute"
                    )
                }

                // 4. কোন কাজ ওই সময়ে করবেন
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "কোন কাজ ওই সময়ে করবেন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    OutlinedTextField(
                        value = taskText,
                        onValueChange = { taskText = it },
                        placeholder = {
                            Text(
                                text = "যেমন: ম্যাথমেটিক্স প্র্যাকটিস / ল্যাব রিপোর্ট লেখা",
                                color = palette.textMuted,
                                fontSize = 13.sp
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.background,
                            unfocusedContainerColor = palette.background,
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textMain,
                            unfocusedTextColor = palette.textMain
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_task_input")
                    )
                }

                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = AccentClash,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "এই রুটিন মুছে ফেলুন",
                            color = AccentClash,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sH = parsedStartHour ?: return@Button
                    val sM = parsedStartMinute ?: 0
                    val eH = if (hasAnyEndInput) parsedEndHour else null
                    val eM = if (hasAnyEndInput && eH != null) (parsedEndMinute ?: 0) else null
                    val eAmPm = if (eH != null) endAmPm else null

                    onSave(
                        DailyRoutineTask(
                            id = initialTask?.id ?: 0L,
                            dayOfWeek = selectedDay,
                            startHour = sH,
                            startMinute = sM,
                            startAmPm = startAmPm,
                            endHour = eH,
                            endMinute = eM,
                            endAmPm = eAmPm,
                            taskDescription = taskText.trim(),
                            createdAt = initialTask?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlip,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("daily_submit_btn")
            ) {
                Text(
                    text = if (isEditing) "আপডেট করুন" else "যুক্ত করুন",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = palette.textMain)
            }
        }
    )

    // Custom 7-Day Selection Popup (শনিবার থেকে শুক্রবার)
    if (showDayPickerPopup) {
        Dialog(onDismissRequest = { showDayPickerPopup = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_7day_custom_popup")
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = "দিন নির্বাচন করুন (৭ দিন)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                    HorizontalDivider(color = palette.border)
                    sevenDays.forEachIndexed { index, day ->
                        val isSelected = day == selectedDay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedDay = day
                                    showDayPickerPopup = false
                                }
                                .background(
                                    if (isSelected) palette.accent.copy(alpha = 0.10f) else Color.Transparent
                                )
                                .padding(horizontal = 18.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.accent else palette.textMain,
                                    fontSize = 15.sp
                                )
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (index < sevenDays.lastIndex) {
                            HorizontalDivider(color = palette.border.copy(alpha = 0.55f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeInputSection(
    label: String,
    hourText: String,
    minuteText: String,
    amPm: String,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onAmPmChange: (String) -> Unit,
    hourTestTag: String,
    minuteTestTag: String
) {
    val palette = LocalBlicoraPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            )
        )
        TimeInputFieldsRow(
            hourText = hourText,
            minuteText = minuteText,
            amPm = amPm,
            onHourChange = onHourChange,
            onMinuteChange = onMinuteChange,
            onAmPmChange = onAmPmChange,
            hourTestTag = hourTestTag,
            minuteTestTag = minuteTestTag
        )
    }
}

@Composable
private fun TimeInputFieldsRow(
    hourText: String,
    minuteText: String,
    amPm: String,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onAmPmChange: (String) -> Unit,
    hourTestTag: String,
    minuteTestTag: String
) {
    val palette = LocalBlicoraPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = hourText,
            onValueChange = onHourChange,
            placeholder = {
                Text(
                    text = "ঘণ্টা",
                    fontSize = 12.sp,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.background,
                unfocusedContainerColor = palette.background,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.border
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(hourTestTag)
        )

        Text(
            text = ":",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            )
        )

        OutlinedTextField(
            value = minuteText,
            onValueChange = onMinuteChange,
            placeholder = {
                Text(
                    text = "মিনিট",
                    fontSize = 12.sp,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = palette.textMain
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.background,
                unfocusedContainerColor = palette.background,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.border
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(minuteTestTag)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("AM", "PM").forEach { period ->
                val selected = amPm == period
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) AccentBlip else palette.background,
                    border = BorderStroke(1.dp, if (selected) AccentBlip else palette.border),
                    modifier = Modifier
                        .clickable { onAmPmChange(period) }
                        .height(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = period,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else palette.textMain
                            )
                        )
                    }
                }
            }
        }
    }
}

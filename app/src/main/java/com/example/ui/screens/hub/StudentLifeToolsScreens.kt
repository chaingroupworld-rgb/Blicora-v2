package com.example.ui.screens.hub

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MessExpense
import com.example.data.model.StudentAssignment
import com.example.data.repository.HubData
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import kotlinx.coroutines.delay

// ======================================================================
// 1. POMODORO FOCUS TIMER (পোমোডোরো স্টাডি টাইমার)
// ======================================================================
@Composable
fun PomodoroTimerScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val focusRecords by viewModel.focusRecords.collectAsStateWithLifecycle()

    var isRunning by remember { mutableStateOf(false) }
    var isBreakMode by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) } // 25 minutes
    var selectedSubject by remember { mutableStateOf("ডাটা স্ট্রাকচার ও অ্যালগরিদম") }

    val totalMinutesToday = remember(focusRecords) {
        focusRecords.sumOf { it.minutes }
    }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        } else if (isRunning && secondsLeft == 0) {
            isRunning = false
            if (!isBreakMode) {
                viewModel.logFocusSession(selectedSubject, 25)
                Toast.makeText(context, "🎉 ফোকাস সেশন সম্পন্ন! ৫ মিনিটের বিরতি নিন।", Toast.LENGTH_LONG).show()
                isBreakMode = true
                secondsLeft = 5 * 60
            } else {
                Toast.makeText(context, "☕ বিরতি শেষ! পরবর্তী স্টাডি সেশন শুরু করুন।", Toast.LENGTH_LONG).show()
                isBreakMode = false
                secondsLeft = 25 * 60
            }
        }
    }

    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)
    val maxSeconds = if (isBreakMode) 5 * 60f else 25 * 60f
    val progress = secondsLeft / maxSeconds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "পোমোডোরো স্টাডি টাইমার",
            subtitle = "২৫ মিনিট অবিরাম পড়ালেখা ও ৫ মিনিট রিফ্রেশিং বিরতি",
            icon = Icons.Default.Timer,
            accentColor = Color(0xFFEA580C),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mode Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isBreakMode) Color(0xFFECFDF5) else Color(0xFFFFF7ED),
                border = BorderStroke(1.dp, if (isBreakMode) Color(0xFFA7F3D0) else Color(0xFFFFEDD5))
            ) {
                Text(
                    text = if (isBreakMode) "☕ বিরতির সময় (৫ মিনিট)" else "🎯 গভীর ফোকাস সেশন (২৫ মিনিট)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isBreakMode) Color(0xFF047857) else Color(0xFFC2410C),
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Circular Timer
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 14.dp,
                    color = if (isBreakMode) Color(0xFF10B981) else Color(0xFFEA580C),
                    trackColor = Color(0xFFE2E8F0)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            color = palette.textMain,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Text(
                        text = if (isRunning) "চলমান..." else "বিরতিহীন মনোযোগ",
                        style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                    )
                }
            }

            // Timer Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                IconButton(
                    onClick = {
                        isRunning = false
                        secondsLeft = if (isBreakMode) 5 * 60 else 25 * 60
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = palette.textMuted)
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Play / Pause Button
                Button(
                    onClick = { isRunning = !isRunning },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBreakMode) Color(0xFF10B981) else Color(0xFFEA580C)
                    ),
                    modifier = Modifier
                        .size(70.dp)
                        .testTag("pomodoro_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Toggle",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Daily Stats Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("আজকের স্টাডি", style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted))
                        Text(
                            text = "$totalMinutesToday মিনিট",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFEA580C))
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("মোট সেশন", style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted))
                        Text(
                            text = "${focusRecords.size} বার",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                        )
                    }
                }
            }
        }
    }
}

// ======================================================================
// 2. ASSIGNMENT & LAB REPORT TRACKER (অ্যাসাইনমেন্ট ট্র্যাকার)
// ======================================================================
@Composable
fun AssignmentTrackerScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val assignments by viewModel.assignments.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "অ্যাসাইনমেন্ট ও ল্যাব রিপোর্ট ট্র্যাকার",
            subtitle = "জমা দেওয়ার ডেডলাইন ও কাজের অগ্রগতি নোট",
            icon = Icons.Default.Assignment,
            accentColor = Color(0xFF16A34A),
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "মোট টাস্ক: ${assignments.size} | সম্পন্ন: ${assignments.count { it.isCompleted }}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMuted)
            )

            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                modifier = Modifier.testTag("add_assignment_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("নতুন টাস্ক", fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (assignments.isEmpty()) {
                item {
                    EmptyToolContentState(message = "কোনো পেন্ডিং অ্যাসাইনমেন্ট নেই! 'নতুন টাস্ক' বাটনে ক্লিক করে যোগ করুন।")
                }
            } else {
                items(assignments) { task ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isCompleted) palette.surface.copy(alpha = 0.6f) else palette.surface
                        ),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { viewModel.toggleAssignment(task) },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF16A34A))
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (task.isCompleted) palette.textMuted else palette.textMain
                                    )
                                )
                                Text(
                                    text = "বিষয়: ${task.subject} • ডেডলাইন: ${task.dueDate}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted, fontSize = 12.sp)
                                )
                            }

                            IconButton(onClick = { viewModel.deleteAssignment(task) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("আগামী রবিবার") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("নতুন অ্যাসাইনমেন্ট বা ল্যাব রিপোর্ট", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("অ্যাসাইনমেন্টের নাম বা বিষয়বস্তু") },
                        placeholder = { Text("উদা: স্ট্যাক ল্যাব রিপোর্ট #৩") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("বিষয়ের নাম") },
                        placeholder = { Text("উদা: ডাটা স্ট্রাকচার") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("জমা দেওয়ার তারিখ") },
                        placeholder = { Text("উদা: আগামী সোমবার") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.addAssignment(title, subject, dueDate)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ======================================================================
// 3. CAMPUS MESS & DAILY EXPENSE (মেস ও হোস্টেল খরচ ম্যানেজার)
// ======================================================================
@Composable
fun MessExpenseTrackerScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val expenses by viewModel.messExpenses.collectAsStateWithLifecycle()
    var showAddExpenseDialog by remember { mutableStateOf(false) }

    val totalSpent = remember(expenses) {
        expenses.sumOf { it.amount }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "মেস ও ডেইলি খরচ ম্যানেজার",
            subtitle = "ছাত্রাবাস মিল, রুম ভাড়া, বই ও হাতখরচ হিসাব",
            icon = Icons.Default.Paid,
            accentColor = Color(0xFF059669),
            onBack = onBack
        )

        // Monthly Summary Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("চলতি মাসের মোট খরচ", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF065F46)))
                    Text(
                        text = "৳ ${String.format("%.0f", totalSpent)}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = Color(0xFF047857))
                    )
                }

                Button(
                    onClick = { showAddExpenseDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("খরচ যোগ")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (expenses.isEmpty()) {
                item {
                    EmptyToolContentState(message = "কোনো খরচের হিসাব নেই। 'খরচ যোগ' বাটনে ক্লিক করে এন্ট্রি দিন।")
                }
            } else {
                items(expenses) { exp ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = exp.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = palette.textMain)
                                )
                                Text(
                                    text = exp.category,
                                    style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "৳ ${String.format("%.0f", exp.amount)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                IconButton(onClick = { viewModel.deleteMessExpense(exp) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddExpenseDialog) {
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("খাবার/মিল") }

        AlertDialog(
            onDismissRequest = { showAddExpenseDialog = false },
            title = { Text("নতুন খরচ যুক্ত করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("বিবরণ") },
                        placeholder = { Text("উদা: মেস মিল খরচ / বই কেনা") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("টাকার পরিমাণ (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("ক্যাটাগরি নির্বাচন করুন:", style = MaterialTheme.typography.labelSmall)
                    LazyColumn(modifier = Modifier.height(110.dp)) {
                        items(listOf("খাবার/মিল", "রুম ভাড়া", "বই/ফটোকপি", "বিদ্যুৎ/ওয়াইফাই", "অন্যান্য")) { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { category = cat }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (category == cat) Icons.Default.CheckCircle else Icons.Default.Paid,
                                    contentDescription = null,
                                    tint = if (category == cat) Color(0xFF059669) else Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(cat, fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            viewModel.addMessExpense(title, amt, category)
                            showAddExpenseDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Text("যুক্ত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddExpenseDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

// ======================================================================
// 4. DIPLOMA RESUME & CV BUILDER (সিভি ও রেজুমে মেকার)
// ======================================================================
@Composable
fun DiplomaResumeBuilderScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf(activeUser?.fullName ?: "") }
    var mobile by remember { mutableStateOf(activeUser?.mobile ?: "") }
    var email by remember { mutableStateOf(activeUser?.email ?: "") }
    var polytechnic by remember { mutableStateOf(activeUser?.polytechnicName ?: "") }
    var department by remember { mutableStateOf(activeUser?.departmentName ?: "") }
    var skills by remember { mutableStateOf("C++, Python, AutoCAD, Circuit Troubleshooting") }
    var attachmentCompany by remember { mutableStateOf("3-month Industrial Attachment at Summit Power") }

    val formattedCvText = """
========================================
CURRICULUM VITAE
========================================
নাম: $name
মোবাইল: $mobile | ইমেইল: $email
ইনস্টিটিউট: $polytechnic
ডিপার্টমেন্ট: $department
সেমিস্টার: ${activeUser?.semester ?: 8}ম সেমিস্টার

শিক্ষাগত যোগ্যতা:
• ডিপ্লোমা ইন ইঞ্জিনিয়ারিং (বাংলাদেশ কারিগরি শিক্ষা বোর্ড)
  ইনস্টিটিউট: $polytechnic
  ডিপার্টমেন্ট: $department

কারিগরি দক্ষতাসমূহ (Technical Skills):
• $skills

ইন্ডাস্ট্রিয়াল এটাচমেন্ট ও ইন্টার্নশিপ:
• $attachmentCompany

প্রজেক্ট অভিজ্ঞতা:
• Smart IoT & Embedded Systems Final Year Project
========================================
    """.trimIndent()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "ডিপ্লোমা সিভি ও রেজুমে মেকার",
            subtitle = "ইঞ্জিনিয়ারিং চাকরির উপযোগী প্রফেশনাল ১-পেজ সিভি",
            icon = Icons.Default.Description,
            accentColor = Color(0xFF0284C7),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("আপনার তথ্য সম্পাদনা করুন:", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("পূর্ণ নাম") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = skills,
                            onValueChange = { skills = it },
                            label = { Text("টেকনিক্যাল স্কিলসমূহ") },
                            placeholder = { Text("C++, AutoCAD, PLC, Python") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = attachmentCompany,
                            onValueChange = { attachmentCompany = it },
                            label = { Text("ইন্ডাস্ট্রিয়াল এটাচমেন্ট প্রতিষ্ঠান") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("সিভি প্রিভিউ (Formatted Output):", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(formattedCvText))
                                Toast.makeText(context, "সিভি ফরম্যাট কপি হয়েছে!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFF0284C7))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = formattedCvText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }
    }
}

// ======================================================================
// 5. EXAM & NOTICE COUNTDOWN (বোর্ড নোটিস ও কাউন্টডাউন)
// ======================================================================
@Composable
fun ExamNoticeCountdownScreen(
    onBack: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        HubToolTopBar(
            title = "বোর্ড নোটিস ও পরীক্ষার কাউন্টডাউন",
            subtitle = "বিটিইবি সেমিস্টার ফাইনাল ও ফরম ফিলাপ ডেডলাইন",
            icon = Icons.Default.HourglassTop,
            accentColor = Color(0xFFE11D48),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(HubData.examCountdowns) { notice ->
                val now = System.currentTimeMillis()
                val diffMillis = (notice.targetTimestamp - now).coerceAtLeast(0L)
                val daysRemaining = diffMillis / (1000 * 60 * 60 * 24)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFFE4E6)
                            ) {
                                Text(
                                    text = notice.tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFE11D48),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Text(
                                text = "তারিখ: ${notice.eventDateStr}",
                                style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain
                            )
                        )

                        Text(
                            text = notice.details,
                            style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFF1F2),
                            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "সময় বাকি আছে:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF9F1239))
                                )
                                Text(
                                    text = "$daysRemaining দিন",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = Color(0xFFE11D48), fontSize = 18.sp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

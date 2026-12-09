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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentNeon
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

@Composable
fun FacebookMenuScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    onProfileClick: () -> Unit
) {
    BackHandler {
        onBack()
    }

    val context = LocalContext.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val allDailyTasks by viewModel.allDailyTasks.collectAsStateWithLifecycle()
    val campusGroups by viewModel.campusGroups.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val palette = LocalBlicoraPalette.current

    var showReportDialog by remember { mutableStateOf(false) }
    var reportText by remember { mutableStateOf("") }
    var selectedInfoDialogTitle by remember { mutableStateOf<String?>(null) }
    var selectedInfoDialogContent by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
    ) {
        // 35% Smaller Top Navigation Header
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
                        .testTag("menu_back_button")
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
                    text = "মেনু",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.5.sp
                    )
                )
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            // 1. TOP PROFILE BOX (Preserved as requested)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onProfileClick)
                    .testTag("menu_profile_box"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                                CircleShape
                            )
                    ) {
                        Text(
                            text = (activeUser?.fullName?.take(1) ?: "B").uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeUser?.fullName ?: "শিক্ষার্থী",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${activeUser?.departmentName ?: "পলিটেকনিক"} • ${activeUser?.semester ?: 1}ম পর্ব",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = palette.accent,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = palette.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ROW 1: টুলস (Tools) | ডার্ক থিম / লাইট থিম (Dynamic!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "টুলস",
                    subtitle = "সিজিপিএ, সিলেবাস ও টুলস",
                    icon = Icons.Default.Build,
                    accentColor = AccentRipple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_open_tools"),
                    onClick = { viewModel.openToolsScreen() }
                )
                MenuShortcutCard(
                    title = if (isDarkTheme) "লাইট থিম" else "ডার্ক থিম",
                    subtitle = if (isDarkTheme) "লাইট মোডে ফিরুন" else "রাতের আরামদায়ক মোড",
                    icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    accentColor = AccentNeon,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_toggle_theme"),
                    onClick = { viewModel.toggleDarkTheme() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ROW 2: গ্রুপ | ভেরিফাইড ব্যাজ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "গ্রুপ",
                    subtitle = "জয়েন করা: ${campusGroups.count { it.isJoined }}টি গ্রুপ",
                    icon = Icons.Default.Groups,
                    accentColor = AccentAura,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_groups"),
                    onClick = { viewModel.openAcademicScreen("groups") }
                )
                MenuShortcutCard(
                    title = "ভেরিফাইড ব্যাজ",
                    subtitle = "স্টুডেন্ট ভেরিফিকেশন স্ট্যাটাস",
                    icon = Icons.Default.Verified,
                    accentColor = AccentRipple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_verified_badge"),
                    onClick = {
                        selectedInfoDialogTitle = "ভেরিফাইড ব্যাজ"
                        selectedInfoDialogContent = "আপনার প্রোফাইল: ${activeUser?.fullName ?: "শিক্ষার্থী"}\nরোল: ${activeUser?.classRoll ?: "—"}\nপ্রতিষ্ঠান: ${activeUser?.polytechnicName ?: "—"}\n\nসঠিক বোর্ড রোল ও স্টুডেন্ট আইডি যাচাইয়ের পর ভেরিফাইড ব্যাজ সক্রিয় করা হয়।"
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ROW 3: নোট তৈরি করুন | দৈনিক রুটিন
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "Notebook",
                    subtitle = "সংরক্ষিত নোট: ${allNotes.size}টি",
                    icon = Icons.Default.EditNote,
                    accentColor = AccentAmber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_open_notes"),
                    onClick = { viewModel.openAcademicScreen("notes") }
                )
                MenuShortcutCard(
                    title = "দৈনিক রুটিন",
                    subtitle = if (allDailyTasks.isEmpty()) "আজকের কার্যক্রম ও পড়াশোনা" else "যুক্ত করা হয়েছে: ${allDailyTasks.size}টি",
                    icon = Icons.Default.EventNote,
                    accentColor = AccentBlip,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_daily_routine"),
                    onClick = { viewModel.openAcademicScreen("daily_routine") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ROW 4: ক্লাস রুটিন | টিচার্স রুটিন
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "ক্লাস রুটিন",
                    subtitle = "ডিপার্টমেন্ট রুটিন ও ইমেজ",
                    icon = Icons.Default.CalendarMonth,
                    accentColor = AccentBlip,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_class_routine"),
                    onClick = { viewModel.openAcademicScreen("routine") }
                )
                MenuShortcutCard(
                    title = "টিচার্স রুটিন",
                    subtitle = "শিক্ষকদের ছবি ও রুটিন খুঁজুন",
                    icon = Icons.Default.School,
                    accentColor = AccentAura,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_teachers_routine"),
                    onClick = { viewModel.openAcademicScreen("teacher_routine") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ROW 5: গেমস | মডারেটর (Exact same card style as Tools, Theme, Verified Badge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuShortcutCard(
                    title = "গেমস",
                    subtitle = "টেক কুইজ ও আর্কেড এরিনা",
                    icon = Icons.Default.SportsEsports,
                    accentColor = AccentClash,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_open_games"),
                    onClick = { viewModel.openAcademicScreen("clash") }
                )
                MenuShortcutCard(
                    title = "মডারেটর",
                    subtitle = "কমিউনিটি ও বোর্ড পরিচালনা",
                    icon = Icons.Default.AdminPanelSettings,
                    accentColor = AccentRipple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_moderator"),
                    onClick = {
                        selectedInfoDialogTitle = "মডারেটর প্যানেল"
                        selectedInfoDialogContent = "ক্যাম্পাস কমিউনিটি ও বোর্ড মডারেটর টুলস এখানে পরিচালিত হবে। কোনো অনুপযুক্ত পোস্ট বা সমস্যার ক্ষেত্রে নিচের 'সমস্যার সম্পর্কে রিপোর্ট করুন' অপশন ব্যবহার করুন।"
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // SINGLE-LINE POLICY & SUPPORT LIST
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column {
                    SingleLineMenuItem(
                        title = "Privacy Policy",
                        subtitle = "গোপনীয়তা নীতি ও তথ্য সুরক্ষা",
                        icon = Icons.Default.Lock,
                        accentColor = AccentRipple,
                        onClick = {
                            selectedInfoDialogTitle = "Privacy Policy (গোপনীয়তা নীতি)"
                            selectedInfoDialogContent = "Blicora আপনার শিক্ষার্থী তথ্য, ক্লাস রুটিন, স্টাডি নোট ও সিজিপিএ হিসাব আপনার ডিভাইসেই নিরাপদে সংরক্ষণ করে এবং কোনো তৃতীয় পক্ষের সাথে শেয়ার করে না।"
                        }
                    )
                    HorizontalDivider(color = palette.border)

                    SingleLineMenuItem(
                        title = "Terms and Conditions",
                        subtitle = "ব্যবহারের নিয়ম ও শর্তাবলী",
                        icon = Icons.Default.Description,
                        accentColor = AccentBlip,
                        onClick = {
                            selectedInfoDialogTitle = "Terms and Conditions (শর্তাবলী)"
                            selectedInfoDialogContent = "Blicora পলিটেকনিক শিক্ষার্থীদের পড়াশোনা ও ইতিবাচক ক্যাম্পাস কমিউনিটির জন্য তৈরি। কমিউনিটি ফিডে সর্বদা সম্মানজনক ও শিক্ষামূলক আচরণ বজায় রাখুন।"
                        }
                    )
                    HorizontalDivider(color = palette.border)

                    SingleLineMenuItem(
                        title = "Help Center",
                        subtitle = "সাধারণ প্রশ্নোত্তর ও সহায়তা",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        accentColor = AccentAura,
                        onClick = {
                            selectedInfoDialogTitle = "Help Center (সহায়তা কেন্দ্র)"
                            selectedInfoDialogContent = "• টুলস মেনু থেকে BTEB সিজিপিএ ক্যালকুলেটর ও সিলেবাস গাইড ব্যবহার করতে পারবেন।\n• প্রোফাইল স্ক্রিন থেকে যেকোনো সময় আপনার নাম, রোল ও সেমিস্টার আপডেট করতে পারবেন।"
                        }
                    )
                    HorizontalDivider(color = palette.border)

                    SingleLineMenuItem(
                        title = "সমস্যার সম্পর্কে রিপোর্ট করুন",
                        subtitle = "অ্যাপের যেকোনো সমস্যা বা মতামত জানান",
                        icon = Icons.Default.ReportProblem,
                        accentColor = AccentClash,
                        onClick = { showReportDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    onBack()
                    viewModel.logout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("menu_logout_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentClash.copy(alpha = 0.14f),
                    contentColor = AccentClash
                ),
                border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.4f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Logout",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "লগআউট করুন (Log Out)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // REPORT A PROBLEM DIALOG
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "সমস্যার সম্পর্কে রিপোর্ট করুন",
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "আপনি যে সমস্যার সম্মুখীন হয়েছেন তা সংক্ষেপে লিখুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                    )
                    OutlinedTextField(
                        value = reportText,
                        onValueChange = { reportText = it },
                        placeholder = { Text("সমস্যার বিবরণ লিখুন...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportText.isNotBlank()) {
                            reportText = ""
                            showReportDialog = false
                            Toast.makeText(context, "আপনার রিপোর্ট গ্রহণ করা হয়েছে। ধন্যবাদ!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = reportText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentClash,
                        contentColor = Color.White
                    )
                ) {
                    Text("রিপোর্ট পাঠান")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("বাতিল", color = palette.textMain)
                }
            }
        )
    }

    // INFO DIALOG
    if (selectedInfoDialogTitle != null) {
        AlertDialog(
            onDismissRequest = {
                selectedInfoDialogTitle = null
                selectedInfoDialogContent = null
            },
            containerColor = palette.surface,
            title = {
                Text(
                    text = selectedInfoDialogTitle ?: "",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
            },
            text = {
                Text(
                    text = selectedInfoDialogContent ?: "",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textMain,
                        lineHeight = 22.sp
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedInfoDialogTitle = null
                        selectedInfoDialogContent = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    )
                ) {
                    Text("ঠিক আছে", color = palette.onAccent)
                }
            }
        )
    }
}

@Composable
fun MenuShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .height(106.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.textMuted,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SingleLineMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.14f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                    fontSize = 14.sp
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textMuted,
                    fontSize = 11.5.sp
                )
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

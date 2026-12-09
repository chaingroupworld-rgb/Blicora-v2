package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RoutineItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ZoomableRoutineImageDialog
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import com.example.util.RoutineImageGenerator

@Composable
fun RoutineScreen(
    viewModel: PolyViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val routinesForDay by viewModel.currentDayRoutines.collectAsStateWithLifecycle()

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
            Toast.makeText(context, "ক্লাস শুরুর ৩০ মিনিট আগের এলার্ট চালু হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(routinesForDay) {
        viewModel.syncRoutineNotifications(context)
    }

    val instituteName = activeUser?.polytechnicName?.ifBlank { "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট" }
        ?: "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট"
    val departmentName = activeUser?.departmentName?.ifBlank { "কম্পিউটার টেকনোলজি (CMT)" }
        ?: "কম্পিউটার টেকনোলজি (CMT)"
    val semester = activeUser?.semester ?: 1

    val routineImageBitmap = remember(instituteName, departmentName, semester) {
        RoutineImageGenerator.generateDepartmentRoutineBitmap(
            instituteName = instituteName,
            departmentName = departmentName,
            semester = semester
        )
    }

    var isZoomViewerOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("class_routine_screen")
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
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("class_routine_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Menu",
                            tint = palette.textMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ক্লাস রুটিন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "$departmentName • ${semester}ম পর্ব",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.accent,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    TextButton(
                        onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("class_routine_notif_perm_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Enable Notification",
                            tint = AccentBlip,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "৩০মি. এলার্ট",
                            color = AccentBlip,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Department Info Banner
            item(key = "dept_header_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = departmentName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    fontSize = 14.5.sp
                                )
                            )
                            Text(
                                text = "$instituteName • ${semester}ম পর্ব",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Clickable Department Routine Image Card (Tap to enlarge & zoom)
            item(key = "dept_routine_image_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isZoomViewerOpen = true }
                        .testTag("class_routine_image_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ডিপার্টমেন্টের সাপ্তাহিক রুটিন শিট",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    fontSize = 14.sp
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AccentRipple.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ZoomIn,
                                        contentDescription = "Zoom",
                                        tint = AccentRipple,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "বড় ও Zoom",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = AccentRipple,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1600f / 1040f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8FAFC))
                        ) {
                            Image(
                                bitmap = routineImageBitmap,
                                contentDescription = "$departmentName ক্লাস রুটিন ইমেজ",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "রুটিন ইমেজের উপর ক্লিক করে বড় স্ক্রিনে দেখুন এবং দুই আঙুলে Zoom করুন",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMuted,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }
            }

            // Day Filter Chips for quick class reading
            item(key = "day_selector_row") {
                Column {
                    Text(
                        text = "দিনভিত্তিক ক্লাস তালিকা",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        ),
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(viewModel.daysOfWeek) { day ->
                            val isSelected = day == selectedDay
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectDay(day) },
                                label = {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentBlip,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            if (routinesForDay.isEmpty()) {
                item(key = "empty_day") {
                    EmptyStateCard(
                        icon = Icons.Default.School,
                        title = "$selectedDay কোনো নির্ধারিত ক্লাস নেই",
                        description = "উপরের রুটিন ইমেজে সম্পূর্ণ সপ্তাহের ক্লাস ও ল্যাব সময়সূচী দেখতে পারবেন।"
                    )
                }
            } else {
                items(routinesForDay, key = { it.id }) { item ->
                    DepartmentClassItemCard(item = item)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (isZoomViewerOpen) {
        ZoomableRoutineImageDialog(
            imageBitmap = routineImageBitmap,
            title = "ক্লাস রুটিন — $departmentName",
            subtitle = "$instituteName • ${semester}ম পর্ব",
            onDismiss = { isZoomViewerOpen = false }
        )
    }
}

@Composable
private fun DepartmentClassItemCard(item: RoutineItem) {
    val palette = LocalBlicoraPalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentBlip.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = AccentBlip,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.timeSlot,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentBlip,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                if (item.subjectCode.isNotBlank()) {
                    Text(
                        text = "কোড: ${item.subjectCode}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = item.subjectName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = item.roomNo,
                        style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                    )
                }
                if (item.teacherName.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = item.teacherName,
                            style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                        )
                    }
                }
            }
        }
    }
}

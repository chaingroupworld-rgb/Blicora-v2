package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.TeacherRoutineProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ZoomableRoutineImageDialog
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import com.example.util.RoutineImageGenerator

@Composable
fun TeacherRoutineScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = LocalBlicoraPalette.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val teachers = viewModel.teacherRoutines
    var searchQuery by remember { mutableStateOf("") }
    var selectedTeacher by remember { mutableStateOf<TeacherRoutineProfile?>(null) }

    val filteredTeachers = remember(teachers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            teachers
        } else {
            teachers.filter { t ->
                t.name.contains(q, ignoreCase = true) ||
                    t.nameEn.contains(q, ignoreCase = true) ||
                    t.position.contains(q, ignoreCase = true) ||
                    t.department.contains(q, ignoreCase = true)
            }
        }
    }

    val instituteName = activeUser?.polytechnicName?.ifBlank { "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট" }
        ?: "বাংলাদেশ পলিটেকনিক ইনস্টিটিউট"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("teacher_routine_screen")
    ) {
        // 35% Smaller Top Header with Back Button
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
                        .testTag("teacher_routine_back_btn")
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
                        text = "টিচার্স রুটিন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "শিক্ষকদের সাপ্তাহিক ক্লাস ও ল্যাব রুটিন (${filteredTeachers.size} জন)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }
        }

        // Search Bar below Header
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "শিক্ষকের নাম, পদবি বা ডিপার্টমেন্ট খুঁজুন...",
                    color = palette.textMuted,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search teachers",
                    tint = palette.textMuted
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = palette.textMuted
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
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
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("teacher_search_input")
        )

        // Teachers List: Left Circular Photo, Name beside it, Position underneath
        if (filteredTeachers.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.PersonSearch,
                title = "কোনো শিক্ষক পাওয়া যায়নি",
                description = "\"$searchQuery\" এর সাথে মিল রেখে কোনো শিক্ষকের তথ্য পাওয়া যায়নি।"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTeachers, key = { it.id }) { teacher ->
                    TeacherRoutineRowCard(
                        teacher = teacher,
                        onClick = { selectedTeacher = teacher }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    // Teacher Routine Image Viewer (Zoomable) when clicking any teacher row
    selectedTeacher?.let { teacher ->
        val teacherBitmap = remember(teacher.id, instituteName) {
            RoutineImageGenerator.generateTeacherRoutineBitmap(
                teacher = teacher,
                instituteName = instituteName
            )
        }
        ZoomableRoutineImageDialog(
            imageBitmap = teacherBitmap,
            title = teacher.name,
            subtitle = teacher.position,
            onDismiss = { selectedTeacher = null }
        )
    }
}

@Composable
private fun TeacherRoutineRowCard(
    teacher: TeacherRoutineProfile,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("teacher_row_${teacher.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Circular Teacher Photo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, AccentAura.copy(alpha = 0.45f), CircleShape)
                    .background(Brush.linearGradient(listOf(AccentAura, AccentRipple)))
            ) {
                SubcomposeAsyncImage(
                    model = teacher.avatarUrl,
                    contentDescription = teacher.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = teacher.nameEn.take(2).uppercase(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    },
                    loading = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = teacher.nameEn.take(2).uppercase(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Beside photo: Name on top, Position below
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = teacher.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 15.sp
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = teacher.position,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMuted,
                        fontSize = 12.5.sp
                    ),
                    maxLines = 2
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "রুটিন দেখুন",
                tint = palette.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

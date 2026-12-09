package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BtebGrade
import com.example.data.model.BtebProbidhan
import com.example.data.repository.SyllabusData
import com.example.ui.components.PolyTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.PolyViewModel
import com.example.ui.viewmodel.SubjectGradeInput

@Composable
fun CgpaScreen(
    viewModel: PolyViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("সেমিস্টার SGPA", "৮ সেমিস্টার CGPA", "BTEB গ্রেডিং চার্ট")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PolyTopBar(
            title = "BTEB সিজিপিএ ক্যালকুলেটর",
            subtitle = "কারিগরি শিক্ষা বোর্ড প্রবিধান ভিত্তিক সঠিক গণনা",
            onBack = onBack
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            },
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    modifier = Modifier.testTag("cgpa_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> SgpaCalculatorTab(viewModel)
            1 -> EightSemesterCgpaTab(viewModel)
            2 -> BtebGradingChartTab()
        }
    }
}

@Composable
fun SgpaCalculatorTab(viewModel: PolyViewModel) {
    val subjects by viewModel.sgpaSubjectInputs.collectAsStateWithLifecycle()
    val (calculatedSgpa, totalCredits) = viewModel.calculateSgpa()

    var showLoadSyllabusDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveToSemesterNumber by remember { mutableIntStateOf(1) }
    var showSuccessToast by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Result Score Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sgpa_result_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF1D4ED8),
                                Color(0xFF1E3A8A)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "সেমিস্টার SGPA ফলাফল",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%.2f", calculatedSgpa),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "/ ৪.০০",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        Text(
                            text = "মোট ক্রেডিট: ${String.format("%.1f", totalCredits)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f))
                        )
                    }

                    // Grade Badge
                    val gradeText = when {
                        calculatedSgpa >= 4.00 -> "A+ (Outstanding)"
                        calculatedSgpa >= 3.75 -> "A (Excellent)"
                        calculatedSgpa >= 3.50 -> "A- (Very Good)"
                        calculatedSgpa >= 3.25 -> "B+ (Good)"
                        calculatedSgpa >= 3.00 -> "B (Satisfactory)"
                        calculatedSgpa >= 2.50 -> "C (Pass)"
                        else -> "D/F (Try Harder)"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = gradeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showLoadSyllabusDialog = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("load_from_syllabus_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("সিলেবাস থেকে আনুন", fontSize = 12.sp)
            }

            Button(
                onClick = { showSaveDialog = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_sgpa_result_button")
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdded,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("রেজাল্ট সেভ করুন", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader(
            title = "বিষয় ও ক্রেডিট তালিকা (${subjects.size}টি বিষয়)",
            subtitle = "ক্রেডিট ও প্রাপ্ত গ্রেড নির্বাচন করুন",
            actionText = "+ বিষয় যোগ",
            onActionClick = { viewModel.addSgpaSubject("New Subject", 3.0) }
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            subjects.forEachIndexed { index, item ->
                SubjectRowItem(
                    item = item,
                    index = index + 1,
                    onUpdate = { credit, grade ->
                        viewModel.updateSgpaSubject(item.id, credit, grade)
                    },
                    onDelete = {
                        viewModel.removeSgpaSubject(item.id)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Load Syllabus Dialog
    if (showLoadSyllabusDialog) {
        var selectedTech by remember { mutableStateOf("cmt") }
        var selectedSem by remember { mutableIntStateOf(1) }

        AlertDialog(
            onDismissRequest = { showLoadSyllabusDialog = false },
            title = {
                Text(
                    text = "সিলেবাস থেকে বিষয় লোড করুন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "ডিপার্টমেন্ট নির্বাচন করুন:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SyllabusData.technologies.forEach { tech ->
                            FilterChip(
                                selected = selectedTech == tech.id,
                                onClick = { selectedTech = tech.id },
                                label = { Text(tech.shortName, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "সেমিস্টার নির্বাচন করুন:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..4).forEach { sem ->
                            FilterChip(
                                selected = selectedSem == sem,
                                onClick = { selectedSem = sem },
                                label = { Text("${sem}ম", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (5..8).forEach { sem ->
                            FilterChip(
                                selected = selectedSem == sem,
                                onClick = { selectedSem = sem },
                                label = { Text("${sem}ম", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val syllabus = SyllabusData.getSyllabusForTech(selectedTech)
                            .find { it.semesterNumber == selectedSem }
                        if (syllabus != null) {
                            viewModel.loadSubjectsFromSyllabus(syllabus.subjects)
                        }
                        showLoadSyllabusDialog = false
                    }
                ) {
                    Text("লোড করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoadSyllabusDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Save Result to Semester DB Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(
                    text = "ফলাফল সংরক্ষণ",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "হিসাবকৃত SGPA ${String.format("%.2f", calculatedSgpa)} কোন সেমিস্টারে সংরক্ষণ করতে চান?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..4).forEach { sem ->
                            FilterChip(
                                selected = saveToSemesterNumber == sem,
                                onClick = { saveToSemesterNumber = sem },
                                label = { Text("${sem}ম পর্ব", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (5..8).forEach { sem ->
                            FilterChip(
                                selected = saveToSemesterNumber == sem,
                                onClick = { saveToSemesterNumber = sem },
                                label = { Text("${sem}ম পর্ব", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveSemesterGpaToDb(saveToSemesterNumber, calculatedSgpa)
                        viewModel.updateSemesterGpa(saveToSemesterNumber, calculatedSgpa)
                        showSaveDialog = false
                        showSuccessToast = true
                    }
                ) {
                    Text("সেভ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showSuccessToast) {
        AlertDialog(
            onDismissRequest = { showSuccessToast = false },
            title = { Text("সফল হয়েছে!") },
            text = { Text("${saveToSemesterNumber}ম পর্বের রেজাল্ট সংরক্ষিত হয়েছে। আপনি ৮ সেমিস্টার CGPA ট্যাবে এটি দেখতে পাবেন।") },
            confirmButton = {
                TextButton(onClick = { showSuccessToast = false }) {
                    Text("ঠিক আছে")
                }
            }
        )
    }
}

@Composable
fun SubjectRowItem(
    item: SubjectGradeInput,
    index: Int,
    onUpdate: (Double, BtebGrade) -> Unit,
    onDelete: () -> Unit
) {
    var creditExpanded by remember { mutableStateOf(false) }
    var gradeExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_row_$index"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$index",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.subjectName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (item.subjectCode.isNotBlank()) {
                    Text(
                        text = "কোড: ${item.subjectCode}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Credit Selector
            Box {
                Surface(
                    onClick = { creditExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("credit_picker_$index")
                ) {
                    Text(
                        text = "${item.credit.toInt()} Cr",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                DropdownMenu(
                    expanded = creditExpanded,
                    onDismissRequest = { creditExpanded = false }
                ) {
                    listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 12.0).forEach { cr ->
                        DropdownMenuItem(
                            text = { Text("${cr.toInt()} Credit") },
                            onClick = {
                                onUpdate(cr, item.grade)
                                creditExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Grade Picker
            Box {
                Surface(
                    onClick = { gradeExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("grade_picker_$index")
                ) {
                    Text(
                        text = "${item.grade.letter} (${String.format("%.2f", item.grade.point)})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                DropdownMenu(
                    expanded = gradeExpanded,
                    onDismissRequest = { gradeExpanded = false }
                ) {
                    BtebGrade.values().forEach { g ->
                        DropdownMenuItem(
                            text = { Text("${g.letter} - ${String.format("%.2f", g.point)} (${g.marksRange})") },
                            onClick = {
                                onUpdate(item.credit, g)
                                gradeExpanded = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("delete_subject_$index")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EightSemesterCgpaTab(viewModel: PolyViewModel) {
    val inputs by viewModel.semesterGpaInputs.collectAsStateWithLifecycle()
    val selectedProbidhan by viewModel.selectedProbidhan.collectAsStateWithLifecycle()
    val savedSemesterRecords by viewModel.savedSemesterRecords.collectAsStateWithLifecycle()
    val cumulativeCgpa = viewModel.calculateCumulativeCgpa()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Overall CGPA Result Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overall_cgpa_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF00695C),
                                Color(0xFF00897B)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "সর্বমোট সমন্বিত ফলাফল (CGPA)",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = if (cumulativeCgpa > 0.0) String.format("%.2f", cumulativeCgpa) else "০.০০",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "/ ৪.০০",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }

                        // Division / Classification
                        val classification = when {
                            cumulativeCgpa >= 3.75 -> "ফার্স্ট ক্লাস উইথ ডিস্টিংকশন"
                            cumulativeCgpa >= 3.00 -> "ফার্স্ট ক্লাস (First Class)"
                            cumulativeCgpa >= 2.25 -> "সেকেন্ড ক্লাস (Second Class)"
                            cumulativeCgpa >= 2.00 -> "পাস (Pass)"
                            else -> "অসম্পূর্ণ"
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = classification,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "নির্বাচিত নিয়ম: ${selectedProbidhan.titleBn}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Probidhan selector
        Text(
            text = "কারিগরি প্রবিধান নির্বাচন করুন:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BtebProbidhan.values().forEach { prob ->
                FilterChip(
                    selected = selectedProbidhan == prob,
                    onClick = { viewModel.setProbidhan(prob) },
                    label = { Text(prob.titleBn, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Auto load saved records button if available
        if (savedSemesterRecords.isNotEmpty()) {
            OutlinedButton(
                onClick = {
                    savedSemesterRecords.forEach { record ->
                        viewModel.updateSemesterGpa(record.semesterNumber, record.gpa)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_saved_records_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("ডাটাবেজ থেকে সংরক্ষিত সেমিস্টার ফলাফল লোড করুন")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        SectionHeader(
            title = "৮ সেমিস্টারের জিপিএ এন্ট্রি",
            subtitle = "প্রবিধান অনুযায়ী প্রতিটি সেমিস্টারের নির্দিষ্ট ওয়েটেজ রয়েছে"
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..8).forEach { semIndex ->
                val weightPercent = (selectedProbidhan.weightages.getOrElse(semIndex - 1) { 0.125 } * 100).toInt()
                val currentGpa = inputs[semIndex] ?: 0.0

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("semester_entry_card_$semIndex"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$semIndex",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${semIndex}ম সেমিস্টার",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "$weightPercent% ওয়েট",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Slider(
                                value = currentGpa.toFloat(),
                                onValueChange = { newVal ->
                                    val rounded = Math.round(newVal * 100.0) / 100.0
                                    viewModel.updateSemesterGpa(semIndex, rounded)
                                },
                                valueRange = 0f..4.0f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("slider_sem_$semIndex")
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.width(58.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = String.format("%.2f", currentGpa),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BtebGradingChartTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BTEB অফিসিয়াল গ্রেডিং স্কেল",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "বাংলাদেশ কারিগরি শিক্ষা বোর্ডের ৪ বছর মেয়াদি ডিপ্লোমা ইন ইঞ্জিনিয়ারিং গ্রেডিং পদ্ধতি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "প্রাপ্ত নম্বর",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1.2f)
                    )
                    Text(
                        text = "লেটার",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(0.8f)
                    )
                    Text(
                        text = "পয়েন্ট",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(0.8f)
                    )
                    Text(
                        text = "মন্তব্য",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val gradingRows = listOf(
                    Triple("80% - 100%", "A+", "4.00" to "Outstanding"),
                    Triple("75% - 79%", "A", "3.75" to "Excellent"),
                    Triple("70% - 74%", "A-", "3.50" to "Very Good"),
                    Triple("65% - 69%", "B+", "3.25" to "Good"),
                    Triple("60% - 64%", "B", "3.00" to "Satisfactory"),
                    Triple("55% - 59%", "B-", "2.75" to "Above Average"),
                    Triple("50% - 54%", "C+", "2.50" to "Average"),
                    Triple("45% - 49%", "C", "2.25" to "Below Average"),
                    Triple("40% - 44%", "D", "2.00" to "Pass"),
                    Triple("Less than 40%", "F", "0.00" to "Fail")
                )

                gradingRows.forEachIndexed { i, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (i % 2 == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.first,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1.2f)
                        )
                        Text(
                            text = row.second,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = row.third.first,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(0.8f)
                        )
                        Text(
                            text = row.third.second,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "প্রবিধান অনুযায়ী সেমিস্টার ওয়েটেজ শতাংশ",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "• প্রবিধান ২০২২ (Probidhan 2022):\n  ১ম পর্ব: ৫%, ২য় পর্ব: ৫%, ৩য় পর্ব: ১০%, ৪র্থ পর্ব: ১০%, ৫ম পর্ব: ২০%, ৬ষ্ঠ পর্ব: ১৫%, ৭ম পর্ব: ২০%, ৮ম পর্ব (ইন্ডাস্ট্রিয়াল): ১৫%\n\n• প্রবিধান ২০১৬ (Probidhan 2016):\n  ১ম পর্ব: ৫%, ২য় পর্ব: ৫%, ৩য় পর্ব: ৫%, ৪র্থ পর্ব: ১০%, ৫ম পর্ব: ১৫%, ৬ষ্ঠ পর্ব: ২০%, ৭ম পর্ব: ২৫%, ৮ম পর্ব: ১৫%",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

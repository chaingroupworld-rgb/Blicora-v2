package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CampusGroup
import com.example.data.model.RipplePost
import com.example.data.repository.PolytechnicDirectory
import com.example.ui.components.CreatePostFullScreenDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ZoomableUrlImageDialog
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel

@Composable
fun GroupsScreen(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGroup by viewModel.activeGroup.collectAsStateWithLifecycle()
    var showCreateGroupPage by remember { mutableStateOf(false) }

    when {
        showCreateGroupPage -> {
            CreateOwnGroupPage(
                onBack = { showCreateGroupPage = false },
                onCreateGroup = { name, desc, dept, logoUri, logoColor, bannerUri, bStart, bEnd, isPrivate ->
                    val created = viewModel.createCampusGroup(
                        name = name,
                        description = desc,
                        categoryDepartment = dept,
                        logoUri = logoUri,
                        logoColorHex = logoColor,
                        bannerUri = bannerUri,
                        bannerStartHex = bStart,
                        bannerEndHex = bEnd,
                        isPrivate = isPrivate
                    )
                    showCreateGroupPage = false
                    viewModel.openGroup(created)
                }
            )
        }

        activeGroup != null -> {
            GroupDetailPage(
                group = activeGroup!!,
                viewModel = viewModel,
                onBack = { viewModel.closeGroup() }
            )
        }

        else -> {
            GroupsHubPage(
                viewModel = viewModel,
                onBack = onBack,
                onCreateOwnGroupClick = { showCreateGroupPage = true },
                onGroupClick = { group -> viewModel.openGroup(group) },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun GroupsHubPage(
    viewModel: PolyViewModel,
    onBack: () -> Unit,
    onCreateOwnGroupClick: () -> Unit,
    onGroupClick: (CampusGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val groups by viewModel.campusGroups.collectAsStateWithLifecycle()
    val joinedGroups = remember(groups) { groups.filter { it.isJoined } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("groups_hub_screen")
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
                        .testTag("groups_back_btn")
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
                        text = "গ্রুপ (Groups)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = "ডিপার্টমেন্ট ও ক্যাম্পাস কমিউনিটি গ্রুপ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Card: Create Your Own Group
            item(key = "create_your_own_group_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCreateOwnGroupClick)
                        .testTag("create_own_group_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.5.dp, AccentRipple.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                .size(48.dp)
                                .background(
                                    Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = "Create Your Own Group",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Create Your Own Group",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain,
                                    fontSize = 15.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "নিজের ডিপার্টমেন্ট বা স্টাডি গ্রুপ তৈরি করুন",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = AccentRipple
                        )
                    }
                }
            }

            item(key = "joined_groups_header") {
                Text(
                    text = "জয়েন করা গ্রুপসমূহ (${joinedGroups.size}টি)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.5.sp
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (joinedGroups.isEmpty()) {
                item(key = "no_joined_groups") {
                    EmptyStateCard(
                        icon = Icons.Default.Groups,
                        title = "কোনো গ্রুপে জয়েন করা নেই",
                        description = "উপরের Create Your Own Group থেকে নতুন গ্রুপ তৈরি করুন।"
                    )
                }
            } else {
                items(joinedGroups, key = { it.id }) { group ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGroupClick(group) }
                            .testTag("joined_group_card_${group.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // 16:9 Banner thumbnail strip
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(group.bannerStartHex),
                                                Color(group.bannerEndHex)
                                            )
                                        )
                                    )
                            ) {
                                if (group.bannerUri.isNotBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(group.bannerUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = group.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GroupLogoBox(
                                    group = group,
                                    sizeDp = 46
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = group.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textMain,
                                                fontSize = 14.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (group.isPrivate) AccentAura.copy(alpha = 0.14f) else AccentBlip.copy(alpha = 0.14f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (group.isPrivate) Icons.Default.Lock else Icons.Default.Public,
                                                    contentDescription = null,
                                                    tint = if (group.isPrivate) AccentAura else AccentBlip,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = if (group.isPrivate) "প্রাইভেট" else "পাবলিক",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (group.isPrivate) AccentAura else AccentBlip,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.5.sp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${group.categoryDepartment} • ${group.memberCount} জন সদস্য",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = palette.textMuted,
                                            fontSize = 11.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Open group",
                                    tint = palette.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOwnGroupPage(
    onBack: () -> Unit,
    onCreateGroup: (
        name: String,
        description: String,
        categoryDepartment: String,
        logoUri: String,
        logoColorHex: Long,
        bannerUri: String,
        bannerStartHex: Long,
        bannerEndHex: Long,
        isPrivate: Boolean
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current

    var groupName by remember { mutableStateOf("") }
    var logoUri by remember { mutableStateOf("") }
    var bannerUri by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var selectedDepartment by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(false) }
    var showDepartmentPopup by remember { mutableStateOf(false) }

    val logoColorOptions = remember {
        listOf(0xFF2563EB, 0xFF10B981, 0xFF7C3AED, 0xFFF59E0B, 0xFFEF4444, 0xFF0EA5E9)
    }
    var selectedLogoColorIdx by remember { mutableIntStateOf(0) }

    val bannerGradients = remember {
        listOf(
            0xFF1D4ED8 to 0xFF0EA5E9,
            0xFF059669 to 0xFF10B981,
            0xFF6D28D9 to 0xFFEC4899,
            0xFFEA580C to 0xFFF59E0B
        )
    }
    var selectedBannerGradIdx by remember { mutableIntStateOf(0) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            logoUri = uri.toString()
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            bannerUri = uri.toString()
        }
    }

    val allDepartmentNames = remember {
        PolytechnicDirectory.departmentCategories
    }

    val canCreate = groupName.isNotBlank() &&
        groupDescription.isNotBlank() &&
        selectedDepartment.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .testTag("create_group_page")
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
                    .padding(horizontal = 6.dp),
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
                    text = "Create Your Own Group",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.sp
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. গ্রুপের নাম (Max 30 characters)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "গ্রুপের নাম (সর্বোচ্চ ৩০ অক্ষর)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    Text(
                        text = "${groupName.length}/30",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (groupName.length >= 30) AccentRipple else palette.textMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it.take(30) },
                    placeholder = {
                        Text("যেমন: CMT ৬ষ্ঠ পর্ব প্রজেক্ট", color = palette.textMuted, fontSize = 13.5.sp)
                    },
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
                        .testTag("create_group_name_input")
                )
            }

            // 2. লোগো সিলেক্ট করুন (Select Logo)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "লোগো সিলেক্ট করুন",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(logoColorOptions[selectedLogoColorIdx]))
                            ) {
                                if (logoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(logoUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Group Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = groupName.trim().take(2).ifBlank { "GP" }.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    logoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentBlip,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("select_group_logo_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("লোগো ছবি সিলেক্ট", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Quick color badges when no custom photo or as background color
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(logoColorOptions.indices.toList()) { idx ->
                                val color = Color(logoColorOptions[idx])
                                val selected = idx == selectedLogoColorIdx && logoUri.isBlank()
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (selected) 2.5.dp else 0.dp,
                                            color = palette.textMain,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            logoUri = ""
                                            selectedLogoColorIdx = idx
                                        }
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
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
            }

            // 3. ব্যানার 16:9 সাইজের (16:9 Banner)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ব্যানার সিলেক্ট করুন (16:9 সাইজ)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                val activeGrad = bannerGradients[selectedBannerGradIdx]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(activeGrad.first), Color(activeGrad.second))
                            )
                        )
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .clickable {
                            bannerPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("select_group_banner_box")
                ) {
                    if (bannerUri.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(bannerUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Group 16:9 Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.Center)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Pick 16:9 Banner",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (bannerUri.isBlank()) "16:9 ব্যানার ছবি সিলেক্ট করুন" else "ব্যানার পরিবর্তন করুন",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bannerGradients.indices.toList()) { idx ->
                        val g = bannerGradients[idx]
                        val isSel = idx == selectedBannerGradIdx && bannerUri.isBlank()
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(Color(g.first), Color(g.second))))
                                .border(
                                    width = if (isSel) 2.dp else 0.dp,
                                    color = palette.textMain,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    bannerUri = ""
                                    selectedBannerGradIdx = idx
                                }
                        )
                    }
                }
            }

            // 4. বিবরণ (Description)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "বিবরণ",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                OutlinedTextField(
                    value = groupDescription,
                    onValueChange = { groupDescription = it },
                    placeholder = {
                        Text("গ্রুপের উদ্দেশ্য ও নিয়মাবলি সংক্ষেপে লিখুন...", color = palette.textMuted, fontSize = 13.5.sp)
                    },
                    minLines = 3,
                    maxLines = 5,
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
                        .testTag("create_group_desc_input")
                )
            }

            // 5. ক্যাটাগরি — সকল ডিপার্টমেন্টের নাম থাকবে যেকোনো একটা সিলেক্ট করতে হবে
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ক্যাটাগরি (ডিপার্টমেন্ট নির্বাচন করুন)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selectedDepartment.isNotBlank()) palette.accent else palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDepartmentPopup = true }
                        .testTag("create_group_dept_select")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = if (selectedDepartment.isNotBlank()) palette.accent else palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedDepartment.ifBlank { "সকল ডিপার্টমেন্ট থেকে যেকোনো একটি নির্বাচন করুন" },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (selectedDepartment.isNotBlank()) palette.textMain else palette.textMuted,
                                    fontWeight = if (selectedDepartment.isNotBlank()) FontWeight.Bold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select Department",
                            tint = palette.textMuted
                        )
                    }
                }
            }

            // 6. গ্রুপের ধরন: পাবলিক / প্রাইভেট
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "গ্রুপ প্রাইভেসি নির্বাচন করুন",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        false to ("পাবলিক" to "সবাই দেখতে ও জয়েন করতে পারবে"),
                        true to ("প্রাইভেট" to "শুধু অনুমোদিত সদস্যরা দেখতে পারবে")
                    ).forEach { (privateFlag, labelPair) ->
                        val selected = isPrivate == privateFlag
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.accent.copy(alpha = 0.12f) else palette.surface,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) palette.accent else palette.border
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isPrivate = privateFlag }
                                .testTag(if (privateFlag) "group_privacy_private" else "group_privacy_public")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (privateFlag) Icons.Default.Lock else Icons.Default.Public,
                                        contentDescription = labelPair.first,
                                        tint = if (selected) palette.accent else palette.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = labelPair.first,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) palette.accent else palette.textMain,
                                            fontSize = 13.5.sp
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = labelPair.second,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.textMuted,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val activeGrad = bannerGradients[selectedBannerGradIdx]
                    onCreateGroup(
                        groupName,
                        groupDescription,
                        selectedDepartment,
                        logoUri,
                        logoColorOptions[selectedLogoColorIdx],
                        bannerUri,
                        activeGrad.first,
                        activeGrad.second,
                        isPrivate
                    )
                },
                enabled = canCreate,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentRipple,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_create_group_btn")
            ) {
                Text(
                    text = "গ্রুপ তৈরি করুন",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // All Departments Category Picker Popup
    if (showDepartmentPopup) {
        Dialog(onDismissRequest = { showDepartmentPopup = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .testTag("group_department_picker_popup")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "ডিপার্টমেন্ট ক্যাটাগরি নির্বাচন করুন",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                    HorizontalDivider(color = palette.border)
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        allDepartmentNames.forEach { categoryGroup ->
                            item(key = "cat_${categoryGroup.categoryNameBn}") {
                                Text(
                                    text = categoryGroup.categoryNameBn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(palette.background)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(categoryGroup.departments, key = { it.nameEn }) { dept ->
                                val isSelected = selectedDepartment == dept.nameBn
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedDepartment = dept.nameBn
                                            showDepartmentPopup = false
                                        }
                                        .background(
                                            if (isSelected) palette.accent.copy(alpha = 0.10f) else Color.Transparent
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dept.nameBn,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) palette.accent else palette.textMain
                                            )
                                        )
                                        Text(
                                            text = dept.shortName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = palette.textMuted
                                            )
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = palette.border.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupDetailPage(
    group: CampusGroup,
    viewModel: PolyViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val ripplePosts by viewModel.ripplePosts.collectAsStateWithLifecycle()
    val blipContacts by viewModel.blipContacts.collectAsStateWithLifecycle()
    val activeDetailPost by viewModel.activeDetailPost.collectAsStateWithLifecycle()
    var showGroupCreatePostDialog by remember { mutableStateOf(false) }
    var shareTargetPost by remember { mutableStateOf<RipplePost?>(null) }
    var zoomPost by remember { mutableStateOf<RipplePost?>(null) }

    val groupPosts = remember(ripplePosts, group.id) {
        ripplePosts.filter { it.groupId == group.id }
    }

    val authorName = if (activeUser != null) {
        "${activeUser!!.fullName} • ${activeUser!!.polytechnicName.take(22)}"
    } else {
        "শিক্ষার্থী"
    }
    val authorAvatar =
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("group_detail_screen")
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
                        .testTag("group_detail_back_btn")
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
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (group.isPrivate) AccentAura.copy(alpha = 0.14f) else AccentBlip.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (group.isPrivate) Icons.Default.Lock else Icons.Default.Public,
                            contentDescription = null,
                            tint = if (group.isPrivate) AccentAura else AccentBlip,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (group.isPrivate) "প্রাইভেট" else "পাবলিক",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (group.isPrivate) AccentAura else AccentBlip,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 16:9 Banner directly under Top Bar using BoxWithConstraints
            item(key = "group_banner") {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val bannerHeight = maxWidth * (9f / 16f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bannerHeight)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(group.bannerStartHex), Color(group.bannerEndHex))
                                )
                            )
                    ) {
                        if (group.bannerUri.isNotBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(group.bannerUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "${group.name} Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Below Banner: 60% Smaller Logo on Left + Group Name beside it + "Create Post" right below
            item(key = "group_identity_and_create_post") {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GroupLogoBox(group = group, sizeDp = 24)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = group.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textMain,
                                            fontSize = 15.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (group.isPrivate) AccentAura.copy(alpha = 0.14f) else AccentBlip.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (group.isPrivate) "প্রাইভেট গ্রুপ" else "পাবলিক গ্রুপ",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (group.isPrivate) AccentAura else AccentBlip,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.5.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${group.categoryDepartment} • ${group.memberCount} জন সদস্য",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = palette.accent,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    )
                                )
                                if (group.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = group.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = palette.textMuted,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = palette.border)

                        // "Create Post" Button
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.background,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showGroupCreatePostDialog = true }
                                .testTag("group_create_post_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(authorAvatar)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = authorName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = AccentRipple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Create Post",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = palette.textMain,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = AccentBlip,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = AccentAura,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (groupPosts.isEmpty()) {
                item(key = "group_posts_empty") {
                    EmptyStateCard(
                        icon = Icons.Default.Groups,
                        title = "এই গ্রুপে এখনো কোনো পোস্ট নেই",
                        description = "উপরের Create Post-এ ক্লিক করে প্রথম পোস্টটি শেয়ার করুন।"
                    )
                }
            } else {
                items(groupPosts, key = { it.id }) { post ->
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        RipplePostCard(
                            post = post,
                            onLikeClick = { viewModel.toggleLikeRipple(post.id) },
                            onDislikeClick = { viewModel.toggleDislikeRipple(post.id) },
                            onBookmarkClick = { viewModel.toggleBookmarkRipple(post.id) },
                            onSaveToNotesClick = {
                                viewModel.saveRippleToStudyNotes(post)
                                Toast.makeText(context, "স্টাডি নোটবুকে সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            onCommentClick = { viewModel.openPostDetail(post) },
                            onShareClick = { shareTargetPost = post },
                            onImageClick = { zoomPost = post },
                            onCardClick = { viewModel.openPostDetail(post) }
                        )
                    }
                }
            }
        }
    }

    if (showGroupCreatePostDialog) {
        CreatePostFullScreenDialog(
            authorName = authorName,
            authorAvatar = authorAvatar,
            targetGroup = group,
            onDismiss = { showGroupCreatePostDialog = false },
            onPublish = { text, category, imageUri, videoUri, aspectRatio ->
                viewModel.publishNewRipple(
                    text = text,
                    authorName = authorName,
                    authorAvatar = authorAvatar,
                    category = category,
                    imgUrl = imageUri,
                    videoUri = videoUri,
                    aspectRatio = aspectRatio,
                    targetGroup = group
                )
                showGroupCreatePostDialog = false
            }
        )
    }

    if (activeDetailPost != null) {
        BackHandler { viewModel.closePostDetail() }
        RipplePostDetailDialog(
            post = activeDetailPost!!,
            onDismiss = { viewModel.closePostDetail() },
            onLikePost = { viewModel.toggleLikeRipple(activeDetailPost!!.id) },
            onDislikePost = { viewModel.toggleDislikeRipple(activeDetailPost!!.id) },
            onBookmarkPost = { viewModel.toggleBookmarkRipple(activeDetailPost!!.id) },
            onImageClick = { zoomPost = activeDetailPost },
            onLikeComment = { commentId -> viewModel.toggleCommentLike(activeDetailPost!!.id, commentId) },
            onAddComment = { commentText ->
                viewModel.addCommentToRipple(
                    postId = activeDetailPost!!.id,
                    text = commentText,
                    commenterName = activeUser?.fullName ?: "শিক্ষার্থী",
                    commenterAvatar = authorAvatar
                )
            }
        )
    }

    shareTargetPost?.let { postToShare ->
        ShareToChatDialog(
            post = postToShare,
            contacts = blipContacts,
            onDismiss = { shareTargetPost = null },
            onSendToChats = { selectedIds, comment ->
                viewModel.sharePostToChats(postToShare, selectedIds, comment)
                Toast.makeText(context, "${selectedIds.size} জনের চ্যাটে শেয়ার করা হয়েছে!", Toast.LENGTH_SHORT).show()
                shareTargetPost = null
            }
        )
    }

    zoomPost?.let { target ->
        ZoomableUrlImageDialog(
            imageModel = target.imgUrl,
            title = target.author.substringBefore("•").trim(),
            onDismiss = { zoomPost = null }
        )
    }
}

@Composable
private fun GroupLogoBox(
    group: CampusGroup,
    sizeDp: Int
) {
    val context = LocalContext.current
    val cornerDp = if (sizeDp <= 28) 7.dp else 14.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(cornerDp))
            .background(Color(group.logoColorHex))
    ) {
        if (group.logoUri.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(group.logoUri)
                    .crossfade(true)
                    .build(),
                contentDescription = group.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = group.name.trim().take(2).ifBlank { "GP" }.uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (sizeDp <= 28) 9.sp else 15.sp
                )
            )
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette

@Composable
fun ProfileScreen(
    user: UserProfile?,
    rippleCount: Int,
    notesCount: Int = 0,
    todayClassCount: Int = 0,
    cumulativeCgpa: Double = 0.0,
    onBack: () -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit = { _, _, _ -> },
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBack()
    }

    val palette = LocalBlicoraPalette.current
    var showConfirmLogout by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("profile_screen")
    ) {
        // Medium Dedicated Profile Header: Left Back Icon, Center "Blicora", Right Edit
        Surface(
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(42.dp)
                            .testTag("profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textMain,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "Blicora",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("profile_header_title")
                    )

                    if (user != null) {
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(42.dp)
                                .testTag("profile_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit Profile",
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = palette.border)
            }
        }

        // Scrollable Profile Body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar & Name Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(AccentRipple, AccentAura)),
                                CircleShape
                            )
                    ) {
                        if (!user?.avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = user?.avatarUri,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = (user?.fullName?.take(1) ?: "B").uppercase(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 32.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = user?.fullName ?: "শিক্ষার্থী",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain,
                            fontSize = 20.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "ক্লাস রোল: ${user?.classRoll ?: "—"}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = palette.textMuted,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    if (user != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "${user.departmentName} • ${user.semester}ম সেমিস্টার",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.accent,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Real Live Academic & Campus Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatTile(
                            count = if (cumulativeCgpa > 0.0) String.format("%.2f", cumulativeCgpa) else "—",
                            label = "CGPA",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            count = "$todayClassCount",
                            label = "আজকের ক্লাস",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            count = "$notesCount",
                            label = "স্টাডি নোট",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            count = "$rippleCount",
                            label = "Ripples",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "শিক্ষার্থী তথ্য",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMuted,
                    fontSize = 13.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileDetailRow(
                        icon = Icons.Outlined.AccountBalance,
                        label = "পলিটেকনিক ইনস্টিটিউট",
                        value = user?.polytechnicName ?: "ঢাকা পলিটেকনিক ইনস্টিটিউট"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.School,
                        label = "ডিপার্টমেন্ট",
                        value = user?.departmentName ?: "কম্পিউটার সায়েন্স অ্যান্ড টেকনোলজি"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.Timeline,
                        label = "সেমিস্টার",
                        value = "${user?.semester ?: 1}ম সেমিস্টার (${user?.polytechnicType ?: "সরকারি"})"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.Badge,
                        label = "ক্লাস রোল",
                        value = user?.classRoll ?: "—"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.Numbers,
                        label = "এসএসসি বোর্ড রোল",
                        value = user?.sscBoardRoll ?: "—"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "জেলা",
                        value = user?.district ?: "ঢাকা"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "যোগাযোগের তথ্য",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMuted,
                    fontSize = 13.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileDetailRow(
                        icon = Icons.Outlined.Phone,
                        label = "মোবাইল নম্বর",
                        value = user?.mobile ?: "—"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    ProfileDetailRow(
                        icon = Icons.Outlined.Email,
                        label = "ইমেইল",
                        value = user?.email ?: "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showConfirmLogout = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_logout_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentClash.copy(alpha = 0.12f),
                    contentColor = AccentClash
                ),
                border = BorderStroke(1.dp, AccentClash.copy(alpha = 0.35f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Logout",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "লগআউট করুন (Logout)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Edit Profile Dialog
    if (showEditDialog && user != null) {
        var editedName by remember(user) { mutableStateOf(user.fullName) }
        var editedRoll by remember(user) { mutableStateOf(user.classRoll) }
        var editedSem by remember(user) { mutableIntStateOf(user.semester) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "প্রোফাইল আপডেট করুন",
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("পূর্ণ নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedRoll,
                        onValueChange = { editedRoll = it },
                        label = { Text("ক্লাস রোল") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "বর্তমান সেমিস্টার:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = palette.textMuted,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..8).toList()) { sem ->
                            FilterChip(
                                selected = editedSem == sem,
                                onClick = { editedSem = sem },
                                label = { Text("${sem}ম পর্ব", fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedName.isNotBlank() && editedRoll.isNotBlank()) {
                            onUpdateProfile(editedName, editedRoll, editedSem)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("বাতিল", color = palette.textMain)
                }
            }
        )
    }

    if (showConfirmLogout) {
        AlertDialog(
            onDismissRequest = { showConfirmLogout = false },
            containerColor = palette.surface,
            titleContentColor = palette.textMain,
            textContentColor = palette.textMuted,
            title = { Text("লগআউট নিশ্চিতকরণ", fontWeight = FontWeight.Bold) },
            text = { Text("আপনি কি Blicora অ্যাকাউন্ট থেকে লগআউট করতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmLogout = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentClash,
                        contentColor = Color.White
                    )
                ) {
                    Text("হ্যাঁ, লগআউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmLogout = false }) {
                    Text("বাতিল", color = palette.textMain)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatTile(
    count: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = palette.background,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textMuted,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    val palette = LocalBlicoraPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = palette.accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = palette.textMain,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            )
        }
    }
}

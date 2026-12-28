package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentHub
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette

@Composable
fun BlicoraTopBar(
    onLogoClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccountsClick: () -> Unit,
    onMenuClick: () -> Unit,
    unreadNotificationCount: Int = 0
) {
    val palette = LocalBlicoraPalette.current

    Surface(
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo + Emblem
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("blicora_brand_logo")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.blicora_logo),
                    contentDescription = "Blicora",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Blicora",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textMain,
                        fontSize = 18.sp,
                        letterSpacing = 0.2.sp
                    )
                )
            }

            // Top Right 3 Medium Action Icons
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("top_notifications_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = palette.textMain,
                            modifier = Modifier.size(22.dp)
                        )
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .background(AccentClash, CircleShape)
                                    .border(1.dp, palette.surface, CircleShape)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onAccountsClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("top_accounts_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Account",
                        tint = palette.textMain,
                        modifier = Modifier.size(23.dp)
                    )
                }

                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("top_menu_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Menu",
                        tint = palette.textMain,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BlicoraBottomNav(
    currentTab: String,
    onTabSelected: (String) -> Unit,
    onPlusClick: () -> Unit,
    unreadBlipCount: Int = 0,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = palette.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .height(56.dp)
                .testTag("blicora_bottom_nav")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BlicoraNavItem(
                    label = "Feed",
                    selected = currentTab == "ripple",
                    activeColor = AccentRipple,
                    selectedIcon = Icons.Filled.ViewAgenda,
                    unselectedIcon = Icons.Outlined.ViewAgenda,
                    onClick = { onTabSelected("ripple") }
                )

                BlicoraNavItem(
                    label = "Chat",
                    selected = currentTab == "blip",
                    activeColor = AccentBlip,
                    selectedIcon = Icons.Filled.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    badgeCount = unreadBlipCount,
                    onClick = { onTabSelected("blip") }
                )

                // Center Plus Action Button (Medium Size)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(AccentRipple, AccentHub)
                            )
                        )
                        .clickable(onClick = onPlusClick)
                        .testTag("nav_center_plus_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Quick Actions",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                BlicoraNavItem(
                    label = "Board",
                    selected = currentTab == "board",
                    activeColor = AccentAmber,
                    selectedIcon = Icons.Filled.Dashboard,
                    unselectedIcon = Icons.Outlined.Dashboard,
                    onClick = { onTabSelected("board") }
                )

                BlicoraNavItem(
                    label = "Hub",
                    selected = currentTab == "hub",
                    activeColor = AccentHub,
                    selectedIcon = Icons.Filled.MenuBook,
                    unselectedIcon = Icons.Outlined.MenuBook,
                    onClick = { onTabSelected("hub") }
                )
            }
        }
    }
}

@Composable
fun BlicoraNavItem(
    label: String,
    selected: Boolean,
    activeColor: Color,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) activeColor.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp)
            .testTag("nav_item_$label")
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) activeColor else palette.textMuted,
                modifier = Modifier.size(20.dp)
            )
            if (badgeCount > 0 && !selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AccentBlip)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else palette.textMuted,
                fontSize = 10.5.sp,
                lineHeight = 12.sp
            )
        )
    }
}

@Composable
fun PlusActionPopup(
    onDismiss: () -> Unit,
    onCreateRipple: () -> Unit,
    onAddNewChatFriend: () -> Unit,
    onCreateGameRoom: () -> Unit,
    onCreateVoiceGroupCall: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("plus_action_popup")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "কুইক অ্যাকশন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = palette.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row 1: Create Ripple | Add New Chat Friend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlusPopupTile(
                        title = "Create Ripple",
                        icon = Icons.Filled.EditNote,
                        accentColor = AccentRipple,
                        testTag = "popup_create_ripple",
                        modifier = Modifier.weight(1f),
                        onClick = onCreateRipple
                    )
                    PlusPopupTile(
                        title = "Add New Chat Friend",
                        icon = Icons.Filled.PersonAdd,
                        accentColor = AccentBlip,
                        testTag = "popup_add_chat_friend",
                        modifier = Modifier.weight(1f),
                        onClick = onAddNewChatFriend
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Create Game Room | Create Voice Group Call
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlusPopupTile(
                        title = "Create Game Room",
                        icon = Icons.Filled.SportsEsports,
                        accentColor = AccentClash,
                        testTag = "popup_create_game_room",
                        modifier = Modifier.weight(1f),
                        onClick = onCreateGameRoom
                    )
                    PlusPopupTile(
                        title = "Create Voice Group Call",
                        icon = Icons.Filled.RecordVoiceOver,
                        accentColor = AccentAura,
                        testTag = "popup_create_voice_group_call",
                        modifier = Modifier.weight(1f),
                        onClick = onCreateVoiceGroupCall
                    )
                }
            }
        }
    }
}

@Composable
private fun PlusPopupTile(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Card(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.background),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = palette.textMain,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun ThemeModal(
    isDarkTheme: Boolean,
    onSelectTheme: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBlicoraPalette.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "থিম নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = palette.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!isDarkTheme) palette.accent.copy(alpha = 0.08f) else palette.background
                    ),
                    border = BorderStroke(
                        if (!isDarkTheme) 2.dp else 1.dp,
                        if (!isDarkTheme) palette.accent else palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectTheme(false)
                            onDismiss()
                        }
                        .testTag("theme_option_light")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, Color(0xFFCBD5E1), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "লাইট থিম (পরিষ্কার সাদা)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain
                                )
                            )
                            Text(
                                text = "দিনের বেলা পড়ার জন্য আরামদায়ক",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                        if (!isDarkTheme) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = palette.accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) palette.accent.copy(alpha = 0.14f) else palette.background
                    ),
                    border = BorderStroke(
                        if (isDarkTheme) 2.dp else 1.dp,
                        if (isDarkTheme) palette.accent else palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectTheme(true)
                            onDismiss()
                        }
                        .testTag("theme_option_dark")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF090D16))
                                .border(1.5.dp, Color(0xFF334155), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ডার্ক থিম (ডিপ স্লেট)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain
                                )
                            )
                            Text(
                                text = "রাতে ব্যবহারের জন্য চোখের আরামদায়ক",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = palette.textMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                        if (isDarkTheme) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = palette.accent
                            )
                        }
                    }
                }
            }
        }
    }
}

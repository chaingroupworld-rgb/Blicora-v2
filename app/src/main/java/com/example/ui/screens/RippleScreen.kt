package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BlipContact
import com.example.data.model.RippleComment
import com.example.data.model.RipplePost
import com.example.data.repository.BlicoraData
import com.example.ui.components.CreatePostFullScreenDialog
import com.example.ui.components.ZoomableUrlImageDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentBlip
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.viewmodel.PolyViewModel
import kotlinx.coroutines.delay

@Composable
fun RippleScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val posts by viewModel.ripplePosts.collectAsStateWithLifecycle()
    val contacts by viewModel.blipContacts.collectAsStateWithLifecycle()
    val activeDetailPost by viewModel.activeDetailPost.collectAsStateWithLifecycle()
    val isCreateModalOpen by viewModel.isCreateRippleModalOpen.collectAsStateWithLifecycle()
    val isNavVisible by viewModel.isNavVisible.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("সব") }
    var shareTargetPost by remember { mutableStateOf<RipplePost?>(null) }
    var zoomImagePost by remember { mutableStateOf<RipplePost?>(null) }

    val filterCategories = remember {
        listOf("সব", "সংরক্ষিত") + BlicoraData.rippleCategories.filter { it != "সব" }
    }
    val listState = rememberLazyListState()

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -8f) {
                    viewModel.setNavVisible(false)
                } else if (available.y > 8f) {
                    viewModel.setNavVisible(true)
                }
                return Offset.Zero
            }
        }
    }

    val filteredPosts = remember(posts, searchQuery, selectedCategory) {
        posts.filter { post ->
            val matchesCat = when (selectedCategory) {
                "সব" -> true
                "সংরক্ষিত" -> post.isBookmarked
                else -> post.category == selectedCategory
            }
            val matchesQuery = searchQuery.isBlank() ||
                post.author.contains(searchQuery, ignoreCase = true) ||
                post.fullText.contains(searchQuery, ignoreCase = true) ||
                post.category.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        AnimatedVisibility(
            visible = isNavVisible,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            RippleSearchBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it }
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 78.dp)
        ) {
            item(key = "ripple_category_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterCategories) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent,
                                containerColor = palette.surface,
                                labelColor = palette.textMain
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = palette.border,
                                selectedBorderColor = palette.accent
                            ),
                            modifier = Modifier.testTag("ripple_cat_$category")
                        )
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item(key = "empty_ripple_feed") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selectedCategory == "সংরক্ষিত") "কোনো সংরক্ষিত পোস্ট নেই" else "কোনো পোস্ট পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textMain
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "পোস্ট বুকমার্ক করুন অথবা '+' বাটনে ট্যাপ করে নতুন পোস্ট লিখুন।",
                                style = MaterialTheme.typography.bodySmall.copy(color = palette.textMuted)
                            )
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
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
                            onImageClick = { zoomImagePost = post },
                            onCardClick = { viewModel.openPostDetail(post) },
                            onGroupClick = { groupId -> viewModel.openGroupById(groupId) }
                        )
                    }
                }
            }
        }
    }

    if (activeDetailPost != null) {
        BackHandler {
            viewModel.closePostDetail()
        }
        RipplePostDetailDialog(
            post = activeDetailPost!!,
            onDismiss = { viewModel.closePostDetail() },
            onLikePost = { viewModel.toggleLikeRipple(activeDetailPost!!.id) },
            onDislikePost = { viewModel.toggleDislikeRipple(activeDetailPost!!.id) },
            onBookmarkPost = { viewModel.toggleBookmarkRipple(activeDetailPost!!.id) },
            onImageClick = { zoomImagePost = activeDetailPost },
            onLikeComment = { commentId ->
                viewModel.toggleCommentLike(activeDetailPost!!.id, commentId)
            },
            onAddComment = { commentText ->
                viewModel.addCommentToRipple(
                    postId = activeDetailPost!!.id,
                    text = commentText,
                    commenterName = activeUser?.fullName ?: "শিক্ষার্থী",
                    commenterAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80"
                )
            }
        )
    }

    if (zoomImagePost != null && zoomImagePost!!.imgUrl.isNotBlank()) {
        ZoomableUrlImageDialog(
            imageModel = zoomImagePost!!.imgUrl,
            title = zoomImagePost!!.author.substringBefore("•").trim(),
            onDismiss = { zoomImagePost = null }
        )
    }

    if (shareTargetPost != null) {
        ShareToChatDialog(
            post = shareTargetPost!!,
            contacts = contacts,
            onDismiss = { shareTargetPost = null },
            onSendToChats = { selectedIds, comment ->
                viewModel.sharePostToChats(shareTargetPost!!, selectedIds, comment)
                Toast.makeText(
                    context,
                    "${selectedIds.size}টি চ্যাটে পোস্টটি পাঠানো হয়েছে!",
                    Toast.LENGTH_SHORT
                ).show()
                shareTargetPost = null
            }
        )
    }

    if (isCreateModalOpen) {
        val authorLabel = if (activeUser != null) {
            "${activeUser!!.fullName} • ${activeUser!!.polytechnicName.take(22)}"
        } else {
            "শিক্ষার্থী"
        }
        val authorAvatar =
            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80"
        CreatePostFullScreenDialog(
            authorName = authorLabel,
            authorAvatar = authorAvatar,
            targetGroup = null,
            onDismiss = { viewModel.closeCreateRippleModal() },
            onPublish = { text, category, imageUri, videoUri, aspectRatio ->
                viewModel.publishNewRipple(
                    text = text,
                    authorName = authorLabel,
                    authorAvatar = authorAvatar,
                    category = category,
                    imgUrl = imageUri,
                    videoUri = videoUri,
                    aspectRatio = aspectRatio,
                    targetGroup = null
                )
            }
        )
    }
}

@Composable
fun ShareToChatDialog(
    post: RipplePost,
    contacts: List<BlipContact>,
    onDismiss: () -> Unit,
    onSendToChats: (selectedIds: List<Int>, comment: String) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val selectedIds = remember { mutableStateListOf<Int>() }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "চ্যাটে শেয়ার করুন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain
                    )
                )
                TextButton(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "${post.author}:\n${post.fullText}\n— Blicora")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "শেয়ার করুন"))
                    }
                ) {
                    Text("অন্য অ্যাপ", fontSize = 11.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "যাদের পাঠাতে চান নির্বাচন করুন (${selectedIds.size} জন):",
                    style = MaterialTheme.typography.labelSmall.copy(color = palette.textMuted)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(contacts, key = { it.id }) { contact ->
                        val isChecked = selectedIds.contains(contact.id)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isChecked) AccentBlip.copy(alpha = 0.1f) else palette.background,
                            border = BorderStroke(1.dp, if (isChecked) AccentBlip else palette.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) selectedIds.remove(contact.id)
                                    else selectedIds.add(contact.id)
                                }
                                .testTag("share_chat_contact_${contact.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = contact.avatar,
                                    contentDescription = contact.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textMain
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.role,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = palette.textMuted,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (!selectedIds.contains(contact.id)) selectedIds.add(contact.id)
                                        } else {
                                            selectedIds.remove(contact.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = { Text("মন্তব্য লিখুন (ঐচ্ছিক)...", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_chat_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendToChats(selectedIds.toList(), comment) },
                enabled = selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlip,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("share_chat_send_btn")
            ) {
                Text("Send (${selectedIds.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = palette.textMain)
            }
        }
    )
}

@Composable
fun RippleSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    Surface(
        color = palette.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .height(38.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Ripples",
                tint = palette.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "পোস্ট, নোট বা ডিপার্টমেন্ট খুঁজুন...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = palette.textMuted,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMain,
                        fontSize = 12.5.sp
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ripple_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = palette.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProportionalPostImage(
    imageUrl: String,
    aspectRatio: Float,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = LocalBlicoraPalette.current
    val safeRatio = remember(aspectRatio) { aspectRatio.coerceIn(9f / 16f, 16f / 9f) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val maxW = maxWidth
        val maxH = 440.dp
        val wFromMaxH = maxH * safeRatio
        val finalW = if (wFromMaxH < maxW) wFromMaxH else maxW
        val finalH = finalW / safeRatio

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Post Media",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(finalW)
                .height(finalH)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.border.copy(alpha = 0.2f))
                .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
        )
    }
}

@Composable
private fun ExpandableThirtyWordText(
    text: String,
    textColor: Color,
    accentColor: Color
) {
    var expanded by remember(text) { mutableStateOf(false) }
    val words = remember(text) { text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } }
    val needsTruncation = words.size > 30

    if (!needsTruncation) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = textColor,
                lineHeight = 21.sp,
                fontSize = 13.5.sp
            )
        )
    } else {
        val preview = remember(words) { words.take(30).joinToString(" ") }
        val annotated = buildAnnotatedString {
            append(if (expanded) text else preview)
            append(" ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "toggle_see_more",
                    linkInteractionListener = { expanded = !expanded }
                )
            ) {
                withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(if (expanded) "See less" else "...See more")
                }
            }
        }
        Text(
            text = annotated,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = textColor,
                lineHeight = 21.sp,
                fontSize = 13.5.sp
            )
        )
    }
}

@Composable
fun RipplePostCard(
    post: RipplePost,
    onLikeClick: () -> Unit,
    onDislikeClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onSaveToNotesClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onImageClick: () -> Unit,
    onCardClick: () -> Unit,
    onGroupClick: ((String) -> Unit)? = null
) {
    val palette = LocalBlicoraPalette.current
    var isBouncing by remember { mutableStateOf(false) }

    val likeScale by animateFloatAsState(
        targetValue = if (isBouncing) 1.25f else 1.0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "like_bounce"
    )

    LaunchedEffect(isBouncing) {
        if (isBouncing) {
            delay(150)
            isBouncing = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("ripple_post_card_${post.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PostHeaderIdentity(
                    post = post,
                    onGroupClick = onGroupClick,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("ripple_bookmark_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark Post",
                        tint = if (post.isBookmarked) AccentAmber else palette.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 30-Word Truncation + Inline See More
            if (post.fullText.isNotBlank()) {
                ExpandableThirtyWordText(
                    text = post.fullText,
                    textColor = palette.textMain,
                    accentColor = palette.accent
                )
            }

            // Exact 3.dp spacing around media
            if (post.hasImage && post.imgUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                ProportionalPostImage(
                    imageUrl = post.imgUrl,
                    aspectRatio = post.aspectRatio,
                    onClick = onImageClick
                )
            }

            if (post.hasVideo && post.videoUri.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                PostVideoAttachmentCard(
                    videoUri = post.videoUri,
                    aspectRatio = post.aspectRatio
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            isBouncing = true
                            onLikeClick()
                        }
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                        .testTag("ripple_like_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Like",
                        tint = if (post.isLiked) AccentRipple else palette.textMuted,
                        modifier = Modifier
                            .size(17.dp)
                            .scale(likeScale)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.likes}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (post.isLiked) AccentRipple else palette.textMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDislikeClick() }
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = if (post.isDisliked) Icons.Default.ThumbDown else Icons.Outlined.ThumbDown,
                        contentDescription = "Dislike",
                        tint = if (post.isDisliked) AccentClash else palette.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCommentClick)
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                        .testTag("ripple_comment_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = palette.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.comments}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = palette.textMuted,
                            fontSize = 11.5.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSaveToNotesClick)
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                        .testTag("ripple_save_note_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Save to Notes",
                        tint = AccentBlip,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "নোট",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AccentBlip,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShareClick)
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                        .testTag("ripple_share_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share to Chat",
                        tint = palette.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                    if (post.shares > 0) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${post.shares}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMuted,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RipplePostDetailDialog(
    post: RipplePost,
    onDismiss: () -> Unit,
    onLikePost: () -> Unit,
    onDislikePost: () -> Unit,
    onBookmarkPost: () -> Unit,
    onImageClick: () -> Unit,
    onLikeComment: (String) -> Unit,
    onAddComment: (String) -> Unit
) {
    val palette = LocalBlicoraPalette.current
    var commentInput by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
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
                            onClick = onDismiss,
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
                            text = "পোস্ট ও মন্তব্য (${post.commentsList.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMain,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onBookmarkPost,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (post.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (post.isBookmarked) AccentAmber else palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                PostHeaderIdentity(
                                    post = post,
                                    onGroupClick = null,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                if (post.fullText.isNotBlank()) {
                                    Text(
                                        text = post.fullText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = palette.textMain,
                                            lineHeight = 22.sp
                                        )
                                    )
                                }

                                if (post.hasImage && post.imgUrl.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ProportionalPostImage(
                                        imageUrl = post.imgUrl,
                                        aspectRatio = post.aspectRatio,
                                        onClick = onImageClick
                                    )
                                }

                                if (post.hasVideo && post.videoUri.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    PostVideoAttachmentCard(
                                        videoUri = post.videoUri,
                                        aspectRatio = post.aspectRatio
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(onClick = onLikePost)
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (post.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                            contentDescription = "Like",
                                            tint = if (post.isLiked) AccentRipple else palette.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${post.likes} লাইক",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (post.isLiked) AccentRipple else palette.textMuted
                                            )
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(onClick = onDislikePost)
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (post.isDisliked) Icons.Default.ThumbDown else Icons.Outlined.ThumbDown,
                                            contentDescription = "Dislike",
                                            tint = if (post.isDisliked) AccentClash else palette.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "মন্তব্যসমূহ",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = palette.textMuted
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(post.commentsList, key = { it.id }) { comment ->
                        RippleCommentItem(
                            comment = comment,
                            onLikeClick = { onLikeComment(comment.id) }
                        )
                    }
                }

                // Comment Input
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = {
                                Text(
                                    text = "আপনার মন্তব্য লিখুন...",
                                    color = palette.textMuted,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = palette.background,
                                unfocusedContainerColor = palette.background,
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.border,
                                focusedTextColor = palette.textMain,
                                unfocusedTextColor = palette.textMain
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (commentInput.isBlank()) palette.border else palette.accent,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable(enabled = commentInput.isNotBlank()) {
                                    onAddComment(commentInput.trim())
                                    commentInput = ""
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Comment",
                                    tint = if (commentInput.isBlank()) palette.textMuted else palette.onAccent,
                                    modifier = Modifier.size(18.dp)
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
fun RippleCommentItem(
    comment: RippleComment,
    onLikeClick: () -> Unit
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(comment.avatar)
                .crossfade(true)
                .build(),
            contentDescription = comment.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = comment.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = palette.textMain
                        )
                    )
                    Text(
                        text = comment.time,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 10.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = comment.text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textMain,
                        lineHeight = 19.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable(onClick = onLikeClick)
                        .padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = if (comment.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Like Comment",
                        tint = if (comment.isLiked) AccentRipple else palette.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${comment.likes}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (comment.isLiked) AccentRipple else palette.textMuted,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PostHeaderIdentity(
    post: RipplePost,
    onGroupClick: ((String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val isGroupPost = !post.groupId.isNullOrBlank() && !post.groupName.isNullOrBlank()

    if (isGroupPost) {
        val gColor = Color(post.groupColorHex ?: 0xFF2563EB)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.let { base ->
                if (onGroupClick != null && post.groupId != null) {
                    base.clickable { onGroupClick(post.groupId) }
                } else base
            }
        ) {
            Box(modifier = Modifier.size(46.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(11.dp))
                        .background(gColor)
                ) {
                    if (!post.groupLogoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(post.groupLogoUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = post.groupName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = post.groupName.orEmpty().take(2).uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(post.avatar)
                        .crossfade(true)
                        .build(),
                    contentDescription = post.author,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .border(2.dp, palette.surface, CircleShape)
                        .background(palette.border, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.groupName.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${post.author} • ${post.time}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.textMuted,
                        fontSize = 10.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(post.avatar)
                    .crossfade(true)
                    .build(),
                contentDescription = post.author,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, palette.accent.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.author,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = palette.textMain,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = post.time,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = palette.textMuted,
                        fontSize = 10.5.sp
                    )
                )
            }
        }
    }
}

@Composable
fun PostVideoAttachmentCard(
    videoUri: String,
    aspectRatio: Float = 16f / 9f
) {
    var showVideoPlayer by remember { mutableStateOf(false) }
    val safeRatio = remember(aspectRatio) { aspectRatio.coerceIn(9f / 16f, 16f / 9f) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val maxW = maxWidth
        val maxH = 440.dp
        val wFromMaxH = maxH * safeRatio
        val finalW = if (wFromMaxH < maxW) wFromMaxH else maxW
        val finalH = finalW / safeRatio

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.dp, AccentAura.copy(alpha = 0.45f)),
            modifier = Modifier
                .width(finalW)
                .height(finalH)
                .clickable { showVideoPlayer = true }
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = "Play Video",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ভিডিও দেখতে ট্যাপ করুন",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }

    if (showVideoPlayer) {
        Dialog(
            onDismissRequest = { showVideoPlayer = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse(videoUri))
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            start()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                IconButton(
                    onClick = { showVideoPlayer = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Video",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

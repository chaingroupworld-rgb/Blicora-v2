package com.example.data.model

data class RippleComment(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val avatar: String,
    val text: String,
    val time: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false
)

data class CampusGroup(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val categoryDepartment: String,
    val logoUri: String = "",
    val logoColorHex: Long = 0xFF2563EB,
    val bannerUri: String = "",
    val bannerStartHex: Long = 0xFF1D4ED8,
    val bannerEndHex: Long = 0xFF7C3AED,
    val memberCount: Int = 1,
    val isJoined: Boolean = true,
    val isCreatedByUser: Boolean = false,
    val isPrivate: Boolean = false
)

data class RipplePost(
    val id: Int,
    val author: String,
    val avatar: String,
    val time: String,
    val fullText: String,
    val category: String = "ক্যাম্পাস",
    val imgUrl: String = "",
    val hasImage: Boolean = false,
    val videoUri: String = "",
    val hasVideo: Boolean = false,
    val aspectRatio: Float = 16f / 9f,
    val groupId: String? = null,
    val groupName: String? = null,
    val groupLogoUri: String? = null,
    val groupColorHex: Long? = null,
    val likes: Int,
    val comments: Int,
    val shares: Int,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val isBookmarked: Boolean = false,
    val commentsList: List<RippleComment> = emptyList()
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "bot"
    val text: String,
    val time: String,
    val videoUri: String = "",
    val videoMeta: String = "",
    val aspectRatio: Float = 16f / 9f,
    val imageUri: String = "",
    val voiceUri: String = "",
    val voiceDurationSec: Int = 0,
    val fileUri: String = "",
    val fileName: String = "",
    val fileMime: String = "",
    val fileSizeText: String = "",
    val sharedPostAuthor: String = "",
    val sharedPostText: String = ""
)

data class BlipContact(
    val id: Int,
    val name: String,
    val role: String = "Polytechnic Student",
    val avatar: String,
    val msg: String,
    val time: String,
    val unread: Int,
    val isOnline: Boolean = true,
    val history: List<ChatMessage> = emptyList()
)

data class ClashGame(
    val id: String,
    val title: String,
    val playersCount: String,
    val imageUrl: String
)

data class TechQuizQuestion(
    val id: Int,
    val department: String,
    val questionBn: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationBn: String
)

data class AuraAiModelSpec(
    val modelId: String,
    val displayName: String,
    val badgeTag: String,
    val accentHex: Long
)

data class AuraMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "aura"
    val text: String,
    val time: String,
    val modelId: String = "",
    val modelDisplayName: String = "",
    val isStreaming: Boolean = false,
    val errorMessage: String? = null,
    val promptForRetry: String? = null,
    val attachmentType: String? = null, // "camera", "photo", "audio"
    val attachmentName: String? = null
)

data class AuraChatSession(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val messages: List<AuraMessage>,
    val timestamp: Long = System.currentTimeMillis()
)

data class AppNotificationItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val time: String,
    val category: String,
    val isUnread: Boolean = true
)

data class TeacherRoutineSlot(
    val day: String,
    val time: String,
    val subject: String,
    val room: String,
    val deptSem: String
)

data class TeacherRoutineProfile(
    val id: Int,
    val name: String,
    val nameEn: String,
    val position: String,
    val department: String,
    val avatarUrl: String,
    val slots: List<TeacherRoutineSlot>
)

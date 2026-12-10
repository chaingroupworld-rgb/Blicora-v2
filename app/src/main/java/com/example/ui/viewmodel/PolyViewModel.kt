package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.util.NoteVaultManager
import com.example.util.RoutineNotificationScheduler
import kotlinx.coroutines.Dispatchers
import com.example.data.model.AppNotificationItem
import com.example.data.model.AuraAiModelSpec
import com.example.data.model.AuraChatSession
import com.example.data.model.AuraMessage
import com.example.data.model.BlipContact
import com.example.data.model.BtebGrade
import com.example.data.model.BtebProbidhan
import com.example.data.model.CampusGroup
import com.example.data.model.ChatMessage
import com.example.data.model.DailyRoutineTask
import com.example.data.model.RippleComment
import com.example.data.model.RipplePost
import com.example.data.model.RoutineItem
import com.example.data.model.SemesterRecord
import com.example.data.model.StudyNote
import com.example.data.model.Subject
import com.example.data.model.TeacherRoutineProfile
import com.example.data.model.UserProfile
import com.example.data.repository.BlicoraData
import com.example.data.repository.DepartmentItem
import com.example.data.repository.PolyRepository
import com.example.data.repository.PolytechnicInstitute
import com.example.data.repository.SyllabusData
import com.example.ui.components.PostLinkSanitizer
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val AURA_TAG = "AuraGeminiAI"

data class SubjectGradeInput(
    val id: String = java.util.UUID.randomUUID().toString(),
    val subjectName: String,
    val subjectCode: String = "",
    val credit: Double = 3.0,
    val grade: BtebGrade = BtebGrade.A_PLUS
)

enum class AuthScreenState {
    WELCOME,
    EMAIL_LOGIN,
    EMAIL_SIGNUP,
    GOOGLE_VERIFY,
    PHOTO_UPLOAD,
    LOGIN,
    SIGNUP_STEP_1,
    SIGNUP_STEP_2
}

data class PasswordCriteria(
    val hasMinLength: Boolean,
    val hasCapital: Boolean,
    val hasSmall: Boolean,
    val hasDigit: Boolean,
    val hasSpecial: Boolean
) {
    val isValid: Boolean get() = hasCapital && hasSmall && hasDigit && hasSpecial && hasMinLength
}

class PolyViewModel(private val repository: PolyRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureUnverifiedUsersLoggedOut()
            repository.prePopulateIfEmpty()
        }
        viewModelScope.launch {
            repository.allSemesterRecords.collect { records ->
                if (records.isNotEmpty()) {
                    val updated = _semesterGpaInputs.value.toMutableMap()
                    records.forEach { rec ->
                        updated[rec.semesterNumber] = rec.gpa.coerceIn(0.0, 4.0)
                    }
                    _semesterGpaInputs.value = updated
                }
            }
        }
    }

    // Active User Authentication State
    val activeUser: StateFlow<UserProfile?> = repository.activeUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _authScreenState = MutableStateFlow(AuthScreenState.WELCOME)
    val authScreenState: StateFlow<AuthScreenState> = _authScreenState.asStateFlow()

    fun navigateAuth(state: AuthScreenState) {
        _authScreenState.value = state
    }

    // Google verification flow flag
    private val _isGoogleVerificationFlow = MutableStateFlow(false)
    val isGoogleVerificationFlow: StateFlow<Boolean> = _isGoogleVerificationFlow.asStateFlow()

    private val _pendingGoogleUser = MutableStateFlow<UserProfile?>(null)
    val pendingGoogleUser: StateFlow<UserProfile?> = _pendingGoogleUser.asStateFlow()

    // Signup / Verification In-Progress Data
    val signupFullName = MutableStateFlow("")
    val signupEmail = MutableStateFlow("")
    val signupMobile = MutableStateFlow("")
    val signupPassword = MutableStateFlow("")
    val signupConfirmPassword = MutableStateFlow("")
    val signupClassRoll = MutableStateFlow("")
    val signupAvatarUri = MutableStateFlow("")
    val signupAvatarBitmap = MutableStateFlow<Bitmap?>(null)

    private val _signupPolytechnicType = MutableStateFlow<String?>("সরকারি")
    val signupPolytechnicType: StateFlow<String?> = _signupPolytechnicType.asStateFlow()

    private val _signupSelectedPolytechnic = MutableStateFlow<PolytechnicInstitute?>(null)
    val signupSelectedPolytechnic: StateFlow<PolytechnicInstitute?> = _signupSelectedPolytechnic.asStateFlow()

    private val _signupSelectedDepartment = MutableStateFlow<DepartmentItem?>(null)
    val signupSelectedDepartment: StateFlow<DepartmentItem?> = _signupSelectedDepartment.asStateFlow()

    private val _signupSelectedSemester = MutableStateFlow(1)
    val signupSelectedSemester: StateFlow<Int> = _signupSelectedSemester.asStateFlow()

    fun setSignupPolytechnicType(typeBn: String) {
        _signupPolytechnicType.value = typeBn
        if (_signupSelectedPolytechnic.value?.typeBn != typeBn) {
            _signupSelectedPolytechnic.value = null
        }
    }

    fun setSignupSelectedPolytechnic(institute: PolytechnicInstitute) {
        _signupSelectedPolytechnic.value = institute
    }

    fun setSignupSelectedDepartment(dept: DepartmentItem) {
        _signupSelectedDepartment.value = dept
    }

    fun setSignupSelectedSemester(sem: Int) {
        _signupSelectedSemester.value = sem
    }

    fun checkPasswordCriteria(password: String): PasswordCriteria {
        return PasswordCriteria(
            hasMinLength = password.length >= 6,
            hasCapital = password.any { it.isUpperCase() },
            hasSmall = password.any { it.isLowerCase() },
            hasDigit = password.any { it.isDigit() },
            hasSpecial = password.any { !it.isLetterOrDigit() }
        )
    }

    // 1. Google Sign-In Result Handler
    fun handleGoogleAccountResult(
        email: String,
        displayName: String,
        photoUrl: String,
        onDirectSuccess: () -> Unit,
        onNeedVerification: () -> Unit
    ) {
        viewModelScope.launch {
            val (user, isVerified) = repository.handleGoogleAccount(email, displayName, photoUrl)
            if (isVerified) {
                _pendingGoogleUser.value = null
                _isGoogleVerificationFlow.value = false
                onDirectSuccess()
            } else {
                _pendingGoogleUser.value = user
                _isGoogleVerificationFlow.value = true
                signupFullName.value = user.fullName
                signupEmail.value = user.email
                signupAvatarUri.value = user.avatarUri
                _authScreenState.value = AuthScreenState.GOOGLE_VERIFY
                onNeedVerification()
            }
        }
    }

    // 2. Email Login Action
    fun loginWithEmail(
        email: String,
        pass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "ইমেইল ও পাসওয়ার্ড প্রদান করুন")
            return
        }

        viewModelScope.launch {
            val user = repository.loginWithEmail(email, pass)
            if (user != null) {
                onResult(true, "লগইন সফল হয়েছে!")
            } else {
                onResult(false, "ইমেইল বা পাসওয়ার্ড সঠিক নয়")
            }
        }
    }

    // 3. Prepare Email Signup Step 1
    fun prepareEmailSignup(
        fullName: String,
        email: String,
        mobile: String,
        classRoll: String,
        pass: String,
        confirmPass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (fullName.isBlank() || email.isBlank() || mobile.isBlank() || classRoll.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            onResult(false, "সকল তথ্য পূরণ করা আবশ্যক")
            return
        }
        if (!email.contains("@") || !email.contains(".")) {
            onResult(false, "সঠিক ইমেইল ঠিকানা দিন")
            return
        }
        if (mobile.length < 10) {
            onResult(false, "সঠিক মোবাইল নম্বর দিন (কমপক্ষে ১০ ডিজিট)")
            return
        }
        if (_signupSelectedPolytechnic.value == null) {
            onResult(false, "পলিটেকনিক নির্বাচন করুন")
            return
        }
        if (_signupSelectedDepartment.value == null) {
            onResult(false, "ডিপার্টমেন্ট নির্বাচন করুন")
            return
        }
        val criteria = checkPasswordCriteria(pass)
        if (!criteria.isValid) {
            onResult(false, "পাসওয়ার্ডে অন্তত ১টি ক্যাপিটাল, ১টি স্মল, ১টি সংখ্যা ও ১টি স্পেশাল ক্যারেক্টার থাকা আবশ্যক")
            return
        }
        if (pass != confirmPass) {
            onResult(false, "পাসওয়ার্ড ও কনফার্ম পাসওয়ার্ড মিলছে না")
            return
        }

        signupFullName.value = fullName.trim()
        signupEmail.value = email.trim()
        signupMobile.value = mobile.trim()
        signupClassRoll.value = classRoll.trim()
        signupPassword.value = pass
        signupConfirmPassword.value = confirmPass
        _isGoogleVerificationFlow.value = false

        _authScreenState.value = AuthScreenState.PHOTO_UPLOAD
        onResult(true, "")
    }

    // 4. Prepare Google Verification Form
    fun prepareGoogleVerification(
        fullName: String,
        mobile: String,
        classRoll: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (fullName.isBlank()) {
            onResult(false, "আপনার নাম প্রদান করুন")
            return
        }
        if (mobile.isBlank() || mobile.length < 10) {
            onResult(false, "সঠিক মোবাইল নম্বর প্রদান করুন")
            return
        }
        if (_signupSelectedPolytechnic.value == null) {
            onResult(false, "পলিটেকনিক নির্বাচন করুন")
            return
        }
        if (_signupSelectedDepartment.value == null) {
            onResult(false, "ডিপার্টমেন্ট নির্বাচন করুন")
            return
        }
        if (classRoll.isBlank()) {
            onResult(false, "ক্লাস রোল নম্বর প্রদান করুন")
            return
        }

        signupFullName.value = fullName.trim()
        signupMobile.value = mobile.trim()
        signupClassRoll.value = classRoll.trim()
        _isGoogleVerificationFlow.value = true

        _authScreenState.value = AuthScreenState.PHOTO_UPLOAD
        onResult(true, "")
    }

    // 5. Complete Signup / Verification with Photo
    fun completeSignupWithPhoto(
        avatarUri: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val poly = _signupSelectedPolytechnic.value
            val dept = _signupSelectedDepartment.value
            if (poly == null || dept == null) {
                onResult(false, "পলিটেকনিক বা ডিপার্টমেন্ট পাওয়া যায়নি")
                return@launch
            }

            if (_isGoogleVerificationFlow.value) {
                val pending = _pendingGoogleUser.value
                if (pending != null) {
                    repository.completeVerification(
                        user = pending,
                        fullName = signupFullName.value,
                        mobile = signupMobile.value,
                        polyName = poly.nameBn,
                        polyType = poly.typeBn,
                        district = poly.district,
                        latitude = poly.latitude,
                        longitude = poly.longitude,
                        department = dept.nameBn,
                        semester = _signupSelectedSemester.value,
                        classRoll = signupClassRoll.value,
                        avatarUri = avatarUri.ifBlank { signupAvatarUri.value }
                    )
                    _pendingGoogleUser.value = null
                    onResult(true, "গুগল অ্যাকাউন্ট ভেরিফিকেশন সফল হয়েছে!")
                    return@launch
                }
            }

            // Email Signup
            val newUser = UserProfile(
                fullName = signupFullName.value,
                classRoll = signupClassRoll.value,
                mobile = signupMobile.value,
                email = signupEmail.value,
                password = signupPassword.value,
                polytechnicName = poly.nameBn,
                polytechnicType = poly.typeBn,
                district = poly.district,
                latitude = poly.latitude,
                longitude = poly.longitude,
                departmentName = dept.nameBn,
                semester = _signupSelectedSemester.value,
                avatarUri = avatarUri,
                customVerified = true,
                authProvider = "email",
                isLoggedIn = true
            )
            repository.signup(newUser)
            onResult(true, "অ্যাকাউন্ট তৈরি সফল হয়েছে!")
        }
    }

    // Backward compatibility helper
    fun login(
        identifier: String,
        boardRoll: String,
        pass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        loginWithEmail(identifier, pass, onResult)
    }

    fun completeSignup(
        fullName: String,
        classRoll: String,
        sscBoardRoll: String,
        mobile: String,
        email: String,
        pass: String,
        confirmPass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        prepareEmailSignup(fullName, email, mobile, classRoll, pass, confirmPass, onResult)
    }

    fun updateActiveUserProfile(fullName: String, classRoll: String, semester: Int) {
        val current = activeUser.value ?: return
        if (fullName.isBlank() || classRoll.isBlank()) return
        viewModelScope.launch {
            repository.updateUser(
                current.copy(
                    fullName = fullName.trim(),
                    classRoll = classRoll.trim(),
                    semester = semester.coerceIn(1, 8)
                )
            )
        }
    }

    fun loginAsDemoStudent(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        loginWithEmail("a@a.a", "AA", onResult)
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _authScreenState.value = AuthScreenState.WELCOME
        }
    }

    fun saveAuraReplyToNotes(replyText: String) {
        val cleaned = replyText.trim()
        if (cleaned.isBlank()) return
        val firstLine = cleaned.lineSequence().firstOrNull { it.isNotBlank() }?.take(48) ?: "Aura AI নোট"
        addNote(
            StudyNote(
                title = "Aura AI: $firstLine",
                content = cleaned,
                category = "",
                subjectCode = "Aura AI",
                subjectName = "Aura AI",
                isImportant = true
            )
        )
    }

    // Navigation Tab (Default to "ripple" / Feed)
    private val _currentTab = MutableStateFlow("ripple")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    fun selectTab(tab: String) {
        _currentTab.value = tab
        isNavVisible.value = true
    }

    // Dedicated Academic Full-Screen Module Navigation ("cgpa", "syllabus", "routine", "notes", "clash")
    private val _activeAcademicScreen = MutableStateFlow<String?>(null)
    val activeAcademicScreen: StateFlow<String?> = _activeAcademicScreen.asStateFlow()

    fun openAcademicScreen(screen: String) {
        isProfileScreenOpen.value = false
        _activeAcademicScreen.value = screen
    }

    fun closeAcademicScreen() {
        activeGroup.value = null
        _activeAcademicScreen.value = null
    }

    // ==========================================
    // BLICORA CORE STATE & ACTIONS
    // ==========================================

    val ripplePosts = MutableStateFlow<List<RipplePost>>(BlicoraData.createInitialRipplePosts())
    val campusGroups = MutableStateFlow<List<CampusGroup>>(BlicoraData.createInitialCampusGroups())
    val activeGroup = MutableStateFlow<CampusGroup?>(null)
    val blipContacts = MutableStateFlow<List<BlipContact>>(BlicoraData.createInitialBlipContacts())
    val activeChatContact = MutableStateFlow<BlipContact?>(null)
    val activeDetailPost = MutableStateFlow<RipplePost?>(null)
    val auraMessages = MutableStateFlow<List<AuraMessage>>(BlicoraData.createInitialAuraMessages())
    val isChatContactTyping = MutableStateFlow(false)
    val isAuraGenerating = MutableStateFlow(false)
    val auraErrorMessage = MutableStateFlow<String?>(null)
    private var lastAuraPrompt: String? = null

    // Clash Arcade High Scores
    private val _cyberDodgeHighScore = MutableStateFlow(0)
    val cyberDodgeHighScore: StateFlow<Int> = _cyberDodgeHighScore.asStateFlow()

    private val _reflexBlitzHighScore = MutableStateFlow(0)
    val reflexBlitzHighScore: StateFlow<Int> = _reflexBlitzHighScore.asStateFlow()

    private val _techQuizHighScore = MutableStateFlow(0)
    val techQuizHighScore: StateFlow<Int> = _techQuizHighScore.asStateFlow()

    fun recordCyberDodgeScore(score: Int) {
        if (score > _cyberDodgeHighScore.value) {
            _cyberDodgeHighScore.value = score
        }
    }

    fun recordReflexBlitzScore(score: Int) {
        if (score > _reflexBlitzHighScore.value) {
            _reflexBlitzHighScore.value = score
        }
    }

    fun recordTechQuizScore(score: Int) {
        if (score > _techQuizHighScore.value) {
            _techQuizHighScore.value = score
        }
    }

    val notifications = MutableStateFlow<List<AppNotificationItem>>(BlicoraData.createInitialNotifications())

    fun markNotificationRead(id: Int) {
        notifications.update { list ->
            list.map { if (it.id == id) it.copy(isUnread = false) else it }
        }
    }

    fun markAllNotificationsRead() {
        notifications.update { list ->
            list.map { it.copy(isUnread = false) }
        }
    }

    val auraModels: List<AuraAiModelSpec> = BlicoraData.freeGeminiModels
    private val auraModelCache = mutableMapOf<String, GenerativeModel>()
    private val auraChatSessions = mutableMapOf<String, Chat>()

    val auraSessions = MutableStateFlow<List<AuraChatSession>>(emptyList())
    val activeSessionId = MutableStateFlow<String?>(null)

    private fun getOrCreateAuraModel(modelId: String = "gemini-3.5-flash-lite"): GenerativeModel {
        return auraModelCache.getOrPut(modelId) {
            Firebase.ai.generativeModel(
                modelName = modelId,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                },
                systemInstruction = content {
                    text(
                        "You are Aura A17 inside Blicora (a smart campus app for Bangladesh Polytechnic Diploma-in-Engineering students under BTEB). " +
                            "Respond naturally in the same language the user uses (clear Bangla, Banglish, or English). " +
                            "Be accurate, friendly, helpful, and concise."
                    )
                }
            )
        }
    }

    private fun getOrCreateAuraChat(modelId: String = "gemini-3.5-flash-lite"): Chat {
        return auraChatSessions.getOrPut(modelId) {
            getOrCreateAuraModel(modelId).startChat()
        }
    }

    fun startNewAuraChat() {
        if (isAuraGenerating.value) return
        saveCurrentSessionToHistoryIfNeeded()
        auraChatSessions.clear()
        auraErrorMessage.value = null
        lastAuraPrompt = null
        lastAuraBitmap = null
        lastAuraAudioName = null
        lastAuraAttachmentType = null
        auraMessages.value = BlicoraData.createInitialAuraMessages()
        activeSessionId.value = java.util.UUID.randomUUID().toString()
    }

    fun loadAuraSession(sessionId: String) {
        if (isAuraGenerating.value) return
        saveCurrentSessionToHistoryIfNeeded()
        val session = auraSessions.value.find { it.id == sessionId } ?: return
        auraChatSessions.clear()
        activeSessionId.value = sessionId
        auraMessages.value = session.messages
        auraErrorMessage.value = null
        lastAuraPrompt = null
        lastAuraBitmap = null
        lastAuraAudioName = null
        lastAuraAttachmentType = null
    }

    fun deleteAuraSession(sessionId: String) {
        auraSessions.update { list -> list.filter { it.id != sessionId } }
        if (activeSessionId.value == sessionId) {
            startNewAuraChat()
        }
    }

    private fun saveCurrentSessionToHistoryIfNeeded() {
        val currentMsgs = auraMessages.value
        val userMsg = currentMsgs.firstOrNull { it.sender == "user" }
        if (userMsg != null) {
            val title = userMsg.text.take(36).trim().ifBlank { "Aura AI Chat" }
            val currentId = activeSessionId.value ?: java.util.UUID.randomUUID().toString()
            activeSessionId.value = currentId
            auraSessions.update { list ->
                val existing = list.indexOfFirst { it.id == currentId }
                if (existing >= 0) {
                    list.toMutableList().apply {
                        this[existing] = AuraChatSession(
                            id = currentId,
                            title = title,
                            messages = currentMsgs,
                            timestamp = System.currentTimeMillis()
                        )
                    }
                } else {
                    listOf(
                        AuraChatSession(
                            id = currentId,
                            title = title,
                            messages = currentMsgs,
                            timestamp = System.currentTimeMillis()
                        )
                    ) + list
                }
            }
        }
    }

    fun resetAuraChat() {
        startNewAuraChat()
    }

    fun askAuraWithPrompt(prompt: String) {
        _activeAcademicScreen.value = null
        isToolsScreenOpen.value = false
        isMenuScreenOpen.value = false
        isProfileScreenOpen.value = false
        _currentTab.value = "aura"
        sendAuraMessage(prompt)
    }

    // Theme Mode (false = Clean Light, true = Deep Slate Dark)
    val isDarkTheme = MutableStateFlow(false)
    fun setDarkTheme(isDark: Boolean) { isDarkTheme.value = isDark }
    fun toggleDarkTheme() { isDarkTheme.value = !isDarkTheme.value }

    // Navigation and Search visibility on scroll
    val isNavVisible = MutableStateFlow(true)
    fun setNavVisible(visible: Boolean) { isNavVisible.value = visible }

    // Modals & Full Screens
    val isCreateRippleModalOpen = MutableStateFlow(false)
    val isPlusPopupOpen = MutableStateFlow(false)
    val isNotificationsOpen = MutableStateFlow(false)
    val isToolsScreenOpen = MutableStateFlow(false)
    val isNewChatDialogOpen = MutableStateFlow(false)
    val isAccountsModalOpen = MutableStateFlow(false)
    val isProfileScreenOpen = MutableStateFlow(false)
    val isSideDrawerOpen = MutableStateFlow(false)
    val isThemeModalOpen = MutableStateFlow(false)
    val isMenuScreenOpen = MutableStateFlow(false)

    fun openCreateRippleModal() { isCreateRippleModalOpen.value = true }
    fun closeCreateRippleModal() { isCreateRippleModalOpen.value = false }

    fun openPlusPopup() { isPlusPopupOpen.value = true }
    fun closePlusPopup() { isPlusPopupOpen.value = false }

    fun openNotifications() { isNotificationsOpen.value = true }
    fun closeNotifications() { isNotificationsOpen.value = false }

    fun openToolsScreen() { isToolsScreenOpen.value = true }
    fun closeToolsScreen() { isToolsScreenOpen.value = false }

    fun openNewChatDialog() { isNewChatDialogOpen.value = true }
    fun closeNewChatDialog() { isNewChatDialogOpen.value = false }

    fun openAccountsModal() { isAccountsModalOpen.value = true }
    fun closeAccountsModal() { isAccountsModalOpen.value = false }

    fun openProfileScreen() { isProfileScreenOpen.value = true }
    fun closeProfileScreen() { isProfileScreenOpen.value = false }

    fun openSideDrawer() { isSideDrawerOpen.value = true }
    fun closeSideDrawer() { isSideDrawerOpen.value = false }

    fun openMenuScreen() { isMenuScreenOpen.value = true }
    fun closeMenuScreen() { isMenuScreenOpen.value = false }

    fun openThemeModal() { isThemeModalOpen.value = true }
    fun closeThemeModal() { isThemeModalOpen.value = false }

    fun clearAuraError() { auraErrorMessage.value = null }

    fun toggleLikeRipple(postId: Int) {
        val list = ripplePosts.value.toMutableList()
        val index = list.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = list[index]
            val newIsLiked = !post.isLiked
            val newLikes = if (newIsLiked) post.likes + 1 else (post.likes - 1).coerceAtLeast(0)
            val updated = post.copy(
                isLiked = newIsLiked,
                likes = newLikes,
                isDisliked = if (newIsLiked) false else post.isDisliked
            )
            list[index] = updated
            ripplePosts.value = list
            if (activeDetailPost.value?.id == postId) {
                activeDetailPost.value = updated
            }
        }
    }

    fun toggleDislikeRipple(postId: Int) {
        val list = ripplePosts.value.toMutableList()
        val index = list.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = list[index]
            val newIsDisliked = !post.isDisliked
            val updated = post.copy(
                isDisliked = newIsDisliked,
                isLiked = if (newIsDisliked) false else post.isLiked,
                likes = if (newIsDisliked && post.isLiked) (post.likes - 1).coerceAtLeast(0) else post.likes
            )
            list[index] = updated
            ripplePosts.value = list
            if (activeDetailPost.value?.id == postId) {
                activeDetailPost.value = updated
            }
        }
    }

    fun toggleBookmarkRipple(postId: Int) {
        val list = ripplePosts.value.toMutableList()
        val index = list.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = list[index]
            val updated = post.copy(isBookmarked = !post.isBookmarked)
            list[index] = updated
            ripplePosts.value = list
            if (activeDetailPost.value?.id == postId) {
                activeDetailPost.value = updated
            }
        }
    }

    fun saveRippleToStudyNotes(post: RipplePost) {
        addNote(
            StudyNote(
                title = "${post.author.substringBefore("•").trim()} — ক্যাম্পাস পোস্ট",
                content = post.fullText,
                category = "",
                subjectCode = post.category,
                subjectName = post.category,
                isImportant = true
            )
        )
        if (!post.isBookmarked) {
            toggleBookmarkRipple(post.id)
        }
    }

    fun openGroup(group: CampusGroup) {
        activeGroup.value = group
    }

    fun openGroupById(groupId: String) {
        val found = campusGroups.value.find { it.id == groupId } ?: return
        activeGroup.value = found
        _activeAcademicScreen.value = "groups"
    }

    fun closeGroup() {
        activeGroup.value = null
    }

    fun createCampusGroup(
        name: String,
        description: String,
        categoryDepartment: String,
        logoUri: String,
        logoColorHex: Long,
        bannerUri: String,
        bannerStartHex: Long,
        bannerEndHex: Long,
        isPrivate: Boolean = false
    ): CampusGroup {
        val safeName = name.trim().take(30)
        val newGroup = CampusGroup(
            name = safeName,
            description = description.trim(),
            categoryDepartment = categoryDepartment,
            logoUri = logoUri,
            logoColorHex = logoColorHex,
            bannerUri = bannerUri,
            bannerStartHex = bannerStartHex,
            bannerEndHex = bannerEndHex,
            memberCount = 1,
            isJoined = true,
            isCreatedByUser = true,
            isPrivate = isPrivate
        )
        campusGroups.value = listOf(newGroup) + campusGroups.value
        return newGroup
    }

    fun sharePostToChats(post: RipplePost, contactIds: List<Int>, comment: String) {
        if (contactIds.isEmpty()) return
        val cleanComment = comment.trim()
        val now = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val authorClean = post.author.substringBefore("•").trim()
        val previewLine = buildString {
            if (cleanComment.isNotBlank()) {
                append(cleanComment)
            } else if (post.hasVideo) {
                append("শেয়ার করা ভিডিও ($authorClean)")
            } else if (post.hasImage) {
                append("শেয়ার করা পোস্ট ($authorClean)")
            } else {
                append("শেয়ার করা পোস্ট: ${post.fullText.take(40)}")
            }
        }

        val updatedContacts = blipContacts.value.map { contact ->
            if (contactIds.contains(contact.id)) {
                val msg = ChatMessage(
                    sender = "user",
                    text = cleanComment,
                    time = now,
                    videoUri = if (post.hasVideo) post.videoUri else "",
                    videoMeta = if (post.hasVideo) "শেয়ার করা ভিডিও" else "",
                    aspectRatio = post.aspectRatio,
                    imageUri = if (post.hasImage && !post.hasVideo) post.imgUrl else "",
                    sharedPostAuthor = authorClean,
                    sharedPostText = post.fullText
                )
                val updated = contact.copy(
                    msg = previewLine,
                    time = "এইমাত্র",
                    history = contact.history + msg
                )
                if (activeChatContact.value?.id == contact.id) {
                    activeChatContact.value = updated
                }
                updated
            } else {
                contact
            }
        }
        blipContacts.value = updatedContacts

        // Increment share count on post
        ripplePosts.update { posts ->
            posts.map { p ->
                if (p.id == post.id) {
                    val inc = p.copy(shares = p.shares + contactIds.size)
                    if (activeDetailPost.value?.id == post.id) {
                        activeDetailPost.value = inc
                    }
                    inc
                } else p
            }
        }
    }

    fun publishNewRipple(
        text: String,
        authorName: String,
        authorAvatar: String,
        category: String = "ক্যাম্পাস",
        imgUrl: String = "",
        videoUri: String = "",
        aspectRatio: Float = 16f / 9f,
        targetGroup: CampusGroup? = null
    ) {
        val sanitizedText = PostLinkSanitizer.stripLinks(text).trim()
        if (sanitizedText.isBlank() && imgUrl.isBlank() && videoUri.isBlank()) return

        val currentList = ripplePosts.value
        val newId = (currentList.maxOfOrNull { it.id } ?: 0) + 1
        val effectiveCategory = targetGroup?.categoryDepartment ?: category
        val newPost = RipplePost(
            id = newId,
            author = authorName.ifBlank { "শিক্ষার্থী" },
            avatar = authorAvatar.ifBlank { "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80" },
            time = "এইমাত্র • $effectiveCategory",
            fullText = sanitizedText,
            category = effectiveCategory,
            imgUrl = imgUrl,
            hasImage = imgUrl.isNotBlank(),
            videoUri = videoUri,
            hasVideo = videoUri.isNotBlank(),
            aspectRatio = aspectRatio,
            groupId = targetGroup?.id,
            groupName = targetGroup?.name,
            groupLogoUri = targetGroup?.logoUri?.ifBlank { null },
            groupColorHex = targetGroup?.logoColorHex,
            likes = 1,
            comments = 0,
            shares = 0,
            isLiked = true,
            isDisliked = false,
            commentsList = emptyList()
        )
        ripplePosts.value = listOf(newPost) + currentList
        if (targetGroup == null) {
            closeCreateRippleModal()
        }
    }

    fun openPostDetail(post: RipplePost) {
        activeDetailPost.value = post
    }

    fun closePostDetail() {
        activeDetailPost.value = null
    }

    fun addCommentToRipple(postId: Int, text: String, commenterName: String, commenterAvatar: String) {
        if (text.isBlank()) return
        val list = ripplePosts.value.toMutableList()
        val index = list.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = list[index]
            val newComment = RippleComment(
                name = commenterName.ifBlank { "শিক্ষার্থী" },
                avatar = commenterAvatar.ifBlank { "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80" },
                text = text,
                time = "এইমাত্র",
                likes = 0
            )
            val updatedComments = post.commentsList + newComment
            val updatedPost = post.copy(
                comments = post.comments + 1,
                commentsList = updatedComments
            )
            list[index] = updatedPost
            ripplePosts.value = list
            if (activeDetailPost.value?.id == postId) {
                activeDetailPost.value = updatedPost
            }
        }
    }

    fun toggleCommentLike(postId: Int, commentId: String) {
        val list = ripplePosts.value.toMutableList()
        val index = list.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = list[index]
            val updatedComments = post.commentsList.map { c ->
                if (c.id == commentId) {
                    val liked = !c.isLiked
                    c.copy(
                        isLiked = liked,
                        likes = if (liked) c.likes + 1 else (c.likes - 1).coerceAtLeast(0)
                    )
                } else c
            }
            val updatedPost = post.copy(commentsList = updatedComments)
            list[index] = updatedPost
            ripplePosts.value = list
            if (activeDetailPost.value?.id == postId) {
                activeDetailPost.value = updatedPost
            }
        }
    }

    fun openChat(contact: BlipContact) {
        val contacts = blipContacts.value.toMutableList()
        val index = contacts.indexOfFirst { it.id == contact.id }
        if (index != -1) {
            contacts[index] = contact.copy(unread = 0)
            blipContacts.value = contacts
            activeChatContact.value = contacts[index]
        } else {
            activeChatContact.value = contact
        }
    }

    fun closeChat() {
        activeChatContact.value = null
        isChatContactTyping.value = false
    }

    fun createNewBlipChat(name: String, role: String, firstMessage: String) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return
        val current = blipContacts.value
        val newId = (current.maxOfOrNull { it.id } ?: 0) + 1
        val now = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val initialHistory = if (firstMessage.isNotBlank()) {
            listOf(ChatMessage(sender = "user", text = firstMessage.trim(), time = now))
        } else {
            emptyList()
        }
        val newContact = BlipContact(
            id = newId,
            name = trimmedName,
            role = role.trim().ifBlank { "ক্যাম্পাস সহপাঠী" },
            avatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&h=120&q=80",
            msg = firstMessage.trim().ifBlank { "নতুন কথোপকথন শুরু হয়েছে" },
            time = "এইমাত্র",
            unread = 0,
            isOnline = true,
            history = initialHistory
        )
        blipContacts.value = listOf(newContact) + current
        activeChatContact.value = newContact
    }

    fun sendBlipMessage(contactId: Int, text: String) {
        if (text.isBlank()) return
        val contacts = blipContacts.value.toMutableList()
        val index = contacts.indexOfFirst { it.id == contactId }
        if (index == -1) return

        val contact = contacts[index]
        val timeSdf = SimpleDateFormat("h:mm a", Locale.ENGLISH)
        val currentTime = timeSdf.format(Date())

        val userMsg = ChatMessage(
            sender = "user",
            text = text,
            time = currentTime
        )
        val updatedHistory = contact.history + userMsg
        val updatedContact = contact.copy(
            msg = text,
            time = "এইমাত্র",
            history = updatedHistory
        )
        contacts[index] = updatedContact
        blipContacts.value = contacts
        activeChatContact.value = updatedContact

        viewModelScope.launch {
            isChatContactTyping.value = true
            delay(950)
            isChatContactTyping.value = false

            val replyText = when {
                text.contains("নোট", ignoreCase = true) || text.contains("note", ignoreCase = true) ->
                    "আমি একটু পরেই পিডিএফ আর নোটটা শেয়ার করে দিচ্ছি!"
                text.contains("ল্যাব", ignoreCase = true) || text.contains("class", ignoreCase = true) || text.contains("ক্লাস", ignoreCase = true) ->
                    "হ্যাঁ, রুটিন অনুযায়ী সময়মতো ল্যাবে দেখা হচ্ছে!"
                text.contains("?", ignoreCase = true) ->
                    "ভালো প্রশ্ন করেছো! আমি দেখে তোমাকে জানাচ্ছি।"
                text.contains("hello", ignoreCase = true) || text.contains("hi", ignoreCase = true) || text.contains("হ্যালো", ignoreCase = true) ->
                    "হ্যালো! কেমন চলছে তোমার সেমিস্টার প্রস্তুতি?"
                else ->
                    "ঠিক আছে, পেয়েছি! পরে ক্লাসে বিস্তারিত কথা হবে।"
            }
            val replyTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
            val botMsg = ChatMessage(
                sender = "bot",
                text = replyText,
                time = replyTime
            )

            val currentContacts = blipContacts.value.toMutableList()
            val cIdx = currentContacts.indexOfFirst { it.id == contactId }
            if (cIdx != -1) {
                val c = currentContacts[cIdx]
                val newHist = c.history + botMsg
                val freshContact = c.copy(msg = replyText, time = "এইমাত্র", history = newHist)
                currentContacts[cIdx] = freshContact
                blipContacts.value = currentContacts
                if (activeChatContact.value?.id == contactId) {
                    activeChatContact.value = freshContact
                }
            }
        }
    }

    fun sendBlipVideoMessage(
        contactId: Int,
        videoUri: String,
        videoMeta: String,
        aspectRatio: Float,
        caption: String = ""
    ) {
        if (videoUri.isBlank()) return
        val contacts = blipContacts.value.toMutableList()
        val index = contacts.indexOfFirst { it.id == contactId }
        if (index == -1) return

        val contact = contacts[index]
        val currentTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val displayCaption = caption.trim().ifBlank { "ভিডিও পাঠিয়েছেন" }

        val userMsg = ChatMessage(
            sender = "user",
            text = caption.trim(),
            time = currentTime,
            videoUri = videoUri,
            videoMeta = videoMeta,
            aspectRatio = aspectRatio
        )
        val updatedContact = contact.copy(
            msg = "🎥 $displayCaption",
            time = "এইমাত্র",
            history = contact.history + userMsg
        )
        contacts[index] = updatedContact
        blipContacts.value = contacts
        activeChatContact.value = updatedContact

        viewModelScope.launch {
            isChatContactTyping.value = true
            delay(950)
            isChatContactTyping.value = false

            val replyTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
            val botMsg = ChatMessage(
                sender = "bot",
                text = "ভিডিওটি পেয়েছি! সুন্দরভাবে দেখা যাচ্ছে।",
                time = replyTime
            )
            val currentContacts = blipContacts.value.toMutableList()
            val cIdx = currentContacts.indexOfFirst { it.id == contactId }
            if (cIdx != -1) {
                val c = currentContacts[cIdx]
                val freshContact = c.copy(
                    msg = botMsg.text,
                    time = "এইমাত্র",
                    history = c.history + botMsg
                )
                currentContacts[cIdx] = freshContact
                blipContacts.value = currentContacts
                if (activeChatContact.value?.id == contactId) {
                    activeChatContact.value = freshContact
                }
            }
        }
    }

    fun sendBlipAttachmentMessage(
        contactId: Int,
        imageUri: String = "",
        fileUri: String = "",
        fileName: String = "",
        fileMime: String = "",
        fileSizeText: String = "",
        aspectRatio: Float = 4f / 3f,
        caption: String = ""
    ) {
        if (imageUri.isBlank() && fileUri.isBlank()) return
        val contacts = blipContacts.value.toMutableList()
        val index = contacts.indexOfFirst { it.id == contactId }
        if (index == -1) return

        val contact = contacts[index]
        val currentTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val preview = when {
            caption.isNotBlank() -> caption.trim()
            imageUri.isNotBlank() -> "🖼️ ছবি পাঠিয়েছেন"
            else -> "📎 $fileName"
        }

        val userMsg = ChatMessage(
            sender = "user",
            text = caption.trim(),
            time = currentTime,
            imageUri = imageUri,
            aspectRatio = aspectRatio,
            fileUri = fileUri,
            fileName = fileName,
            fileMime = fileMime,
            fileSizeText = fileSizeText
        )
        val updatedContact = contact.copy(
            msg = preview,
            time = "এইমাত্র",
            history = contact.history + userMsg
        )
        contacts[index] = updatedContact
        blipContacts.value = contacts
        activeChatContact.value = updatedContact

        viewModelScope.launch {
            isChatContactTyping.value = true
            delay(850)
            isChatContactTyping.value = false

            val replyTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
            val replyBody = if (imageUri.isNotBlank()) "ছবিটি পেয়েছি, ধন্যবাদ!" else "ফাইলটি (${fileName.ifBlank { "Attachment" }}) পেয়েছি!"
            val botMsg = ChatMessage(sender = "bot", text = replyBody, time = replyTime)
            val currentContacts = blipContacts.value.toMutableList()
            val cIdx = currentContacts.indexOfFirst { it.id == contactId }
            if (cIdx != -1) {
                val c = currentContacts[cIdx]
                val fresh = c.copy(msg = replyBody, time = "এইমাত্র", history = c.history + botMsg)
                currentContacts[cIdx] = fresh
                blipContacts.value = currentContacts
                if (activeChatContact.value?.id == contactId) {
                    activeChatContact.value = fresh
                }
            }
        }
    }

    fun sendBlipVoiceMessage(
        contactId: Int,
        voiceUri: String,
        durationSec: Int
    ) {
        if (voiceUri.isBlank()) return
        val contacts = blipContacts.value.toMutableList()
        val index = contacts.indexOfFirst { it.id == contactId }
        if (index == -1) return

        val contact = contacts[index]
        val currentTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val userMsg = ChatMessage(
            sender = "user",
            text = "",
            time = currentTime,
            voiceUri = voiceUri,
            voiceDurationSec = durationSec.coerceAtLeast(1)
        )
        val updatedContact = contact.copy(
            msg = "🎤 ভয়েস মেসেজ (${durationSec}s)",
            time = "এইমাত্র",
            history = contact.history + userMsg
        )
        contacts[index] = updatedContact
        blipContacts.value = contacts
        activeChatContact.value = updatedContact

        viewModelScope.launch {
            isChatContactTyping.value = true
            delay(850)
            isChatContactTyping.value = false

            val replyTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
            val botMsg = ChatMessage(
                sender = "bot",
                text = "ভয়েস মেসেজটি শুনেছি, একটু পর উত্তর দিচ্ছি!",
                time = replyTime
            )
            val currentContacts = blipContacts.value.toMutableList()
            val cIdx = currentContacts.indexOfFirst { it.id == contactId }
            if (cIdx != -1) {
                val c = currentContacts[cIdx]
                val fresh = c.copy(msg = botMsg.text, time = "এইমাত্র", history = c.history + botMsg)
                currentContacts[cIdx] = fresh
                blipContacts.value = currentContacts
                if (activeChatContact.value?.id == contactId) {
                    activeChatContact.value = fresh
                }
            }
        }
    }

    private var lastAuraBitmap: Bitmap? = null
    private var lastAuraAudioName: String? = null
    private var lastAuraAttachmentType: String? = null

    fun retryLastAuraPrompt() {
        val prompt = lastAuraPrompt ?: return
        if (isAuraGenerating.value) return
        sendAuraMessage(
            query = prompt,
            imageBitmap = lastAuraBitmap,
            audioName = lastAuraAudioName,
            attachmentType = lastAuraAttachmentType,
            appendUserBubble = false
        )
    }

    fun retrySingleAuraModel(messageId: String) {
        val target = auraMessages.value.find { it.id == messageId } ?: return
        val prompt = target.promptForRetry ?: lastAuraPrompt ?: return
        if (isAuraGenerating.value) return

        viewModelScope.launch {
            auraMessages.update { list ->
                list.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(text = "", isStreaming = true, errorMessage = null)
                    } else msg
                }
            }
            try {
                val chat = getOrCreateAuraChat("gemini-3.5-flash-lite")
                val accumulatedText = StringBuilder()
                val promptContent = if (lastAuraBitmap != null) {
                    content {
                        image(lastAuraBitmap!!)
                        text(prompt)
                    }
                } else {
                    content {
                        text(prompt)
                    }
                }

                withTimeout(45_000L) {
                    chat.sendMessageStream(promptContent).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            val snapshot = accumulatedText.toString()
                            auraMessages.update { list ->
                                list.map { msg ->
                                    if (msg.id == messageId) {
                                        msg.copy(text = snapshot, isStreaming = true)
                                    } else msg
                                }
                            }
                        }
                    }
                }
                val finalText = accumulatedText.toString()
                auraMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == messageId) {
                            msg.copy(
                                isStreaming = false,
                                errorMessage = if (finalText.isBlank()) "কোনো উত্তর পাওয়া যায়নি।" else null
                            )
                        } else msg
                    }
                }
            } catch (e: Exception) {
                auraMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == messageId) {
                            msg.copy(isStreaming = false, errorMessage = e.localizedMessage ?: "ত্রুটি হয়েছে")
                        } else msg
                    }
                }
            }
        }
    }

    fun sendAuraMessage(
        query: String,
        imageBitmap: Bitmap? = null,
        audioName: String? = null,
        attachmentType: String? = null,
        appendUserBubble: Boolean = true
    ) {
        val trimmedQuery = query.trim()
        if ((trimmedQuery.isBlank() && imageBitmap == null && audioName == null) || isAuraGenerating.value) return
        lastAuraPrompt = trimmedQuery
        lastAuraBitmap = imageBitmap
        lastAuraAudioName = audioName
        lastAuraAttachmentType = attachmentType

        val currentTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
        val isFirstUserPrompt = auraMessages.value.none { it.sender == "user" }

        if (appendUserBubble) {
            val userMsg = AuraMessage(
                sender = "user",
                text = trimmedQuery,
                time = currentTime,
                attachmentType = attachmentType,
                attachmentName = audioName ?: if (imageBitmap != null) "ছবি সংযুক্ত" else null
            )
            auraMessages.update { it + userMsg }
        }

        auraErrorMessage.value = null
        isAuraGenerating.value = true

        val user = activeUser.value
        val basePromptText = when {
            audioName != null && trimmedQuery.isNotBlank() -> "[সংযুক্ত অডিও ফাইল: $audioName]\n$trimmedQuery"
            audioName != null -> "[সংযুক্ত অডিও ফাইল: $audioName]\nএই অডিওটির তথ্য বা বিষয়বস্তু সম্পর্কে সহায়তা করুন।"
            imageBitmap != null && trimmedQuery.isBlank() -> "এই ছবিটি বিশ্লেষণ করুন এবং শিক্ষার্থীদের জন্য প্রয়োজনীয় তথ্য বা সমাধান দিন।"
            else -> trimmedQuery
        }

        val contextualPrompt = if (user != null && isFirstUserPrompt) {
            "[Student context: ${user.polytechnicName}, Department: ${user.departmentName}, Semester: ${user.semester}]\n$basePromptText"
        } else {
            basePromptText
        }

        val replyId = java.util.UUID.randomUUID().toString()
        val auraSlotMsg = AuraMessage(
            id = replyId,
            sender = "aura",
            text = "",
            time = currentTime,
            modelId = "gemini-3.5-flash-lite",
            modelDisplayName = "Aura A17",
            isStreaming = true,
            errorMessage = null,
            promptForRetry = trimmedQuery
        )

        auraMessages.update { it + auraSlotMsg }

        viewModelScope.launch {
            try {
                val chat = getOrCreateAuraChat("gemini-3.5-flash-lite")
                val accumulatedText = StringBuilder()

                val promptContent = if (imageBitmap != null) {
                    content {
                        image(imageBitmap)
                        text(contextualPrompt)
                    }
                } else {
                    content {
                        text(contextualPrompt)
                    }
                }

                withTimeout(45_000L) {
                    chat.sendMessageStream(promptContent).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            val replyTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())
                            val snapshot = accumulatedText.toString()
                            auraMessages.update { list ->
                                list.map { msg ->
                                    if (msg.id == replyId) {
                                        msg.copy(text = snapshot, time = replyTime, isStreaming = true)
                                    } else msg
                                }
                            }
                        }
                    }
                }

                val finalText = accumulatedText.toString()
                auraMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == replyId) {
                            if (finalText.isBlank()) {
                                msg.copy(
                                    isStreaming = false,
                                    errorMessage = "Aura A17 কোনো উত্তর দেয়নি। আবার চেষ্টা করুন।"
                                )
                            } else {
                                msg.copy(isStreaming = false, errorMessage = null)
                            }
                        } else msg
                    }
                }
                saveCurrentSessionToHistoryIfNeeded()
            } catch (e: TimeoutCancellationException) {
                Log.e(AURA_TAG, "Aura A17 timed out", e)
                auraMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == replyId) {
                            msg.copy(
                                isStreaming = false,
                                errorMessage = "সময় শেষ হয়েছে (৪৫ সেকেন্ড)। আবার চেষ্টা করুন।"
                            )
                        } else msg
                    }
                }
                auraErrorMessage.value = "Aura A17 উত্তরের সময় শেষ হয়েছে।"
            } catch (e: Exception) {
                Log.e(AURA_TAG, "Aura A17 generation failed", e)
                val err = e.localizedMessage ?: "নেটওয়ার্ক সমস্যা বা সার্ভার ত্রুটি।"
                auraMessages.update { list ->
                    list.map { msg ->
                        if (msg.id == replyId) {
                            msg.copy(isStreaming = false, errorMessage = "ত্রুটি: $err")
                        } else msg
                    }
                }
                auraErrorMessage.value = "Aura A17: $err"
            } finally {
                isAuraGenerating.value = false
            }
        }
    }

    // Days list for Class Routine (Sat-Thu) & Daily Routine (all 7 days Sat-Fri)
    val daysOfWeek = listOf("শনিবার", "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার")
    val allSevenDays = listOf("শনিবার", "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার")

    // Teachers Routine directory
    val teacherRoutines: List<TeacherRoutineProfile> = BlicoraData.teacherRoutines

    // Daily Routine Tasks State (Room-persisted)
    val allDailyTasks: StateFlow<List<DailyRoutineTask>> = repository.allDailyTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun saveDailyRoutineTask(task: DailyRoutineTask) {
        viewModelScope.launch {
            if (task.id == 0L) {
                repository.insertDailyTask(task)
            } else {
                repository.updateDailyTask(task)
            }
        }
    }

    fun deleteDailyRoutineTask(id: Long) {
        viewModelScope.launch {
            repository.deleteDailyTaskById(id)
        }
    }

    private val _selectedDay = MutableStateFlow(getTodayBanglaDay())
    val selectedDay: StateFlow<String> = _selectedDay.asStateFlow()

    fun selectDay(day: String) {
        _selectedDay.value = day
    }

    // Routine State
    val allRoutines = repository.allRoutineItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentDayRoutines: StateFlow<List<RoutineItem>> = combine(
        allRoutines,
        _selectedDay
    ) { routines, day ->
        routines.filter { it.dayOfWeek.trim() == day.trim() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addRoutineItem(item: RoutineItem) {
        viewModelScope.launch {
            repository.insertRoutine(item)
        }
    }

    fun deleteRoutineItem(id: Long) {
        viewModelScope.launch {
            repository.deleteRoutineById(id)
        }
    }

    // Notes State
    val allNotes = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _notesFilterCategory = MutableStateFlow("সকল")
    val notesFilterCategory: StateFlow<String> = _notesFilterCategory.asStateFlow()

    private val _notesSearchQuery = MutableStateFlow("")
    val notesSearchQuery: StateFlow<String> = _notesSearchQuery.asStateFlow()

    fun setNotesFilterCategory(cat: String) {
        _notesFilterCategory.value = cat
    }

    fun setNotesSearchQuery(query: String) {
        _notesSearchQuery.value = query
    }

    val filteredNotes: StateFlow<List<StudyNote>> = combine(
        allNotes,
        _notesFilterCategory,
        _notesSearchQuery
    ) { notes, filter, query ->
        notes.filter { note ->
            val effectiveSubject = note.subjectName.ifBlank { note.subjectCode }
            val matchesFilter = when (filter) {
                "সকল" -> true
                "Favorite" -> note.isFavorite
                else -> effectiveSubject.equals(filter, ignoreCase = true)
            }
            val matchesQuery = query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true) ||
                note.subjectName.contains(query, ignoreCase = true) ||
                note.subjectCode.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }.sortedWith(compareByDescending<StudyNote> { it.isPinned }.thenByDescending { it.timestamp })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addNote(note: StudyNote) {
        viewModelScope.launch {
            repository.insertNote(note)
        }
    }

    suspend fun saveNoteFromEditor(note: StudyNote, context: Context? = null): Long {
        val id = repository.upsertNote(note)
        if (context != null) {
            syncNotesToVault(context)
        }
        return id
    }

    fun toggleNoteCompleted(note: StudyNote) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isCompleted = !note.isCompleted))
        }
    }

    fun toggleNotePinned(note: StudyNote, context: Context? = null) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
            if (context != null) syncNotesToVault(context)
        }
    }

    fun toggleNoteFavorite(note: StudyNote, context: Context? = null) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite))
            if (context != null) syncNotesToVault(context)
        }
    }

    fun deleteNote(id: Long, context: Context? = null) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
            if (context != null) syncNotesToVault(context)
        }
    }

    fun syncNotesToVault(context: Context) {
        val appCtx = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val snapshot = repository.getAllNotesSnapshot()
            NoteVaultManager.saveAllNotes(appCtx, snapshot)
        }
    }

    fun restoreNotesFromVaultIfNeeded(context: Context) {
        val appCtx = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val currentDbNotes = repository.getAllNotesSnapshot()
            val vaultNotes = NoteVaultManager.readNotes(appCtx)
            if (currentDbNotes.isEmpty() && vaultNotes.isNotEmpty()) {
                repository.insertAllNotes(vaultNotes)
            } else if (currentDbNotes.isNotEmpty()) {
                NoteVaultManager.saveAllNotes(appCtx, currentDbNotes)
            }
        }
    }

    fun syncRoutineNotifications(context: Context) {
        val appCtx = context.applicationContext
        val tasks = allDailyTasks.value
        val routines = allRoutines.value
        viewModelScope.launch(Dispatchers.Default) {
            RoutineNotificationScheduler.scheduleAll(appCtx, tasks, routines)
        }
    }

    // Semester Records & CGPA State
    val savedSemesterRecords = repository.allSemesterRecords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedProbidhan = MutableStateFlow(BtebProbidhan.PROBIDHAN_2022)
    val selectedProbidhan: StateFlow<BtebProbidhan> = _selectedProbidhan.asStateFlow()

    fun setProbidhan(probidhan: BtebProbidhan) {
        _selectedProbidhan.value = probidhan
    }

    private val _semesterGpaInputs = MutableStateFlow<Map<Int, Double>>(
        (1..8).associateWith { 0.0 }
    )
    val semesterGpaInputs: StateFlow<Map<Int, Double>> = _semesterGpaInputs.asStateFlow()

    fun updateSemesterGpa(semester: Int, gpa: Double) {
        val current = _semesterGpaInputs.value.toMutableMap()
        current[semester] = gpa.coerceIn(0.0, 4.00)
        _semesterGpaInputs.value = current
    }

    fun saveSemesterGpaToDb(semester: Int, gpa: Double) {
        viewModelScope.launch {
            repository.saveSemesterRecord(SemesterRecord(semesterNumber = semester, gpa = gpa))
        }
    }

    fun calculateCumulativeCgpa(): Double {
        val inputs = _semesterGpaInputs.value
        val weights = _selectedProbidhan.value.weightages
        var totalWeightedGpa = 0.0
        var totalActiveWeight = 0.0

        for (i in 1..8) {
            val gpa = inputs[i] ?: 0.0
            val weight = weights.getOrElse(i - 1) { 0.125 }
            if (gpa > 0.0) {
                totalWeightedGpa += (gpa * weight)
                totalActiveWeight += weight
            }
        }

        return if (totalActiveWeight > 0.0) {
            totalWeightedGpa / totalActiveWeight
        } else {
            0.0
        }
    }

    // SGPA Calculator inputs
    private val _sgpaSubjectInputs = MutableStateFlow<List<SubjectGradeInput>>(
        listOf(
            SubjectGradeInput(subjectName = "প্রোগ্রামিং এসেনশিয়ালস", subjectCode = "66611", credit = 4.0, grade = BtebGrade.A_PLUS),
            SubjectGradeInput(subjectName = "ম্যাথমেটিক্স-১", subjectCode = "65911", credit = 4.0, grade = BtebGrade.A),
            SubjectGradeInput(subjectName = "ফিজিক্স-১", subjectCode = "65912", credit = 4.0, grade = BtebGrade.A_MINUS),
            SubjectGradeInput(subjectName = "ইলেকট্রিক্যাল ইঞ্জিনিয়ারিং", subjectCode = "66712", credit = 4.0, grade = BtebGrade.A_PLUS),
            SubjectGradeInput(subjectName = "ইংলিশ", subjectCode = "65712", credit = 2.0, grade = BtebGrade.A)
        )
    )
    val sgpaSubjectInputs: StateFlow<List<SubjectGradeInput>> = _sgpaSubjectInputs.asStateFlow()

    fun addSgpaSubject(subjectName: String = "নতুন বিষয়", credit: Double = 3.0) {
        _sgpaSubjectInputs.value = _sgpaSubjectInputs.value + SubjectGradeInput(
            subjectName = subjectName,
            credit = credit,
            grade = BtebGrade.A_PLUS
        )
    }

    fun updateSgpaSubject(id: String, credit: Double, grade: BtebGrade) {
        _sgpaSubjectInputs.value = _sgpaSubjectInputs.value.map {
            if (it.id == id) it.copy(credit = credit, grade = grade) else it
        }
    }

    fun removeSgpaSubject(id: String) {
        if (_sgpaSubjectInputs.value.size > 1) {
            _sgpaSubjectInputs.value = _sgpaSubjectInputs.value.filter { it.id != id }
        }
    }

    fun loadSubjectsFromSyllabus(subjects: List<Subject>) {
        _sgpaSubjectInputs.value = subjects.map {
            SubjectGradeInput(
                subjectName = it.nameBn,
                subjectCode = it.code,
                credit = it.credit,
                grade = BtebGrade.A_PLUS
            )
        }
    }

    fun calculateSgpa(): Pair<Double, Double> {
        val list = _sgpaSubjectInputs.value
        val totalCredits = list.sumOf { it.credit }
        val totalGradePoints = list.sumOf { it.credit * it.grade.point }
        val sgpa = if (totalCredits > 0) totalGradePoints / totalCredits else 0.0
        return Pair(sgpa, totalCredits)
    }

    // Syllabus State
    private val _selectedTechId = MutableStateFlow("cmt")
    val selectedTechId: StateFlow<String> = _selectedTechId.asStateFlow()

    private val _selectedSemester = MutableStateFlow(1)
    val selectedSemester: StateFlow<Int> = _selectedSemester.asStateFlow()

    private val _syllabusSearchQuery = MutableStateFlow("")
    val syllabusSearchQuery: StateFlow<String> = _syllabusSearchQuery.asStateFlow()

    fun selectTechnology(techId: String) {
        _selectedTechId.value = techId
    }

    fun selectSemester(sem: Int) {
        _selectedSemester.value = sem
    }

    fun setSyllabusSearchQuery(query: String) {
        _syllabusSearchQuery.value = query
    }

    val currentSemesterSyllabus = combine(
        _selectedTechId,
        _selectedSemester
    ) { techId, sem ->
        val semesters = SyllabusData.getSyllabusForTech(techId)
        semesters.find { it.semesterNumber == sem } ?: semesters.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private fun getTodayBanglaDay(): String {
        val sdf = SimpleDateFormat("EEEE", Locale.ENGLISH)
        return when (sdf.format(Date()).lowercase()) {
            "saturday" -> "শনিবার"
            "sunday" -> "রবিবার"
            "monday" -> "সোমবার"
            "tuesday" -> "মঙ্গলবার"
            "wednesday" -> "বুধবার"
            "thursday" -> "বৃহস্পতিবার"
            else -> "রবিবার"
        }
    }
}

class PolyViewModelFactory(private val repository: PolyRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PolyViewModel::class.java)) {
            return PolyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

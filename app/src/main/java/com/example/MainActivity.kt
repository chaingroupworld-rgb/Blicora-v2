package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppDatabase
import com.example.data.repository.PolyRepository
import com.example.ui.components.BlicoraBottomNav
import com.example.ui.components.BlicoraTopBar
import com.example.ui.components.PlusActionPopup
import com.example.ui.components.ThemeModal
import com.example.ui.screens.AuraScreen
import com.example.ui.screens.AuthContainer
import com.example.ui.screens.BlipScreen
import com.example.ui.screens.BoardScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CgpaScreen
import com.example.ui.screens.ClashScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.DailyRoutineScreen
import com.example.ui.screens.FacebookMenuScreen
import com.example.ui.screens.GroupsScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RippleScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TeacherRoutineScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.LocalBlicoraPalette
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AuthScreenState
import com.example.ui.viewmodel.PolyViewModel
import com.example.ui.viewmodel.PolyViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: PolyViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PolyRepository(database)
        PolyViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDarkTheme) {
                BlicoraMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BlicoraMainApp(viewModel: PolyViewModel) {
    var isSplashVisible by remember { mutableStateOf(true) }
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val authScreenState by viewModel.authScreenState.collectAsStateWithLifecycle()
    val isAuthenticated = activeUser != null && activeUser?.isLoggedIn == true && activeUser?.customVerified == true

    if (isSplashVisible) {
        SplashScreen(
            onSplashFinished = { isSplashVisible = false }
        )
    } else if (!isAuthenticated) {
        val isGoogleFlow by viewModel.isGoogleVerificationFlow.collectAsStateWithLifecycle()
        BackHandler(enabled = authScreenState != AuthScreenState.WELCOME && authScreenState != AuthScreenState.LOGIN) {
            when (authScreenState) {
                AuthScreenState.PHOTO_UPLOAD, AuthScreenState.SIGNUP_STEP_2 -> {
                    if (isGoogleFlow) {
                        viewModel.navigateAuth(AuthScreenState.GOOGLE_VERIFY)
                    } else {
                        viewModel.navigateAuth(AuthScreenState.EMAIL_SIGNUP)
                    }
                }
                AuthScreenState.GOOGLE_VERIFY -> viewModel.navigateAuth(AuthScreenState.WELCOME)
                AuthScreenState.EMAIL_SIGNUP, AuthScreenState.SIGNUP_STEP_1 -> viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN)
                AuthScreenState.EMAIL_LOGIN -> viewModel.navigateAuth(AuthScreenState.WELCOME)
                else -> viewModel.navigateAuth(AuthScreenState.WELCOME)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            AuthContainer(viewModel = viewModel)
        }
    } else {
        BlicoraDashboard(viewModel = viewModel)
    }
}

@Composable
fun BlicoraDashboard(viewModel: PolyViewModel) {
    val palette = LocalBlicoraPalette.current
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val ripplePosts by viewModel.ripplePosts.collectAsStateWithLifecycle()
    val blipContacts by viewModel.blipContacts.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val currentDayRoutines by viewModel.currentDayRoutines.collectAsStateWithLifecycle()
    val semesterGpaInputs by viewModel.semesterGpaInputs.collectAsStateWithLifecycle()
    val activeChatContact by viewModel.activeChatContact.collectAsStateWithLifecycle()
    val activeDetailPost by viewModel.activeDetailPost.collectAsStateWithLifecycle()
    val activeAcademicScreen by viewModel.activeAcademicScreen.collectAsStateWithLifecycle()

    val isProfileScreenOpen by viewModel.isProfileScreenOpen.collectAsStateWithLifecycle()
    val isThemeOpen by viewModel.isThemeModalOpen.collectAsStateWithLifecycle()
    val isPlusPopupOpen by viewModel.isPlusPopupOpen.collectAsStateWithLifecycle()
    val isNotificationsOpen by viewModel.isNotificationsOpen.collectAsStateWithLifecycle()
    val isToolsScreenOpen by viewModel.isToolsScreenOpen.collectAsStateWithLifecycle()
    val isMenuScreenOpen by viewModel.isMenuScreenOpen.collectAsStateWithLifecycle()
    val isNavVisible by viewModel.isNavVisible.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    val unreadBlipCount = remember(blipContacts) {
        blipContacts.sumOf { it.unread }
    }
    val unreadNotificationCount = remember(notifications) {
        notifications.count { it.isUnread }
    }
    val cumulativeCgpa = remember(semesterGpaInputs) {
        viewModel.calculateCumulativeCgpa()
    }

    val allDailyTasks by viewModel.allDailyTasks.collectAsStateWithLifecycle()
    val allRoutines by viewModel.allRoutines.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.restoreNotesFromVaultIfNeeded(context)
    }

    androidx.compose.runtime.LaunchedEffect(allDailyTasks, allRoutines) {
        viewModel.syncRoutineNotifications(context)
    }

    // Global back handling returning cleanly through full-screen stack
    BackHandler(
        enabled = activeAcademicScreen != null ||
            isNotificationsOpen ||
            isToolsScreenOpen ||
            isProfileScreenOpen ||
            isMenuScreenOpen ||
            activeChatContact != null ||
            activeDetailPost != null ||
            currentTab != "ripple"
    ) {
        when {
            activeAcademicScreen != null -> viewModel.closeAcademicScreen()
            isNotificationsOpen -> viewModel.closeNotifications()
            isToolsScreenOpen -> viewModel.closeToolsScreen()
            isProfileScreenOpen -> viewModel.closeProfileScreen()
            isMenuScreenOpen -> viewModel.closeMenuScreen()
            activeChatContact != null -> viewModel.closeChat()
            activeDetailPost != null -> viewModel.closePostDetail()
            currentTab != "ripple" -> viewModel.selectTab("ripple")
        }
    }

    if (activeAcademicScreen != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            when (activeAcademicScreen) {
                "cgpa" -> CgpaScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "calculator" -> CalculatorScreen(
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "converter" -> ConverterScreen(
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "syllabus" -> SyllabusScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "routine" -> RoutineScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "daily_routine" -> DailyRoutineScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "teacher_routine" -> TeacherRoutineScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "groups" -> GroupsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "notes" -> NotesScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
                "clash" -> ClashScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.closeAcademicScreen() }
                )
            }
        }
    } else if (isNotificationsOpen) {
        NotificationsScreen(
            viewModel = viewModel,
            onBack = { viewModel.closeNotifications() }
        )
    } else if (isToolsScreenOpen) {
        ToolsScreen(
            viewModel = viewModel,
            onBack = { viewModel.closeToolsScreen() }
        )
    } else if (isProfileScreenOpen) {
        ProfileScreen(
            user = activeUser,
            rippleCount = ripplePosts.size,
            notesCount = allNotes.size,
            todayClassCount = currentDayRoutines.size,
            cumulativeCgpa = cumulativeCgpa,
            onBack = { viewModel.closeProfileScreen() },
            onUpdateProfile = { name, roll, sem ->
                viewModel.updateActiveUserProfile(name, roll, sem)
            },
            onLogout = {
                viewModel.closeProfileScreen()
                viewModel.closeToolsScreen()
                viewModel.closeMenuScreen()
                viewModel.logout()
            }
        )
    } else if (isMenuScreenOpen) {
        FacebookMenuScreen(
            viewModel = viewModel,
            onBack = { viewModel.closeMenuScreen() },
            onProfileClick = { viewModel.openProfileScreen() }
        )
    } else if (currentTab == "aura") {
        AuraScreen(viewModel = viewModel)
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                val hideMainHeaderForPersonalChat = currentTab == "blip" && activeChatContact != null
                if (!hideMainHeaderForPersonalChat) {
                    BlicoraTopBar(
                        onLogoClick = { viewModel.selectTab("ripple") },
                        onNotificationsClick = { viewModel.openNotifications() },
                        onAccountsClick = { viewModel.openProfileScreen() },
                        onMenuClick = { viewModel.openMenuScreen() },
                        unreadNotificationCount = unreadNotificationCount
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Crossfade(
                        targetState = currentTab,
                        label = "blicora_tab_transition"
                    ) { tab ->
                        when (tab) {
                            "ripple" -> RippleScreen(viewModel = viewModel)
                            "blip" -> BlipScreen(viewModel = viewModel)
                            "board" -> BoardScreen(viewModel = viewModel)
                            else -> RippleScreen(viewModel = viewModel)
                        }
                    }
                }
            }

            if (activeChatContact == null && activeDetailPost == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    BlicoraBottomNav(
                        currentTab = currentTab,
                        unreadBlipCount = unreadBlipCount,
                        isVisible = isNavVisible,
                        onTabSelected = { viewModel.selectTab(it) },
                        onPlusClick = { viewModel.openPlusPopup() }
                    )
                }
            }

            if (isPlusPopupOpen) {
                PlusActionPopup(
                    onDismiss = { viewModel.closePlusPopup() },
                    onCreateRipple = {
                        viewModel.closePlusPopup()
                        viewModel.selectTab("ripple")
                        viewModel.openCreateRippleModal()
                    },
                    onAddNewChatFriend = {
                        viewModel.closePlusPopup()
                        viewModel.selectTab("blip")
                        viewModel.openNewChatDialog()
                    },
                    onCreateGameRoom = {
                        viewModel.closePlusPopup()
                        Toast.makeText(context, "Create Game Room — পরবর্তী আপডেটে যুক্ত হবে", Toast.LENGTH_SHORT).show()
                    },
                    onCreateVoiceGroupCall = {
                        viewModel.closePlusPopup()
                        Toast.makeText(context, "Create Voice Group Call — পরবর্তী আপডেটে যুক্ত হবে", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            if (isThemeOpen) {
                ThemeModal(
                    isDarkTheme = isDarkTheme,
                    onSelectTheme = { viewModel.setDarkTheme(it) },
                    onDismiss = { viewModel.closeThemeModal() }
                )
            }
        }
    }
}

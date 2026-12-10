package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.DepartmentItem
import com.example.data.repository.PolytechnicDirectory
import com.example.data.repository.PolytechnicInstitute
import com.example.ui.theme.AccentAura
import com.example.ui.theme.AccentClash
import com.example.ui.theme.AccentRipple
import com.example.ui.theme.BlicoraCyan
import com.example.ui.theme.BlicoraElectricBlue
import com.example.ui.theme.BlicoraPurple
import com.example.ui.viewmodel.AuthScreenState
import com.example.ui.viewmodel.PolyViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

// Google Web Client ID from user's google-services.json
private const val GOOGLE_WEB_CLIENT_ID = "934548533148-o7mn89sbmgonk747h3eeco4ute7vv9qs.apps.googleusercontent.com"

@Composable
fun AuthContainer(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val authScreenState by viewModel.authScreenState.collectAsStateWithLifecycle()

    when (authScreenState) {
        AuthScreenState.WELCOME, AuthScreenState.LOGIN -> WelcomeScreen(viewModel, modifier)
        AuthScreenState.EMAIL_LOGIN -> EmailLoginScreen(viewModel, modifier)
        AuthScreenState.EMAIL_SIGNUP, AuthScreenState.SIGNUP_STEP_1 -> EmailSignupScreen(viewModel, modifier)
        AuthScreenState.GOOGLE_VERIFY -> GoogleVerificationScreen(viewModel, modifier)
        AuthScreenState.PHOTO_UPLOAD, AuthScreenState.SIGNUP_STEP_2 -> ProfilePhotoUploadScreen(viewModel, modifier)
    }
}

// ======================================================================
// 1. WELCOME SCREEN (Matches custom uploaded banner with White Background)
// ======================================================================
@Composable
fun WelcomeScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSigningInGoogle by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showGoogleAccountPickerFallback by remember { mutableStateOf(false) }

    // Google Sign-In Client & Launcher
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(GOOGLE_WEB_CLIENT_ID)
            .requestEmail()
            .requestProfile()
            .build()
    }
    val googleSignInClient = remember(context) { GoogleSignIn.getClient(context, gso) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isSigningInGoogle = false
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val email = account.email ?: ""
            val displayName = account.displayName ?: ""
            val photoUrl = account.photoUrl?.toString() ?: ""
            if (email.isNotBlank()) {
                viewModel.handleGoogleAccountResult(
                    email = email,
                    displayName = displayName,
                    photoUrl = photoUrl,
                    onDirectSuccess = {
                        Toast.makeText(context, "স্বাগতম, $displayName!", Toast.LENGTH_SHORT).show()
                    },
                    onNeedVerification = {
                        Toast.makeText(context, "আপনার পলিটেকনিক তথ্য যাচাই করুন", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        } catch (e: Exception) {
            // When running in emulators without Play Store credentials or user cancelled
            errorMessage = "গুগল সাইন-ইন সম্পন্ন করা যায়নি: ${e.localizedMessage ?: "User cancelled"}"
            showGoogleAccountPickerFallback = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // App Emblem
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6B21A8), Color(0xFF3B82F6))))
                    .border(1.5.dp, Color(0xFFE9D5FF), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.blicora_logo),
                    contentDescription = "Blicora Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Brand Title
            Text(
                text = "Blicora",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = Color(0xFF1E1B4B)
                )
            )

            Text(
                text = "পলিটেকনিক স্টুডেন্ট সহায়িকা অ্যাপ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Golden Welcome Headline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFAF5FF), Color(0xFFF3E8FF), Color(0xFFFAF5FF))
                        )
                    )
                    .border(1.dp, Color(0xFFE9D5FF), RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "স্বাগতম",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 34.sp,
                            color = Color(0xFFB45309) // Warm Gold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "পলিটেকনিক স্টুডেন্টদের নির্ভরযোগ্য ডিজিটাল সহায়িকা Blicora অ্যাপে আপনাকে স্বাগতম!",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Color(0xFF4C1D95),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4 Custom Feature Cards (from uploaded graphic, drawn purely in Compose)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeaturePill(
                    icon = Icons.Default.MenuBook,
                    title = "সিলেবাস ও নোটস",
                    gradient = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)),
                    modifier = Modifier.weight(1f)
                )
                FeaturePill(
                    icon = Icons.Default.Forum,
                    title = "Friend Meeting",
                    gradient = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4)),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeaturePill(
                    icon = Icons.Default.Calculate,
                    title = "CGPA Calculator",
                    gradient = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB)),
                    modifier = Modifier.weight(1f)
                )
                FeaturePill(
                    icon = Icons.Default.AutoAwesome,
                    title = "নিজস্ব AI",
                    gradient = listOf(Color(0xFF9333EA), Color(0xFFEC4899)),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Actions & Buttons Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Google Sign-In Button
            Surface(
                onClick = {
                    showGoogleAccountPickerFallback = true
                },
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.2.dp, Color(0xFFD1D5DB)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("continue_with_google_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isSigningInGoogle) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF4285F4)
                        )
                    } else {
                        GoogleLogoIcon(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F2937),
                                fontSize = 16.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Continue with Email Button
            Button(
                onClick = {
                    viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4F46E5),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("continue_with_email_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continue with Email",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Demo Student Login Option
            TextButton(
                onClick = {
                    viewModel.loginAsDemoStudent { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.testTag("quick_demo_login_button")
            ) {
                Text(
                    text = "⚡ ডেমো একাউন্ট দিয়ে এক ক্লিকে প্রবেশ করুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED),
                        fontSize = 13.sp
                    )
                )
            }

            // Bottom Slogan (from uploaded graphic)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "শিক্ষা ও ক্যারিয়ার গঠনে আপনার বিশ্বস্ত সঙ্গী",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Direct Google Account Entry Dialog for Emulator / Environments without Play Services
    if (showGoogleAccountPickerFallback) {
        var isCustomEmailMode by remember { mutableStateOf(false) }
        var customEmail by remember { mutableStateOf("") }
        var customName by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showGoogleAccountPickerFallback = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoogleLogoIcon(modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "গুগল অ্যাকাউন্ট নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937)
                        )
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Blicora অ্যাপে চালিয়ে যেতে আপনার অ্যাকাউন্ট নির্বাচন করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4B5563))
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Account: Chain Group (chaingroupworld@gmail.com)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.2.dp, Color(0xFF86EFAC)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showGoogleAccountPickerFallback = false
                                viewModel.handleGoogleAccountResult(
                                    email = "chaingroupworld@gmail.com",
                                    displayName = "Chain Group",
                                    photoUrl = "",
                                    onDirectSuccess = {
                                        Toast.makeText(context, "স্বাগতম, Chain Group!", Toast.LENGTH_SHORT).show()
                                    },
                                    onNeedVerification = {
                                        Toast.makeText(context, "আপনার পলিটেকনিক তথ্য পূরণ করুন", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4285F4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "C",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chain Group",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1F2937)
                                    )
                                )
                                Text(
                                    text = "chaingroupworld@gmail.com",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF4B5563))
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!isCustomEmailMode) {
                        OutlinedButton(
                            onClick = { isCustomEmailMode = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+ অন্য গুগল ইমেইল লিখুন")
                        }
                    } else {
                        OutlinedTextField(
                            value = customEmail,
                            onValueChange = { customEmail = it },
                            label = { Text("গুগল ইমেইল *") },
                            placeholder = { Text("your.email@gmail.com") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("আপনার নাম *") },
                            placeholder = { Text("উদা: তানভীর আহমেদ") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (customEmail.isNotBlank()) {
                                    showGoogleAccountPickerFallback = false
                                    viewModel.handleGoogleAccountResult(
                                        email = customEmail.trim(),
                                        displayName = customName.trim().ifBlank { "পলিটেকনিক স্টুডেন্ট" },
                                        photoUrl = "",
                                        onDirectSuccess = {
                                            Toast.makeText(context, "স্বাগতম!", Toast.LENGTH_SHORT).show()
                                        },
                                        onNeedVerification = {
                                            Toast.makeText(context, "আপনার পলিটেকনিক তথ্য পূরণ করুন", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("এই অ্যাকাউন্ট দিয়ে প্রবেশ করুন")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Device Play Services Button
                    TextButton(
                        onClick = {
                            showGoogleAccountPickerFallback = false
                            try {
                                googleSignInLauncher.launch(googleSignInClient.signInIntent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "গুগল প্লে সার্ভিস এরর: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ডিভাইসের গুগল প্লে সার্ভিস পপআপ খুলুন",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6B7280))
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showGoogleAccountPickerFallback = false }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }
}

// ======================================================================
// 2. EMAIL LOGIN SCREEN (Email & Password, Demo a@a.a / AA, New Account link)
// ======================================================================
@Composable
fun EmailLoginScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val focusRequesterPass = remember { FocusRequester() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Back Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateAuth(AuthScreenState.WELCOME) },
                modifier = Modifier.testTag("login_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF1F2937)
                )
            }
            Text(
                text = "ইমেইল লগইন",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Header
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEEF2FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Email,
                contentDescription = null,
                tint = Color(0xFF4F46E5),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "অ্যাকাউন্টে প্রবেশ করুন",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        )

        Text(
            text = "আপনার রেজিস্টার্ড ইমেইল এবং পাসওয়ার্ড প্রদান করুন",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF6B7280)
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Demo Credentials Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    email = "a@a.a"
                    password = "AA"
                }
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ডেমো লগইন: ইমেইল: a@a.a | পাসওয়ার্ড: AA",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    )
                    Text(
                        text = "স্বয়ংক্রিয়ভাবে ফর্ম পূরণ করতে এখানে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            color = Color(0xFF166534)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = { Text("ইমেইল ঠিকানা") },
            placeholder = { Text("example@gmail.com বা a@a.a") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF4F46E5))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesterPass.requestFocus() }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_login_field")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = { Text("পাসওয়ার্ড") },
            placeholder = { Text("পাসওয়ার্ড লিখুন") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF4F46E5))
            },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequesterPass)
                .testTag("email_password_field")
        )

        AnimatedVisibility(visible = errorMessage != null) {
            Column {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Login Button
        Button(
            onClick = {
                focusManager.clearFocus()
                isLoading = true
                errorMessage = null
                viewModel.loginWithEmail(email, password) { success, msg ->
                    isLoading = false
                    if (!success) {
                        errorMessage = msg
                    } else {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("login_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "লগইন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Create New Account Text Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "কোনো অ্যাকাউন্ট নেই? ",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF6B7280))
            )
            Text(
                text = "নতুন অ্যাকাউন্ট খুলুন",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF4F46E5),
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .clickable {
                        viewModel.navigateAuth(AuthScreenState.EMAIL_SIGNUP)
                    }
                    .testTag("create_new_account_link")
            )
        }
    }
}

// ======================================================================
// 3. EMAIL SIGNUP SCREEN (Step 1: Complete details & Password criteria)
// ======================================================================
@Composable
fun EmailSignupScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(viewModel.signupFullName.value) }
    var email by remember { mutableStateOf(viewModel.signupEmail.value) }
    var mobile by remember { mutableStateOf(viewModel.signupMobile.value) }
    var classRoll by remember { mutableStateOf(viewModel.signupClassRoll.value) }
    var password by remember { mutableStateOf(viewModel.signupPassword.value) }
    var confirmPassword by remember { mutableStateOf(viewModel.signupConfirmPassword.value) }
    var showPassword by remember { mutableStateOf(false) }

    val selectedPolytechnic by viewModel.signupSelectedPolytechnic.collectAsStateWithLifecycle()
    val selectedDepartment by viewModel.signupSelectedDepartment.collectAsStateWithLifecycle()
    val selectedSemester by viewModel.signupSelectedSemester.collectAsStateWithLifecycle()

    var showPolytechnicDialog by remember { mutableStateOf(false) }
    var showDepartmentDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val passCriteria = remember(password) {
        viewModel.checkPasswordCriteria(password)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top Back Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF1F2937)
                )
            }
            Text(
                text = "নতুন অ্যাকাউন্ট তৈরি (ধাপ ১/২)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Full Name
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("শিক্ষার্থীর পূর্ণ নাম *") },
            placeholder = { Text("উদা: মোহাম্মদ তানভীর") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF4F46E5)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_fullname_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("ইমেইল ঠিকানা *") },
            placeholder = { Text("tanvir@gmail.com") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF4F46E5)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_email_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mobile Number
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it },
            label = { Text("মোবাইল নম্বর *") },
            placeholder = { Text("01XXXXXXXXX") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF4F46E5)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_mobile_field")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Polytechnic Selection Card (Popup selection required)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.dp, if (selectedPolytechnic != null) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPolytechnicDialog = true }
                .testTag("signup_polytechnic_selector")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = if (selectedPolytechnic != null) Color(0xFF4F46E5) else Color(0xFF9CA3AF)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পলিটেকনিক ইনস্টিটিউট *",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6B7280))
                    )
                    Text(
                        text = selectedPolytechnic?.nameBn ?: "পলিটেকনিক নির্বাচন করতে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedPolytechnic != null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedPolytechnic != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                        )
                    )
                }
                Text(
                    text = if (selectedPolytechnic != null) "পরিবর্তন" else "বাছুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Department Selection Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.dp, if (selectedDepartment != null) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDepartmentDialog = true }
                .testTag("signup_department_selector")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = if (selectedDepartment != null) Color(0xFF4F46E5) else Color(0xFF9CA3AF)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ডিপার্টমেন্ট / টেকনোলজি *",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6B7280))
                    )
                    Text(
                        text = selectedDepartment?.nameBn ?: "ডিপার্টমেন্ট নির্বাচন করতে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedDepartment != null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedDepartment != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                        )
                    )
                }
                Text(
                    text = if (selectedDepartment != null) "পরিবর্তন" else "বাছুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Semester Chips
        Text(
            text = "বর্তমান সেমিস্টার *",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        val semesterBangla = listOf("১ম", "২য়", "৩য়", "৪র্থ", "৫ম", "৬ষ্ঠ", "৭ম", "৮ম")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(8) { idx ->
                val semNumber = idx + 1
                val isSelected = selectedSemester == semNumber
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSignupSelectedSemester(semNumber) },
                    label = { Text("${semesterBangla[idx]} সেমিস্টার") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF4F46E5),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Class Roll
        OutlinedTextField(
            value = classRoll,
            onValueChange = { classRoll = it },
            label = { Text("ক্লাস রোল নম্বর *") },
            placeholder = { Text("উদা: 642018") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_class_roll_field")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Password with conditions: Capital, Small, Number, Special Character
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = { Text("পাসওয়ার্ড *") },
            placeholder = { Text("গোপন পাসওয়ার্ড") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF4F46E5)) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_password_field")
        )

        // Password Conditions Badge Chips
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF9FAFB))
                .padding(10.dp)
        ) {
            Text(
                text = "পাসওয়ার্ডের প্রয়োজনীয় শর্তসমূহ:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF4B5563))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConditionTag("বড় হাত (A-Z)", passCriteria.hasCapital)
                ConditionTag("ছোট হাত (a-z)", passCriteria.hasSmall)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConditionTag("সংখ্যা (0-9)", passCriteria.hasDigit)
                ConditionTag("স্পেশাল (!@#$)", passCriteria.hasSpecial)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = null
            },
            label = { Text("কনফার্ম পাসওয়ার্ড *") },
            placeholder = { Text("পাসওয়ার্ড পুনরায় লিখুন") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF4F46E5)) },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password_field")
        )

        AnimatedVisibility(visible = errorMessage != null) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Continue Button to Step 2 (Photo Upload)
        Button(
            onClick = {
                errorMessage = null
                viewModel.prepareEmailSignup(
                    fullName = fullName,
                    email = email,
                    mobile = mobile,
                    classRoll = classRoll,
                    pass = password,
                    confirmPass = confirmPassword
                ) { ok, msg ->
                    if (!ok) {
                        errorMessage = msg
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("signup_step1_continue_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "পরবর্তী ধাপ (প্রোফাইল ছবি)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Polytechnic Selection Popup Dialog
    if (showPolytechnicDialog) {
        PolytechnicPickerDialog(
            onSelect = { institute ->
                viewModel.setSignupSelectedPolytechnic(institute)
                showPolytechnicDialog = false
            },
            onDismiss = { showPolytechnicDialog = false }
        )
    }

    // Department Selection Popup Dialog
    if (showDepartmentDialog) {
        DepartmentPickerDialog(
            onSelect = { dept ->
                viewModel.setSignupSelectedDepartment(dept)
                showDepartmentDialog = false
            },
            onDismiss = { showDepartmentDialog = false }
        )
    }
}

// ======================================================================
// 4. GOOGLE VERIFICATION SCREEN (For customVerified == false Google Users)
// ======================================================================
@Composable
fun GoogleVerificationScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val pendingGoogleUser by viewModel.pendingGoogleUser.collectAsStateWithLifecycle()
    var fullName by remember { mutableStateOf(viewModel.signupFullName.value) }
    var mobile by remember { mutableStateOf(viewModel.signupMobile.value) }
    var classRoll by remember { mutableStateOf(viewModel.signupClassRoll.value) }

    val selectedPolytechnic by viewModel.signupSelectedPolytechnic.collectAsStateWithLifecycle()
    val selectedDepartment by viewModel.signupSelectedDepartment.collectAsStateWithLifecycle()
    val selectedSemester by viewModel.signupSelectedSemester.collectAsStateWithLifecycle()

    var showPolytechnicDialog by remember { mutableStateOf(false) }
    var showDepartmentDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateAuth(AuthScreenState.WELCOME) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "পলিটেকনিক প্রোফাইল ভেরিফিকেশন",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Google Verified Banner
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoogleLogoIcon(modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "গুগল অ্যাকাউন্ট সংযুক্ত হয়েছে",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E40AF)
                        )
                    )
                    Text(
                        text = pendingGoogleUser?.email ?: viewModel.signupEmail.value,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF3B82F6))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Full Name (pre-filled from Google)
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("পূর্ণ নাম *") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF4F46E5)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("google_verify_fullname_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mobile Number
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it },
            label = { Text("মোবাইল নম্বর *") },
            placeholder = { Text("01XXXXXXXXX") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF4F46E5)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("google_verify_mobile_field")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Polytechnic Popup Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.dp, if (selectedPolytechnic != null) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPolytechnicDialog = true }
                .testTag("google_verify_polytechnic_selector")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = if (selectedPolytechnic != null) Color(0xFF4F46E5) else Color(0xFF9CA3AF)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পলিটেকনিক ইনস্টিটিউট *",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6B7280))
                    )
                    Text(
                        text = selectedPolytechnic?.nameBn ?: "পলিটেকনিক নির্বাচন করতে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedPolytechnic != null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedPolytechnic != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                        )
                    )
                }
                Text(
                    text = if (selectedPolytechnic != null) "পরিবর্তন" else "বাছুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Department Popup Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.dp, if (selectedDepartment != null) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDepartmentDialog = true }
                .testTag("google_verify_department_selector")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = if (selectedDepartment != null) Color(0xFF4F46E5) else Color(0xFF9CA3AF)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ডিপার্টমেন্ট / টেকনোলজি *",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6B7280))
                    )
                    Text(
                        text = selectedDepartment?.nameBn ?: "ডিপার্টমেন্ট নির্বাচন করতে ট্যাপ করুন",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedDepartment != null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedDepartment != null) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                        )
                    )
                }
                Text(
                    text = if (selectedDepartment != null) "পরিবর্তন" else "বাছুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4F46E5)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Semester Chips
        Text(
            text = "বর্তমান সেমিস্টার *",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        val semesterBangla = listOf("১ম", "২য়", "৩য়", "৪র্থ", "৫ম", "৬ষ্ঠ", "৭ম", "৮ম")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(8) { idx ->
                val semNumber = idx + 1
                val isSelected = selectedSemester == semNumber
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSignupSelectedSemester(semNumber) },
                    label = { Text("${semesterBangla[idx]} সেমিস্টার") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF4F46E5),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Class Roll
        OutlinedTextField(
            value = classRoll,
            onValueChange = { classRoll = it },
            label = { Text("ক্লাস রোল নম্বর *") },
            placeholder = { Text("উদা: 642018") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("google_verify_class_roll_field")
        )

        AnimatedVisibility(visible = errorMessage != null) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                errorMessage = null
                viewModel.prepareGoogleVerification(
                    fullName = fullName,
                    mobile = mobile,
                    classRoll = classRoll
                ) { ok, msg ->
                    if (!ok) {
                        errorMessage = msg
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("google_verify_continue_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "পরবর্তী ধাপ (প্রোফাইল ছবি)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showPolytechnicDialog) {
        PolytechnicPickerDialog(
            onSelect = { institute ->
                viewModel.setSignupSelectedPolytechnic(institute)
                showPolytechnicDialog = false
            },
            onDismiss = { showPolytechnicDialog = false }
        )
    }

    if (showDepartmentDialog) {
        DepartmentPickerDialog(
            onSelect = { dept ->
                viewModel.setSignupSelectedDepartment(dept)
                showDepartmentDialog = false
            },
            onDismiss = { showDepartmentDialog = false }
        )
    }
}

// ======================================================================
// 5. PROFILE PHOTO UPLOAD SCREEN (Step 2: Camera / Gallery -> Signup -> Home)
// ======================================================================
@Composable
fun ProfilePhotoUploadScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var avatarUriString by remember { mutableStateOf(viewModel.signupAvatarUri.value) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Camera Launcher - Takes picture directly without saving to user's gallery
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            val savedPath = saveBitmapToLocalPrivateFile(context, bitmap)
            avatarUriString = savedPath
        }
    }

    // Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            capturedBitmap = null
            avatarUriString = uri.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (viewModel.isGoogleVerificationFlow.value) {
                        viewModel.navigateAuth(AuthScreenState.GOOGLE_VERIFY)
                    } else {
                        viewModel.navigateAuth(AuthScreenState.EMAIL_SIGNUP)
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "প্রোফাইল ছবি আপলোড (ধাপ ২/২)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "আপনার প্রোফাইল ছবি যুক্ত করুন",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            )

            Text(
                text = "ক্যাম্পাস ও বন্ধুদের মাঝে পরিচিতির জন্য আপনার সুন্দর একটি ছবি নির্বাচন করুন",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF6B7280)),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Profile Avatar Display Box
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEF2FF))
                    .border(3.dp, Color(0xFF4F46E5), CircleShape)
                    .shadow(4.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (avatarUriString.isNotBlank()) {
                    AsyncImage(
                        model = avatarUriString,
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(70.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Camera & Gallery Upload Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { cameraLauncher.launch(null) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF4F46E5)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("avatar_camera_button")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ক্যামেরা", color = Color(0xFF4F46E5), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF4F46E5)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("avatar_gallery_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("গ্যালারি", color = Color(0xFF4F46E5), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Offline Privacy Notice
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "🔒 ছবি আপনার ডিভাইসে সম্পূর্ণ অফলাইনে সংরক্ষিত থাকবে, ক্লাউডে আপলোড হবে না।",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            color = Color(0xFF4B5563)
                        )
                    )
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Final Signup Button -> Direct to Home!
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    viewModel.completeSignupWithPhoto(avatarUriString) { success, msg ->
                        isLoading = false
                        if (!success) {
                            errorMessage = msg
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("signup_final_submit_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "Signup সম্পন্ন করুন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ======================================================================
// HELPER COMPOSABLES & DIALOGS
// ======================================================================

@Composable
private fun FeaturePill(
    icon: ImageVector,
    title: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF1F2937)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ConditionTag(label: String, isMet: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 1.dp)
    ) {
        Icon(
            imageVector = if (isMet) Icons.Default.CheckCircle else Icons.Default.Clear,
            contentDescription = null,
            tint = if (isMet) Color(0xFF16A34A) else Color(0xFF9CA3AF),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isMet) FontWeight.Bold else FontWeight.Normal,
                color = if (isMet) Color(0xFF15803D) else Color(0xFF6B7280)
            )
        )
    }
}

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    // Vector Google 4-Color 'G' drawn directly with Canvas (Zero PNG / APK bloat)
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2f, height / 2f)
        val radius = width * 0.42f
        val strokeWidth = width * 0.18f

        // Red (Top arc)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 180f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(strokeWidth, cap = StrokeCap.Butt)
        )

        // Yellow (Left arc)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 120f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(strokeWidth, cap = StrokeCap.Butt)
        )

        // Green (Bottom arc)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 30f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(strokeWidth, cap = StrokeCap.Butt)
        )

        // Blue (Right arc & Horizontal Bar)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(strokeWidth, cap = StrokeCap.Butt)
        )

        // Blue horizontal crossbar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(center.x - strokeWidth * 0.2f, center.y),
            end = Offset(center.x + radius + strokeWidth * 0.45f, center.y),
            strokeWidth = strokeWidth * 0.95f,
            cap = StrokeCap.Square
        )
    }
}

// Dialog for choosing Polytechnic Institute with Search and Tab filtering
@Composable
fun PolytechnicPickerDialog(
    onSelect: (PolytechnicInstitute) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("সরকারি") }

    val allList = remember(selectedType) {
        PolytechnicDirectory.institutes.filter { it.typeBn == selectedType }
    }

    val filteredList = remember(allList, searchQuery) {
        if (searchQuery.isBlank()) allList
        else allList.filter {
            it.nameBn.contains(searchQuery, ignoreCase = true) ||
                it.district.contains(searchQuery, ignoreCase = true) ||
                it.nameEn.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "পলিটেকনিক নির্বাচন করুন",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Type Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == "সরকারি",
                        onClick = { selectedType = "সরকারি" },
                        label = { Text("সরকারি (${PolytechnicDirectory.institutes.count { it.typeBn == "সরকারি" }})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF4F46E5),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedType == "বেসরকারি",
                        onClick = { selectedType = "বেসরকারি" },
                        label = { Text("বেসরকারি") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF4F46E5),
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("নাম বা জেলা দিয়ে খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                ) {
                    items(count = filteredList.size) { idx ->
                        val institute = filteredList[idx]
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelect(institute) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = institute.nameBn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1F2937)
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "জেলা: ${institute.district} • ${institute.typeBn}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6B7280))
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

// Dialog for choosing Department
@Composable
fun DepartmentPickerDialog(
    onSelect: (DepartmentItem) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val categories = PolytechnicDirectory.departmentCategories

    val allDepts = remember {
        categories.flatMap { it.departments }
    }

    val filteredDepts = remember(searchQuery) {
        if (searchQuery.isBlank()) allDepts
        else allDepts.filter {
            it.nameBn.contains(searchQuery, ignoreCase = true) ||
                it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.shortName.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ডিপার্টমেন্ট নির্বাচন করুন",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ডিপার্টমেন্ট খুঁজুন (CST, Civil, ইত্যাদি)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                ) {
                    items(count = filteredDepts.size) { idx ->
                        val dept = filteredDepts[idx]
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelect(dept) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEEF2FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dept.shortName.take(3),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4F46E5),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = dept.nameBn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1F2937)
                                        )
                                    )
                                    Text(
                                        text = dept.nameEn,
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6B7280))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

// Saves camera captured bitmap to a local private app file
private fun saveBitmapToLocalPrivateFile(context: Context, bitmap: Bitmap): String {
    return try {
        val file = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        file.absolutePath
    } catch (e: Exception) {
        ""
    }
}

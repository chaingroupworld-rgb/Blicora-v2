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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.DepartmentItem
import com.example.data.repository.PolytechnicDirectory
import com.example.data.repository.PolytechnicInstitute
import com.example.ui.viewmodel.AuthScreenState
import com.example.ui.viewmodel.PolyViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun AuthContainer(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val authScreenState by viewModel.authScreenState.collectAsStateWithLifecycle()

    when (authScreenState) {
        AuthScreenState.EMAIL_LOGIN, AuthScreenState.WELCOME, AuthScreenState.LOGIN -> EmailLoginScreen(viewModel, modifier)
        AuthScreenState.RESET_PASSWORD -> ResetPasswordScreen(viewModel, modifier)
        AuthScreenState.EMAIL_SIGNUP, AuthScreenState.SIGNUP_STEP_1 -> EmailSignupScreen(viewModel, modifier)
        AuthScreenState.PHOTO_UPLOAD, AuthScreenState.SIGNUP_STEP_2 -> ProfilePhotoUploadScreen(viewModel, modifier)
        else -> EmailLoginScreen(viewModel, modifier)
    }
}

// ======================================================================
// 1. EMAIL LOGIN SCREEN (Direct landing screen when not logged in)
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
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Blicora Logo Emblem
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF6B21A8), Color(0xFF3B82F6))))
                .border(1.5.dp, Color(0xFFE9D5FF), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.blicora_logo),
                contentDescription = "Blicora Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Blicora",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = Color(0xFF1E1B4B)
            )
        )

        Text(
            text = "পলিটেকনিক স্মার্ট ক্যাম্পাস প্ল্যাটফর্ম",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6B7280),
                fontSize = 13.sp
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Demo User Card (one-click fill)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    email = "a@a.a"
                    password = "AA"
                    errorMessage = null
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
                        text = "⚡ ডেমো অ্যাকাউন্ট: ইমেইল a@a.a | পাসওয়ার্ড AA",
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

        Spacer(modifier = Modifier.height(4.dp))

        // Reset Password Link (Above Login Button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    focusManager.clearFocus()
                    errorMessage = null
                    viewModel.navigateAuth(AuthScreenState.RESET_PASSWORD)
                },
                modifier = Modifier.testTag("reset_password_link")
            ) {
                Text(
                    text = "পাসওয়ার্ড ভুলে গেছেন? রিসেট করুন",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFF4F46E5),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                )
            }
        }

        AnimatedVisibility(visible = errorMessage != null) {
            Column {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFDC2626),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Login Button
        Button(
            onClick = {
                focusManager.clearFocus()
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "দয়া করে ইমেইল ও পাসওয়ার্ড প্রদান করুন।"
                    return@Button
                }
                isLoading = true
                errorMessage = null
                viewModel.loginWithEmail(email, password) { success, msg ->
                    isLoading = false
                    if (!success) {
                        errorMessage = "এই ইমেইল বা পাসওয়ার্ড সঠিক নয়। আপনি নতুন ব্যবহারকারী হলে অনুগ্রহ করে নিচে 'নতুন অ্যাকাউন্ট খুলুন'-এ ক্লিক করে সাইনআপ করুন।"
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
                .testTag("login_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "লগইন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Create New Account Prompt (Directly for new users)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.2.dp, Color(0xFFE5E7EB)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    viewModel.navigateAuth(AuthScreenState.EMAIL_SIGNUP)
                }
                .testTag("create_new_account_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "নতুন অ্যাকাউন্ট খুলুন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF4F46E5),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "শিক্ষা ও ক্যারিয়ার গঠনে পলিটেকনিক শিক্ষার্থীদের বিশ্বস্ত ডিজিটাল সঙ্গী",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.5.sp,
                color = Color(0xFF9CA3AF)
            ),
            textAlign = TextAlign.Center
        )
    }
}

// ======================================================================
// 1.5. RESET PASSWORD SCREEN
// ======================================================================
@Composable
fun ResetPasswordScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var boardRoll by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val phoneFocusRequester = remember { FocusRequester() }
    val boardRollFocusRequester = remember { FocusRequester() }

    val isResetEnabled = remember(email, phone, boardRoll) {
        email.isNotBlank() && email.contains("@") && phone.isNotBlank() && boardRoll.isNotBlank()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        // Top Back Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN) },
                modifier = Modifier.testTag("reset_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF1F2937)
                )
            }
            TextButton(
                onClick = { viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN) },
                modifier = Modifier.testTag("reset_return_login_button")
            ) {
                Text(
                    text = "লগইন এ ফিরে যান",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF4F46E5)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title and description
        Text(
            text = "পাসওয়ার্ড রিসেট",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color(0xFF1F2937)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "আপনার অ্যাকাউন্টের বিবরণ দিয়ে পাসওয়ার্ড রিসেট লিংক গ্রহণ করুন",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF6B7280),
                fontSize = 13.sp
            )
        )

        Spacer(modifier = Modifier.height(26.dp))

        // 1st Box: "আপনার ইমেইল দিন"
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("আপনার ইমেইল দিন *") },
            placeholder = { Text("উদা: example@gmail.com") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF4F46E5))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { phoneFocusRequester.requestFocus() }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reset_email_field")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2nd Box: "আপনার অ্যাকাউন্ট এর ফোন নম্বর দিন"
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("আপনার অ্যাকাউন্ট এর ফোন নম্বর দিন *") },
            placeholder = { Text("উদা: 01XXXXXXXXX") },
            leadingIcon = {
                Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF4F46E5))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { boardRollFocusRequester.requestFocus() }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(phoneFocusRequester)
                .testTag("reset_phone_field")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3rd Box: "আপনার bord রোল দিন"
        OutlinedTextField(
            value = boardRoll,
            onValueChange = { boardRoll = it },
            label = { Text("আপনার bord রোল দিন *") },
            placeholder = { Text("উদা: 642018") },
            leadingIcon = {
                Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF4F46E5))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(boardRollFocusRequester)
                .testTag("reset_board_roll_field")
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Reset Password Button (Enabled only after all 3 fields are provided)
        Button(
            onClick = {
                if (isResetEnabled) {
                    focusManager.clearFocus()
                    showSuccessDialog = true
                }
            },
            enabled = isResetEnabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5),
                disabledContainerColor = Color(0xFFE5E7EB),
                disabledContentColor = Color(0xFF9CA3AF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("reset_password_button")
        ) {
            Text(
                text = "রিসেট পাসওয়ার্ড",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isResetEnabled) {
            Text(
                text = "সবগুলো ঘর সঠিকভাবে পূরণ করলে বাটনটি সক্রিয় হবে।",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Success popup dialog with 3s timer & OK button
    if (showSuccessDialog) {
        var countdownSeconds by remember { mutableStateOf(3) }

        LaunchedEffect(Unit) {
            while (countdownSeconds > 0) {
                delay(1000L)
                countdownSeconds -= 1
            }
            showSuccessDialog = false
            viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN)
        }

        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN)
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFECFDF5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(34.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "পাসওয়ার্ড রিসেট লিংক প্রেরিত",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "আমরা আপনার (${email.trim()}) মেইল করেছি। সেইখানে থাকা প্রদত্ত লিংক এ ক্লিক করে আপনার পাসওয়ার্ড আপডেট করে নিন।",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF374151),
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${countdownSeconds} সেকেন্ড পর স্বয়ংক্রিয়ভাবে লগইন পেজে নিয়ে যাওয়া হবে...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF6B7280),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_dialog_ok_button")
                ) {
                    Text(
                        text = "ঠিক আছে (OK)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        )
    }
}

// ======================================================================
// 2. EMAIL SIGNUP SCREEN (Step 1: Complete details & Password criteria)
// ======================================================================
@Composable
fun EmailSignupScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF1F2937)
                )
            }
            TextButton(onClick = { viewModel.navigateAuth(AuthScreenState.EMAIL_LOGIN) }) {
                Text(
                    text = "লগইন এ ফিরে যান",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF4F46E5)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "নতুন অ্যাকাউন্ট তৈরি (ধাপ ১/২)",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        )
        Text(
            text = "আপনার প্রাতিষ্ঠানিক তথ্য ও পাসওয়ার্ড প্রদান করুন",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6B7280))
        )

        Spacer(modifier = Modifier.height(16.dp))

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
// 3. PROFILE PHOTO UPLOAD SCREEN (Step 2: Camera / Gallery -> Signup -> Home)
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
                    viewModel.navigateAuth(AuthScreenState.EMAIL_SIGNUP)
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
                        text = "🔒 ছবি আপনার ডিভাইসে সম্পূর্ণ অফলাইনে সংরক্ষিত থাকবে, কোনো ক্লাউডে আপলোড হবে না।",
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
        val hasPhoto = (capturedBitmap != null) || avatarUriString.isNotBlank()

        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(16.dp))

            if (!hasPhoto) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFEA580C),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "পরবর্তী ধাপে যেতে ক্যামেরা বা গ্যালারি থেকে ছবি নির্বাচন করুন",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFEA580C),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        )
                    )
                }
            }

            Button(
                onClick = {
                    if (!hasPhoto) return@Button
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
                enabled = hasPhoto && !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4F46E5),
                    disabledContainerColor = Color(0xFFE5E7EB),
                    disabledContentColor = Color(0xFF9CA3AF)
                ),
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

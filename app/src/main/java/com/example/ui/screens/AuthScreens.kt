package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.repository.PolytechnicDirectory
import com.example.data.repository.PolytechnicInstitute
import com.example.ui.theme.BlicoraCyan
import com.example.ui.theme.BlicoraElectricBlue
import com.example.ui.theme.BlicoraPurple
import com.example.ui.viewmodel.AuthScreenState
import com.example.ui.viewmodel.PolyViewModel
import kotlinx.coroutines.launch

@Composable
fun AuthContainer(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val authScreenState by viewModel.authScreenState.collectAsStateWithLifecycle()

    when (authScreenState) {
        AuthScreenState.LOGIN -> LoginScreen(viewModel, modifier)
        AuthScreenState.SIGNUP_STEP_1 -> SignupStep1Screen(viewModel, modifier)
        AuthScreenState.SIGNUP_STEP_2 -> SignupStep2Screen(viewModel, modifier)
    }
}

// ==========================================
// 1. LOGIN SCREEN
// ==========================================
@Composable
fun LoginScreen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    var identifier by remember { mutableStateOf("") }
    var sscBoardRoll by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val focusRequesterRoll = remember { FocusRequester() }
    val focusRequesterPass = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Blicora Logo with clean border
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.blicora_logo),
                contentDescription = "Blicora Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Blicora",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        )

        Text(
            text = "পলিটেকনিক স্মার্ট ক্যাম্পাস প্ল্যাটফর্ম",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Login Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "লগইন করুন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "ইমেইল/মোবাইল এবং এসএসসি রোল দিয়ে প্রবেশ করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Email / Mobile
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("ইমেইল অথবা মোবাইল নম্বর") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = BlicoraCyan
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusRequesterRoll.requestFocus() }
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_identifier_field")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // SSC Board Roll
                OutlinedTextField(
                    value = sscBoardRoll,
                    onValueChange = { sscBoardRoll = it },
                    label = { Text("এসএসসি বোর্ড রোল নম্বর") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = BlicoraCyan
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusRequesterPass.requestFocus() }
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequesterRoll)
                        .testTag("login_board_roll_field")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("পাসওয়ার্ড") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = BlicoraCyan
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            errorMessage = null
                            isLoading = true
                            viewModel.login(identifier, sscBoardRoll, password) { success, msg ->
                                isLoading = false
                                if (!success) errorMessage = msg
                            }
                        }
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequesterPass)
                        .testTag("login_password_field")
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        errorMessage = null
                        isLoading = true
                        viewModel.login(identifier, sscBoardRoll, password) { success, msg ->
                            isLoading = false
                            if (!success) {
                                errorMessage = msg
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_submit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "লগইন করুন",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        errorMessage = null
                        isLoading = true
                        viewModel.loginAsDemoStudent { success, msg ->
                            isLoading = false
                            if (!success) errorMessage = msg
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_demo_student_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ডেমো শিক্ষার্থী হিসেবে প্রবেশ করুন",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // [USER REQUIREMENT]: আর লগইন এর নিচে আমার অ্যাকাউন্ট নেই, সাইনআপ করুন আসবে এক লাইনে এ
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.navigateAuth(AuthScreenState.SIGNUP_STEP_1) }
                .padding(vertical = 12.dp)
                .testTag("login_to_signup_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "আমার অ্যাকাউন্ট নেই? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "সাইনআপ করুন",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = BlicoraCyan
                )
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ==========================================
// 2. SIGNUP STEP 1 SCREEN
// ==========================================
@Composable
fun SignupStep1Screen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val selectedType by viewModel.signupPolytechnicType.collectAsStateWithLifecycle()
    val selectedPolytechnic by viewModel.signupSelectedPolytechnic.collectAsStateWithLifecycle()
    val selectedDepartment by viewModel.signupSelectedDepartment.collectAsStateWithLifecycle()
    val selectedSemester by viewModel.signupSelectedSemester.collectAsStateWithLifecycle()

    var showTypeDialog by remember { mutableStateOf(false) }
    var showPolytechnicDialog by remember { mutableStateOf(false) }
    var showDepartmentDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Top Back to Login Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateAuth(AuthScreenState.LOGIN) },
                modifier = Modifier.testTag("step1_back_to_login")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = BlicoraCyan
                )
            }
            TextButton(
                onClick = { viewModel.navigateAuth(AuthScreenState.LOGIN) }
            ) {
                Text(
                    text = "ইতিমধ্যে অ্যাকাউন্ট আছে? লগইন করুন",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BlicoraCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Step Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(BlicoraCyan.copy(alpha = 0.5f), BlicoraPurple.copy(alpha = 0.5f)))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = BlicoraCyan,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "১",
                                color = Color(0xFF070B14),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "নতুন অ্যাকাউন্ট তৈরি (ধাপ ১/২)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "আপনার প্রতিষ্ঠান ও ডিপার্টমেন্ট নির্বাচন করতে সংশ্লিষ্ট বক্সে ট্যাপ করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // [USER REQUIREMENT]: ডিপার্টমেন্ট পলিটেকনিক ইত্যাদি সিলেকশন এ পুরো বক্সের যেকোনো জায়গা ক্লিক করল লিস্ট আসবে পরিবর্তন করুন না এসে ড্রপ ডাউন মেনু আইকন আসবে আর যেইটা সিলেক্ট করেছে সেইটা আসবে
        
        // 1. পলিটেকনিক এর ধরন নির্বাচন করুন
        Text(
            text = "১. আপনার পলিটেকনিক এর ধরন নির্বাচন করুন:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showTypeDialog = true }
                .testTag("select_polytechnic_type_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(BlicoraCyan.copy(alpha = 0.4f), Color.Transparent))
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = BlicoraCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (selectedType != null) "${selectedType} পলিটেকনিক" else "পলিটেকনিকের ধরন নির্বাচন করুন",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedType != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                        )
                        Text(
                            text = if (selectedType != null) "নির্বাচিত ধরন: $selectedType" else "সরকারি অথবা বেসরকারি নির্বাচন করতে ট্যাপ করুন",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown",
                    tint = BlicoraCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. আপনার পলিটেকনিক নির্বাচন করুন
        Text(
            text = "২. আপনার পলিটেকনিক নির্বাচন করুন (${selectedType ?: "ধরন অনুযায়ী"}):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showPolytechnicDialog = true }
                .testTag("select_polytechnic_institute_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(BlicoraElectricBlue.copy(alpha = 0.4f), Color.Transparent))
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = BlicoraElectricBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = selectedPolytechnic?.nameBn ?: "পলিটেকনিক নির্বাচন করুন",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedPolytechnic != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (selectedPolytechnic != null)
                                "${selectedPolytechnic?.district} • ${selectedPolytechnic?.typeBn}"
                            else
                                "১৭৯টি প্রতিষ্ঠানের তালিকা থেকে বাছাই করতে ট্যাপ করুন",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown",
                    tint = BlicoraElectricBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3. ডিপার্টমেন্ট নির্বাচন করুন
        Text(
            text = "৩. ডিপার্টমেন্ট / টেকনোলজি নির্বাচন করুন:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showDepartmentDialog = true }
                .testTag("select_department_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(BlicoraPurple.copy(alpha = 0.4f), Color.Transparent))
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = BlicoraPurple,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = selectedDepartment?.nameBn ?: "টেকনোলজি নির্বাচন করুন",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedDepartment != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedDepartment?.nameEn ?: "সিভিল, ইলেকট্রিক্যাল, মেকানিক্যাল, কম্পিউটার ইত্যাদি",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown",
                    tint = BlicoraPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. সেমিস্টার নির্বাচন করুন
        Text(
            text = "৪. বর্তমান সেমিস্টার নির্বাচন করুন:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..8).toList()) { sem ->
                val isSelected = sem == selectedSemester
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setSignupSelectedSemester(sem) },
                    label = { Text("${sem}ম পর্ব", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("signup_semester_chip_$sem")
                )
            }
        }

        if (validationError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = validationError ?: "",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // "পরবর্তী" (Next) Button
        Button(
            onClick = {
                if (selectedPolytechnic == null) {
                    validationError = "অনুগ্রহ করে আপনার পলিটেকনিক নির্বাচন করুন"
                } else if (selectedDepartment == null) {
                    validationError = "অনুগ্রহ করে আপনার ডিপার্টমেন্ট নির্বাচন করুন"
                } else {
                    validationError = null
                    viewModel.navigateAuth(AuthScreenState.SIGNUP_STEP_2)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("signup_step1_next_button")
        ) {
            Text(
                text = "পরবর্তী",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Popup 1: পলিটেকনিক এর ধরন নির্বাচন (সরকারি ও বেসরকারি)
    if (showTypeDialog) {
        AlertDialog(
            onDismissRequest = { showTypeDialog = false },
            title = {
                Text(
                    text = "পলিটেকনিকের ধরন নির্বাচন করুন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val types = listOf(
                        Pair("সরকারি", "বাংলাদেশ সরকারের কারিগরি শিক্ষা বোর্ডের অধীনে সরকারি প্রতিষ্ঠান"),
                        Pair("বেসরকারি", "বিটিইবি অনুমোদিত স্বনামধন্য বেসরকারি পলিটেকনিক প্রতিষ্ঠান")
                    )

                    types.forEach { (typeBn, desc) ->
                        val isSelected = selectedType == typeBn
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSignupPolytechnicType(typeBn)
                                    showTypeDialog = false
                                }
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) BlicoraCyan else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) BlicoraCyan.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) BlicoraCyan else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = if (isSelected) Color(0xFF070B14) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "$typeBn পলিটেকনিক",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTypeDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Popup 2: পলিটেকনিক নির্বাচন (১৭৯টি প্রতিষ্ঠানের তালিকা + সার্চ)
    if (showPolytechnicDialog) {
        val isGovt = selectedType == "সরকারি"
        val instituteList = remember(isGovt) {
            PolytechnicDirectory.getInstitutesByType(isGovt)
        }
        var instituteSearchQuery by remember { mutableStateOf("") }

        val filteredInstitutes = instituteList.filter { inst ->
            instituteSearchQuery.isBlank() ||
                    inst.nameBn.contains(instituteSearchQuery, ignoreCase = true) ||
                    inst.nameEn.contains(instituteSearchQuery, ignoreCase = true) ||
                    inst.district.contains(instituteSearchQuery, ignoreCase = true)
        }

        AlertDialog(
            onDismissRequest = { showPolytechnicDialog = false },
            title = {
                Column {
                    Text(
                        text = "${selectedType ?: "সকল"} পলিটেকনিক তালিকা",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "মোট প্রতিষ্ঠান: ${filteredInstitutes.size}টি",
                        style = MaterialTheme.typography.bodySmall,
                        color = BlicoraCyan
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                ) {
                    OutlinedTextField(
                        value = instituteSearchQuery,
                        onValueChange = { instituteSearchQuery = it },
                        placeholder = { Text("নাম বা জেলা দিয়ে খুঁজুন...", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = BlicoraCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (instituteSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { instituteSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredInstitutes, key = { it.sl }) { inst ->
                            val isSelected = selectedPolytechnic?.sl == inst.sl
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSignupSelectedPolytechnic(inst)
                                        showPolytechnicDialog = false
                                    },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) BlicoraCyan.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) BlicoraCyan else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${inst.sl}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color(0xFF070B14) else MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = inst.nameBn,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${inst.nameEn} • ${inst.district}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = BlicoraCyan,
                                            modifier = Modifier.size(18.dp)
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
                TextButton(onClick = { showPolytechnicDialog = false }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }

    // Popup 3: ডিপার্টমেন্ট নির্বাচন
    if (showDepartmentDialog) {
        AlertDialog(
            onDismissRequest = { showDepartmentDialog = false },
            title = {
                Text(
                    text = "ডিপার্টমেন্ট / টেকনোলজি নির্বাচন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(PolytechnicDirectory.departmentCategories) { category ->
                        Column {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BlicoraPurple.copy(alpha = 0.2f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = category.categoryNameBn,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BlicoraCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            category.departments.forEach { dept ->
                                val isSelected = selectedDepartment?.nameEn == dept.nameEn
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) BlicoraCyan.copy(alpha = 0.15f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            viewModel.setSignupSelectedDepartment(dept)
                                            showDepartmentDialog = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dept.nameBn,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) BlicoraCyan else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${dept.nameEn} (${dept.shortName})",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = BlicoraCyan,
                                            modifier = Modifier.size(16.dp)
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
                TextButton(onClick = { showDepartmentDialog = false }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }
}

// ==========================================
// 3. SIGNUP STEP 2 SCREEN
// ==========================================
@Composable
fun SignupStep2Screen(
    viewModel: PolyViewModel,
    modifier: Modifier = Modifier
) {
    val selectedPolytechnic by viewModel.signupSelectedPolytechnic.collectAsStateWithLifecycle()
    val selectedDepartment by viewModel.signupSelectedDepartment.collectAsStateWithLifecycle()
    val selectedSemester by viewModel.signupSelectedSemester.collectAsStateWithLifecycle()

    var fullName by remember { mutableStateOf("") }
    var classRoll by remember { mutableStateOf("") }
    var sscBoardRoll by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val focusRequesterClassRoll = remember { FocusRequester() }
    val focusRequesterSscRoll = remember { FocusRequester() }
    val focusRequesterMobile = remember { FocusRequester() }
    val focusRequesterEmail = remember { FocusRequester() }
    val focusRequesterPass = remember { FocusRequester() }
    val focusRequesterConfirmPass = remember { FocusRequester() }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    fun triggerSignup() {
        focusManager.clearFocus()
        errorMessage = null
        isLoading = true
        viewModel.completeSignup(
            fullName = fullName,
            classRoll = classRoll,
            sscBoardRoll = sscBoardRoll,
            mobile = mobile,
            email = email,
            pass = password,
            confirmPass = confirmPassword
        ) { success, msg ->
            isLoading = false
            if (!success) {
                errorMessage = msg
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // [USER REQUIREMENT]: কিন্তু এই from এর উপরেই থাকবে আমার অ্যাকাউন্ট আছে, লগইন করুন লেখা আসবে।
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.navigateAuth(AuthScreenState.LOGIN) }
                .testTag("step2_top_already_have_account_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = BlicoraCyan.copy(alpha = 0.15f)
            ),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(BlicoraCyan.copy(alpha = 0.4f), BlicoraPurple.copy(alpha = 0.3f)))
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = null,
                        tint = BlicoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আমার অ্যাকাউন্ট আছে, লগইন করুন",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BlicoraCyan
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = BlicoraCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Institution Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BlicoraCyan.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${selectedPolytechnic?.typeBn ?: "পলিটেকনিক"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BlicoraCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    TextButton(
                        onClick = { viewModel.navigateAuth(AuthScreenState.SIGNUP_STEP_1) },
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("পরিবর্তন করুন", fontSize = 11.sp, color = BlicoraCyan)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedPolytechnic?.nameBn ?: "",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${selectedDepartment?.nameBn} • ${selectedSemester}ম পর্ব",
                    style = MaterialTheme.typography.bodySmall,
                    color = BlicoraElectricBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "শিক্ষার্থীর ব্যক্তিগত তথ্য ও পাসওয়ার্ড (ধাপ ২/২)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 1. পুরো নাম
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("পুরো নাম (Full Name) *") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = BlicoraCyan
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    focusRequesterClassRoll.requestFocus()
                    coroutineScope.launch { scrollState.animateScrollTo(200) }
                }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_full_name_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. ক্লাস রোল ও ৩. এসএসসি বোর্ড রোল
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = classRoll,
                onValueChange = { classRoll = it },
                label = { Text("ক্লাস রোল *") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusRequesterSscRoll.requestFocus()
                        coroutineScope.launch { scrollState.animateScrollTo(350) }
                    }
                ),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequesterClassRoll)
                    .testTag("signup_class_roll_field")
            )

            OutlinedTextField(
                value = sscBoardRoll,
                onValueChange = { sscBoardRoll = it },
                label = { Text("এসএসসি রোল *") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusRequesterMobile.requestFocus()
                        coroutineScope.launch { scrollState.animateScrollTo(500) }
                    }
                ),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequesterSscRoll)
                    .testTag("signup_ssc_board_roll_field")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4. সক্রিয় মোবাইল নম্বর
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it },
            label = { Text("সক্রিয় মোবাইল নম্বর *") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = BlicoraCyan
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    focusRequesterEmail.requestFocus()
                    coroutineScope.launch { scrollState.animateScrollTo(650) }
                }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequesterMobile)
                .testTag("signup_mobile_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 5. ইমেইল
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("ইমেইল অ্যাড্রেস *") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = BlicoraCyan
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    focusRequesterPass.requestFocus()
                    coroutineScope.launch { scrollState.animateScrollTo(800) }
                }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequesterEmail)
                .testTag("signup_email_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 6. পাসওয়ার্ড
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("পাসওয়ার্ড *") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = BlicoraCyan
                )
            },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    focusRequesterConfirmPass.requestFocus()
                    coroutineScope.launch { scrollState.animateScrollTo(950) }
                }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequesterPass)
                .testTag("signup_password_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 7. কনফার্ম পাসওয়ার্ড (With ImeAction.Done to trigger signup immediately!)
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("পাসওয়ার্ড নিশ্চিত করুন *") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = BlicoraCyan
                )
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { triggerSignup() }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequesterConfirmPass)
                .testTag("signup_confirm_password_field")
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorMessage ?: "",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Complete Signup Button
        Button(
            onClick = { triggerSignup() },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("signup_submit_button")
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "সাইনআপ সম্পন্ন করুন",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Back to Step 1 Button
        OutlinedButton(
            onClick = { viewModel.navigateAuth(AuthScreenState.SIGNUP_STEP_1) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_back_to_step1_button")
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("আগের ধাপে ফিরে যান")
        }

        // Generous bottom spacing for comfortable typing above soft keyboard
        Spacer(modifier = Modifier.height(120.dp))
    }
}

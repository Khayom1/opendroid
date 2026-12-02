package com.opendroid.ai.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.opendroid.ai.R
import com.opendroid.ai.core.i18n.AppLanguage
import com.opendroid.ai.ui.theme.*
import com.opendroid.ai.ui.viewmodel.OnboardingViewModel

enum class OnboardingStage {
    INTRODUCTION,
    PERMISSION_PROMPT,
    PERMISSIONS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var stage by remember { mutableStateOf(OnboardingStage.INTRODUCTION) }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading && uiState.name.isNotBlank() && uiState.dateOfBirth.isNotBlank()) {
            stage = OnboardingStage.PERMISSION_PROMPT
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when (stage) {
                        OnboardingStage.INTRODUCTION -> stringResource(R.string.about_you)
                        OnboardingStage.PERMISSION_PROMPT -> stringResource(R.string.permissions)
                        OnboardingStage.PERMISSIONS -> stringResource(R.string.grant_permissions)
                    }
                    Text(titleText, color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        when (stage) {
            OnboardingStage.INTRODUCTION -> {
                IntroductionPanel(
                    name = uiState.name,
                    onNameChange = { viewModel.onNameChange(it); showError = false },
                    dob = uiState.dateOfBirth,
                    onDobChange = { viewModel.onDateOfBirthChange(it); showError = false },
                    showError = showError,
                    profileMustBeReentered = uiState.profileMustBeReentered,
                    storageError = uiState.storageError,
                    onContinue = {
                        if (uiState.name.isBlank() || uiState.dateOfBirth.isBlank()) {
                            showError = true
                        } else {
                            viewModel.saveProfile { stage = OnboardingStage.PERMISSION_PROMPT }
                        }
                    },
                    modifier = Modifier.padding(padding)
                )
            }
            OnboardingStage.PERMISSION_PROMPT -> PermissionPromptPanel(
                onContinue = { stage = OnboardingStage.PERMISSIONS },
                modifier = Modifier.padding(padding)
            )
            OnboardingStage.PERMISSIONS -> PermissionsPanel(
                padding = padding,
                onFinished = { viewModel.completeOnboarding(onFinished) }
            )
        }
    }
}

@Composable
private fun LanguagePicker() {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val language = AppLanguage.current(context)
    val label = when (language) {
        AppLanguage.RUSSIAN -> stringResource(R.string.language_russian)
        AppLanguage.TAJIK -> stringResource(R.string.language_tajik)
        else -> stringResource(R.string.language_english)
    }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(stringResource(R.string.language) + ": " + label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf(
                AppLanguage.ENGLISH to R.string.language_english,
                AppLanguage.RUSSIAN to R.string.language_russian,
                AppLanguage.TAJIK to R.string.language_tajik
            ).forEach { (code, titleRes) ->
                DropdownMenuItem(
                    text = { Text(stringResource(titleRes)) },
                    onClick = {
                        expanded = false
                        if (AppLanguage.set(context, code)) {
                            (context as? Activity)?.recreate()
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IntroductionPanel(
    name: String,
    onNameChange: (String) -> Unit,
    dob: String,
    onDobChange: (String) -> Unit,
    showError: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    profileMustBeReentered: Boolean = false,
    storageError: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LanguagePicker()
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier.size(130.dp).clip(CircleShape).background(CardBackground)
                .border(2.5.dp, Brush.horizontalGradient(listOf(TextPrimary.copy(alpha = 0.4f), AccentCyan)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bot),
                contentDescription = "OpenDroid Bot Avatar",
                modifier = Modifier.size(120.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = stringResource(R.string.hello_opendroid), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.about_intro), fontSize = 14.sp, color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (profileMustBeReentered) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your saved details could not be unlocked on this device, so they were not kept. Nothing was stored unencrypted - please enter them again.",
                color = AccentRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        OutlinedTextField(
            value = name, onValueChange = onNameChange,
            label = { Text(stringResource(R.string.name_prompt), color = TextSecondary) },
            placeholder = { Text(stringResource(R.string.name_hint), color = TextSecondary.copy(alpha = 0.6f)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentCyan, unfocusedBorderColor = BorderColor,
                focusedLabelColor = TextPrimary, unfocusedLabelColor = TextSecondary,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = TextPrimary
            ),
            singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        var showDatePicker by remember { mutableStateOf(false) }
        OutlinedTextField(
            value = dob, onValueChange = onDobChange,
            label = { Text(stringResource(R.string.birthday_prompt), color = TextSecondary) },
            placeholder = { Text(stringResource(R.string.birthday_hint), color = TextSecondary.copy(alpha = 0.6f)) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pick_birthday), tint = TextPrimary)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentCyan, unfocusedBorderColor = BorderColor,
                focusedLabelColor = TextPrimary, unfocusedLabelColor = TextSecondary,
                focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = TextPrimary
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onContinue() }),
            modifier = Modifier.fillMaxWidth()
        )
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = parseDobToUtcMillis(dob),
                yearRange = 1900..java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { onDobChange(formatUtcMillisAsDob(it)) }
                        showDatePicker = false
                    }, enabled = datePickerState.selectedDateMillis != null) {
                        Text(stringResource(R.string.ok), color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(R.string.cancel), color = TextSecondary)
                    }
                }
            ) { DatePicker(state = datePickerState) }
        }
        if (showError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.please_enter_profile), color = AccentRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        if (storageError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.profile_save_error), color = AccentRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onContinue, modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TextPrimary, contentColor = DarkBackground),
            shape = RoundedCornerShape(8.dp)
        ) { Text(stringResource(R.string.lets_go), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

private fun parseDobToUtcMillis(dob: String): Long? = runCatching {
    val format = java.text.SimpleDateFormat("MM/dd/yyyy", java.util.Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC"); isLenient = false
    }
    format.parse(dob.trim())?.time
}.getOrNull()

private fun formatUtcMillisAsDob(millis: Long): String {
    val format = java.text.SimpleDateFormat("MM/dd/yyyy", java.util.Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    return format.format(java.util.Date(millis))
}

@Composable
fun PermissionPromptPanel(onContinue: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(130.dp).clip(CircleShape).background(CardBackground)
                .border(3.dp, Brush.horizontalGradient(listOf(AccentCyan, AccentPurple)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(id = R.drawable.bot), contentDescription = "OpenDroid Bot Avatar", modifier = Modifier.size(120.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.permissions_setup), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(R.string.permissions_intro), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            color = AccentCyan, textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            stringResource(R.string.permissions_details), fontSize = 14.sp, color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onContinue, modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TextPrimary, contentColor = DarkBackground),
            shape = RoundedCornerShape(8.dp)
        ) { Text(stringResource(R.string.grant_permissions), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

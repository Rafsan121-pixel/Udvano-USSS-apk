package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.CustomOfficialPost
import com.example.data.model.StructuredAddress
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.UserRoleBadgesRow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning
import com.example.util.LocalSoundEffects
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GoogleSignInScreen(
    language: AppLanguage,
    isSigningIn: Boolean,
    errorMessage: String?,
    onToggleLanguage: () -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_udvabon_logo),
                        contentDescription = strings.orgFullName,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, DirectorGoldPrimary, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.appTitleShort,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.orgLocation,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("auth_language_toggle"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) "বাং | EN" else "EN | বাং",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            GlassCard(
                strong = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_udvabon_logo),
                        contentDescription = strings.orgFullName,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .border(2.dp, DirectorGoldPrimary, CircleShape)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.authWelcomeTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.authWelcomeSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = strings.googleSignInTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.googleSignInSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusDanger.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusDanger,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onGoogleSignInClick,
                        enabled = !isSigningIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(strings.googleSigningInLabel)
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.googleSignInButton,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    language: AppLanguage,
    initialEmail: String,
    initialName: String,
    isFixedDirectorEmail: Boolean,
    initialSetupComplete: Boolean,
    occupiedActiveRoles: Set<UserRole>,
    customOfficialPosts: List<CustomOfficialPost>,
    occupiedCustomPostIds: Set<String>,
    isSubmitting: Boolean,
    serverError: String?,
    onToggleLanguage: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onRegister: (
        fullName: String,
        fatherName: String,
        motherName: String,
        mobile: String,
        bloodGroup: String,
        address: String,
        presentAddress: StructuredAddress,
        permanentAddress: StructuredAddress,
        gmail: String,
        facebookLink: String,
        dateOfBirth: String,
        educationalInstitution: String,
        photoUri: String?,
        wing: Wing,
        requestedRole: UserRole,
        requestedCustomPost: CustomOfficialPost?,
        requestedRoles: List<UserRole>,
        requestedCustomPosts: List<CustomOfficialPost>
    ) -> UserAccount?
) {
    val strings = LocalStrings.current

    // 1. Profile Photo
    var photoUri by remember { mutableStateOf<String?>(null) }
    // 2-10 Core Fields in exact order (prefilled from Google Auth where available)
    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var gmail by remember(initialEmail) { mutableStateOf(initialEmail) }
    var facebookLink by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var educationalInstitution by remember { mutableStateOf("") }

    // 10. Present Address (5 sub-fields)
    var presVillage by remember { mutableStateOf("") }
    var presPost by remember { mutableStateOf("") }
    var presUpazila by remember { mutableStateOf("") }
    var presDistrict by remember { mutableStateOf("") }
    var presDivision by remember { mutableStateOf("") }

    // 11. Permanent Address (5 sub-fields)
    var sameAsPresent by remember { mutableStateOf(false) }
    var permVillage by remember { mutableStateOf("") }
    var permPost by remember { mutableStateOf("") }
    var permUpazila by remember { mutableStateOf("") }
    var permDistrict by remember { mutableStateOf("") }
    var permDivision by remember { mutableStateOf("") }

    // 12. Wing / Post (Supports single or multiple posts)
    var selectedWing by remember { mutableStateOf(Wing.KISHOR) }
    var selectedRoles by remember(isFixedDirectorEmail) {
        mutableStateOf(setOf(if (isFixedDirectorEmail) UserRole.DIRECTOR else UserRole.STUDENT))
    }
    var selectedCustomPosts by remember(isFixedDirectorEmail) {
        mutableStateOf<List<CustomOfficialPost>>(emptyList())
    }
    var regError by remember { mutableStateOf<String?>(null) }
    var submitAttempted by remember { mutableStateOf(false) }
    val soundEffects = LocalSoundEffects.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_udvabon_logo),
                        contentDescription = strings.orgFullName,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, DirectorGoldPrimary, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.appTitleShort,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.orgLocation,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("auth_language_toggle"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) "বাং | EN" else "EN | বাং",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            GlassCard(strong = true) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = strings.completeRegistrationTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.authWelcomeSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (initialEmail.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = initialEmail,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSignOutGoogle,
                                    enabled = !isSubmitting,
                                    modifier = Modifier.testTag("switch_google_account_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = strings.switchGoogleAccount,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.switchGoogleAccount, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (com.example.data.model.isAppMakerEmail(initialEmail)) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = strings.appMakerVerifiedAuthNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 1. Profile Photo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (photoUri != null) {
                                AsyncImage(
                                    model = photoUri,
                                    contentDescription = strings.selectPhoto,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AddAPhoto,
                                    contentDescription = strings.selectPhoto,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Text(if (photoUri == null) strings.selectPhoto else strings.changePhoto)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // 2. নাম (Full Name)
                    val nameMissing = submitAttempted && fullName.isBlank()
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; regError = null },
                        label = { Text(strings.fullName) },
                        isError = nameMissing,
                        supportingText = if (nameMissing) {
                            { Text(strings.requiredFieldErrorHint) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 3. পিতার নাম (Father's Name)
                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text(strings.fatherName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_father_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 4. মাতার নাম (Mother's Name)
                    OutlinedTextField(
                        value = motherName,
                        onValueChange = { motherName = it },
                        label = { Text(strings.motherName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_mother_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 5. মোবাইল নাম্বার (Mobile Number)
                    val mobileMissing = submitAttempted && mobile.isBlank()
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it; regError = null },
                        label = { Text(strings.mobileNumber) },
                        isError = mobileMissing,
                        supportingText = if (mobileMissing) {
                            { Text(strings.requiredFieldErrorHint) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_mobile_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 6. রক্তের গ্রুপ (Blood Group)
                    Text(
                        text = strings.bloodGroupLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-").forEach { bg ->
                            FilterChip(
                                selected = bloodGroup.equals(bg, ignoreCase = true),
                                onClick = { bloodGroup = if (bloodGroup.equals(bg, ignoreCase = true)) "" else bg },
                                label = { Text(bg) },
                                modifier = Modifier.testTag("reg_blood_chip_${bg.replace("+", "pos").replace("-", "neg")}")
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text(strings.bloodGroupLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_blood_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 7. ইমেইল (Email)
                    OutlinedTextField(
                        value = gmail,
                        onValueChange = { gmail = it },
                        label = { Text(strings.gmail) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 7. ফেসবুক অ্যাকাউন্ট (Optional, NOT mandatory)
                    OutlinedTextField(
                        value = facebookLink,
                        onValueChange = { facebookLink = it },
                        label = { Text(strings.facebookAccountOptional) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_facebook_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 8. জন্ম তারিখ (Date of Birth)
                    OutlinedTextField(
                        value = dateOfBirth,
                        onValueChange = { dateOfBirth = it },
                        label = { Text(strings.dateOfBirthLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_dob_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    // 9. শিক্ষা প্রতিষ্ঠান (Educational Institution)
                    OutlinedTextField(
                        value = educationalInstitution,
                        onValueChange = { educationalInstitution = it },
                        label = { Text(strings.educationalInstitutionLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_institution_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))

                    // 10. বর্তমান ঠিকানা (Present Address - 5 sub-fields)
                    Text(
                        text = strings.presentAddressTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    AddressSubFields(
                        village = presVillage,
                        onVillage = {
                            presVillage = it
                            if (sameAsPresent) permVillage = it
                        },
                        post = presPost,
                        onPost = {
                            presPost = it
                            if (sameAsPresent) permPost = it
                        },
                        upazila = presUpazila,
                        onUpazila = {
                            presUpazila = it
                            if (sameAsPresent) permUpazila = it
                        },
                        district = presDistrict,
                        onDistrict = {
                            presDistrict = it
                            if (sameAsPresent) permDistrict = it
                        },
                        division = presDivision,
                        onDivision = {
                            presDivision = it
                            if (sameAsPresent) permDivision = it
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    // 11. স্থায়ী ঠিকানা (Permanent Address - exact same 5 sub-fields)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.permanentAddressTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                sameAsPresent = !sameAsPresent
                                if (sameAsPresent) {
                                    permVillage = presVillage
                                    permPost = presPost
                                    permUpazila = presUpazila
                                    permDistrict = presDistrict
                                    permDivision = presDivision
                                }
                            }
                        ) {
                            Checkbox(
                                checked = sameAsPresent,
                                onCheckedChange = { checked ->
                                    sameAsPresent = checked
                                    if (checked) {
                                        permVillage = presVillage
                                        permPost = presPost
                                        permUpazila = presUpazila
                                        permDistrict = presDistrict
                                        permDivision = presDivision
                                    }
                                }
                            )
                            Text(strings.sameAsPresentAddress, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    AddressSubFields(
                        village = permVillage,
                        onVillage = { permVillage = it; sameAsPresent = false },
                        post = permPost,
                        onPost = { permPost = it; sameAsPresent = false },
                        upazila = permUpazila,
                        onUpazila = { permUpazila = it; sameAsPresent = false },
                        district = permDistrict,
                        onDistrict = { permDistrict = it; sameAsPresent = false },
                        division = permDivision,
                        onDivision = { permDivision = it; sameAsPresent = false }
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))

                    // 12. Wing / Post Selection
                    Text(
                        text = strings.selectWing,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Wing.entries.forEach { wing ->
                            FilterChip(
                                selected = selectedWing == wing,
                                onClick = { selectedWing = wing },
                                label = { Text(strings.wingName(wing)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.selectPost,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = strings.multiPostSelectionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))

                    val selectedOfficialBuiltIns = selectedRoles
                        .filter { it != UserRole.STUDENT && it != UserRole.CUSTOM_OFFICIAL }
                        .sortedBy { it.hierarchyRank }
                    val hasAnyOfficialSelected = selectedOfficialBuiltIns.isNotEmpty() || selectedCustomPosts.isNotEmpty()
                    val isInitialDirectAvailable = !initialSetupComplete &&
                        hasAnyOfficialSelected &&
                        selectedOfficialBuiltIns.all { it == UserRole.DIRECTOR || it !in occupiedActiveRoles } &&
                        selectedCustomPosts.all { it.id !in occupiedCustomPostIds }

                    val highlightBanner = isFixedDirectorEmail || !initialSetupComplete
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (highlightBanner)
                            DirectorGoldPrimary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (highlightBanner) DirectorGoldPrimary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (highlightBanner) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (highlightBanner) DirectorGoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isFixedDirectorEmail -> strings.fixedDirectorUnlockedNote
                                    !initialSetupComplete -> strings.initialSetupDirectNote
                                    else -> strings.directorLockedNote
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserRole.entries
                            .filter { it != UserRole.CUSTOM_OFFICIAL }
                            .forEach { role ->
                                val isDirectorLocked = role == UserRole.DIRECTOR
                                val isSelected = if (role == UserRole.STUDENT) {
                                    !hasAnyOfficialSelected
                                } else {
                                    role in selectedRoles
                                }
                                FilterChip(
                                    selected = isSelected,
                                    enabled = !isDirectorLocked,
                                    onClick = {
                                        if (!isDirectorLocked) {
                                            if (role == UserRole.STUDENT) {
                                                selectedRoles = setOf(UserRole.STUDENT)
                                                selectedCustomPosts = emptyList()
                                            } else {
                                                val nextBuiltIns = (selectedRoles - UserRole.STUDENT).toMutableSet()
                                                if (role in nextBuiltIns) {
                                                    nextBuiltIns.remove(role)
                                                } else {
                                                    nextBuiltIns.add(role)
                                                }
                                                selectedRoles = if (nextBuiltIns.isEmpty() && selectedCustomPosts.isEmpty()) {
                                                    setOf(UserRole.STUDENT)
                                                } else {
                                                    nextBuiltIns
                                                }
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        when {
                                            isDirectorLocked -> Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            role != UserRole.STUDENT -> Icon(
                                                imageVector = if (isSelected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    label = { Text(strings.roleName(role)) },
                                    modifier = Modifier.testTag("reg_role_${role.name.lowercase()}")
                                )
                            }

                        customOfficialPosts.forEach { customPost ->
                            val postLabel = if (language == AppLanguage.BN) {
                                customPost.titleBn.ifBlank { customPost.titleEn }
                            } else {
                                customPost.titleEn.ifBlank { customPost.titleBn }
                            }
                            val isSelected = selectedCustomPosts.any { it.id == customPost.id }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val nextCustom = if (isSelected) {
                                        selectedCustomPosts.filterNot { it.id == customPost.id }
                                    } else {
                                        selectedCustomPosts + customPost
                                    }
                                    val nextBuiltIns = selectedRoles - UserRole.STUDENT
                                    selectedCustomPosts = nextCustom
                                    selectedRoles = if (nextBuiltIns.isEmpty() && nextCustom.isEmpty()) {
                                        setOf(UserRole.STUDENT)
                                    } else {
                                        nextBuiltIns
                                    }
                                    if (!isSelected && !hasAnyOfficialSelected) {
                                        selectedWing = customPost.defaultWing
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(postLabel) },
                                modifier = Modifier.testTag("reg_custom_post_${customPost.id}")
                            )
                        }
                    }

                    if (hasAnyOfficialSelected && !isFixedDirectorEmail && !isInitialDirectAvailable) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.officialApprovalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusWarning
                        )
                    }

                    val combinedError = regError ?: serverError
                    if (!combinedError.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = combinedError,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusDanger
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    // 13. Submit Button at the bottom
                    Button(
                        enabled = !isSubmitting,
                        onClick = {
                            if (fullName.isBlank() || mobile.isBlank()) {
                                submitAttempted = true
                                regError = if (language == AppLanguage.BN) {
                                    "অনুগ্রহ করে নাম ও মোবাইল নাম্বার পূরণ করুন।"
                                } else {
                                    "Please enter your full name and mobile number."
                                }
                                soundEffects.playError()
                                return@Button
                            }
                            val present = StructuredAddress(
                                village = presVillage.trim(),
                                postOffice = presPost.trim(),
                                upazila = presUpazila.trim(),
                                district = presDistrict.trim(),
                                division = presDivision.trim()
                            )
                            val permanent = StructuredAddress(
                                village = permVillage.trim(),
                                postOffice = permPost.trim(),
                                upazila = permUpazila.trim(),
                                district = permDistrict.trim(),
                                division = permDivision.trim()
                            )
                            val officialBuiltIns = selectedRoles
                                .filter { it != UserRole.STUDENT && it != UserRole.CUSTOM_OFFICIAL }
                                .sortedBy { it.hierarchyRank }
                            val primaryRoleToSubmit = listOfNotNull(
                                officialBuiltIns.firstOrNull(),
                                if (selectedCustomPosts.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
                            ).minByOrNull { it.hierarchyRank } ?: UserRole.STUDENT

                            onRegister(
                                fullName,
                                fatherName,
                                motherName,
                                mobile,
                                bloodGroup,
                                present.formatted().ifBlank { "জয়পুরহাট" },
                                present,
                                permanent,
                                gmail,
                                facebookLink,
                                dateOfBirth,
                                educationalInstitution,
                                photoUri,
                                selectedWing,
                                primaryRoleToSubmit,
                                selectedCustomPosts.firstOrNull(),
                                officialBuiltIns,
                                selectedCustomPosts
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_registration_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(strings.createAccountButton)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressSubFields(
    village: String,
    onVillage: (String) -> Unit,
    post: String,
    onPost: (String) -> Unit,
    upazila: String,
    onUpazila: (String) -> Unit,
    district: String,
    onDistrict: (String) -> Unit,
    division: String,
    onDivision: (String) -> Unit
) {
    val strings = LocalStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = village,
                onValueChange = onVillage,
                label = { Text(strings.villageLabel) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = post,
                onValueChange = onPost,
                label = { Text(strings.postOfficeLabel) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = upazila,
                onValueChange = onUpazila,
                label = { Text(strings.upazilaLabel) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = district,
                onValueChange = onDistrict,
                label = { Text(strings.districtLabel) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = division,
            onValueChange = onDivision,
            label = { Text(strings.divisionLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PendingOrSuspendedGateScreen(
    user: UserAccount,
    language: AppLanguage,
    status: AccountStatus,
    onOpenApexGlider: () -> Unit = {},
    onLogout: () -> Unit
) {
    val strings = LocalStrings.current
    val dateStr = user.suspendedUntilMillis?.let {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
    } ?: ""
    val requestedRoleText = strings.userAllRequestedPostNames(user, language).joinToString(", ")

    val isPending = status == AccountStatus.PENDING_APPROVAL
    val isRejected = status == AccountStatus.REJECTED

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(strong = true, modifier = Modifier.widthIn(max = 480.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = when {
                        isPending -> Icons.Filled.HourglassTop
                        isRejected -> Icons.Filled.Cancel
                        else -> Icons.Filled.Block
                    },
                    contentDescription = null,
                    tint = if (isPending) StatusWarning else StatusDanger,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = when {
                        isPending -> strings.pendingApprovalTitle
                        isRejected -> strings.rejectedTitle
                        else -> strings.suspendedTitle
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when {
                        isPending -> "${strings.pendingApprovalBody}\n\n${strings.selectPost}: $requestedRoleText"
                        isRejected -> strings.rejectedBody
                        else -> "${strings.suspendedUntilLabel} $dateStr\n${user.suspensionReason.orEmpty()}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (isPending && requestedRoleText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    UserRoleBadgesRow(user = user, language = language, isPendingRequest = true)
                }
                if (status == AccountStatus.SUSPENDED) {
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onOpenApexGlider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gate_view_apex_glider_button")
                    ) {
                        Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.apexGliderViewScreenButton)
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gate_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.logout)
                }
            }
        }
    }
}

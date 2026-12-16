package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AboutContent
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import com.example.data.model.CustomLinkItem
import com.example.data.model.OrgSettings
import com.example.data.model.StructuredAddress
import com.example.data.model.UserAccount
import com.example.data.model.Wing
import com.example.data.remote.AppsScriptGuide
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.OfficialSocialQrSection
import com.example.ui.components.RoleRingAvatar
import com.example.ui.components.UserRoleBadgesRow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.glassTokensFor
import com.example.util.LocalSoundEffects
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface LinkEditTarget {
    data object Youtube : LinkEditTarget
    data object Facebook : LinkEditTarget
    data object NewCustom : LinkEditTarget
    data class ExistingCustom(val item: CustomLinkItem) : LinkEditTarget
}

@Composable
fun AboutUdvabonScreen(
    orgSettings: OrgSettings,
    officials: List<UserAccount>,
    secretariatMembers: List<UserAccount>,
    activeUser: UserAccount,
    isDirector: Boolean,
    language: AppLanguage,
    onInspectUser: (UserAccount) -> Unit,
    onUpdateAboutBanner: (String) -> Unit,
    onUpdateAboutContent: (AboutContent) -> Unit,
    onUpdatePrimaryChannelLink: (isYoutube: Boolean, titleBn: String, titleEn: String, url: String) -> Unit,
    onUpsertCustomLink: (existingId: String?, titleBn: String, titleEn: String, url: String) -> Unit,
    onDeleteCustomLink: (String) -> Unit,
    onUpsertSabek: (existingId: String?, name: String, postTitle: String, mobile: String, tenure: String, note: String) -> Unit,
    onDeleteSabek: (String) -> Unit
) {
    val strings = LocalStrings.current
    val about = orgSettings.aboutContent

    var showBannerDialog by remember { mutableStateOf(false) }
    var showAboutTextDialog by remember { mutableStateOf(false) }
    var linkEditTarget by remember { mutableStateOf<LinkEditTarget?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(cornerRadius = 24.dp, strong = true) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (orgSettings.aboutBannerImageUrl.isNotBlank()) {
                            AsyncImage(
                                model = orgSettings.aboutBannerImageUrl,
                                contentDescription = strings.aboutTitle,
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(id = R.drawable.img_udvabon_about),
                                error = painterResource(id = R.drawable.img_udvabon_about),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_udvabon_about),
                                contentDescription = strings.aboutTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            )
                        }

                        if (isDirector) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showBannerDialog = true }
                                    .testTag("about_edit_banner_button"),
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.62f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = strings.editAboutBanner,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.editAboutBanner,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.BN) orgSettings.orgNameBn else orgSettings.orgNameEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${strings.foundedYearLabel}: ${about.foundedYear.ifBlank { orgSettings.foundedYear }}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        val aboutLoc = if (language == AppLanguage.BN) orgSettings.locationBn else orgSettings.locationEn
                        if (aboutLoc.isNotBlank()) {
                            Text(
                                text = aboutLoc,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val generalDesc = if (language == AppLanguage.BN) {
                            about.generalDescriptionBn
                        } else {
                            about.generalDescriptionEn
                        }
                        if (generalDesc.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = generalDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isDirector) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { showAboutTextDialog = true },
                                modifier = Modifier.testTag("about_edit_text_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = strings.editAboutContent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.editAboutContent)
                            }
                        }
                    }

                    val histTitle = (if (language == AppLanguage.BN) about.historyTitleBn else about.historyTitleEn)
                        .ifBlank { strings.aboutHistoryTitle }
                    val histBody = (if (language == AppLanguage.BN) about.historyBodyBn else about.historyBodyEn)
                        .ifBlank { strings.aboutHistoryBody }
                    val missTitle = (if (language == AppLanguage.BN) about.missionTitleBn else about.missionTitleEn)
                        .ifBlank { strings.aboutMissionTitle }
                    val missBody = (if (language == AppLanguage.BN) about.missionBodyBn else about.missionBodyEn)
                        .ifBlank { strings.aboutMissionBody }
                    val objTitle = (if (language == AppLanguage.BN) about.objectivesTitleBn else about.objectivesTitleEn)
                        .ifBlank { strings.aboutWingsTitle }
                    val objBody = (if (language == AppLanguage.BN) about.objectivesBodyBn else about.objectivesBodyEn)
                        .ifBlank { strings.aboutWingsBody }

                    Text(histTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(histBody, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(missTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(missBody, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(objTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(objBody, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Dynamic Leadership: Secretariat (3 icons) + Sliding Shishu / Kishor Bibag
        item {
            AboutLeadershipSliderCard(
                officials = officials,
                secretariatMembers = secretariatMembers,
                customOfficialPosts = orgSettings.customOfficialPosts,
                language = language,
                onInspectUser = onInspectUser
            )
        }

        // Sabek (Former Members) List with Director Add/Edit/Delete
        item {
            SabekSectionCard(
                sabekMembers = orgSettings.sabekMembers,
                isDirector = isDirector,
                onUpsertSabek = onUpsertSabek,
                onDeleteSabek = onDeleteSabek
            )
        }

        // Online Links & Scannable QR Cards (উদ্ভাবন টিভি YouTube, Facebook & Custom Links)
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.connectOnlineTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    OfficialSocialQrSection(
                        language = language,
                        youtubeTitle = if (language == AppLanguage.BN) orgSettings.youtubeTitleBn else orgSettings.youtubeTitleEn,
                        youtubeUrl = orgSettings.youtubeChannelUrl,
                        facebookTitle = if (language == AppLanguage.BN) orgSettings.facebookTitleBn else orgSettings.facebookTitleEn,
                        facebookUrl = orgSettings.facebookPageUrl,
                        customLinks = orgSettings.customLinks,
                        compact = false,
                        isDirector = isDirector,
                        onEditYoutube = { linkEditTarget = LinkEditTarget.Youtube },
                        onEditFacebook = { linkEditTarget = LinkEditTarget.Facebook },
                        onAddCustomLink = { linkEditTarget = LinkEditTarget.NewCustom },
                        onEditCustomLink = { item -> linkEditTarget = LinkEditTarget.ExistingCustom(item) },
                        onDeleteCustomLink = onDeleteCustomLink
                    )
                }
            }
        }

        // Subtle Developer Credit Footer
        item {
            Text(
                text = strings.developedByCredit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("developer_credit_text")
            )
        }
    }

    if (showBannerDialog && isDirector) {
        EditAboutBannerDialog(
            currentUrl = orgSettings.aboutBannerImageUrl,
            onDismiss = { showBannerDialog = false },
            onSave = { url ->
                onUpdateAboutBanner(url)
                showBannerDialog = false
            }
        )
    }

    if (showAboutTextDialog && isDirector) {
        EditAboutContentDialog(
            current = orgSettings.aboutContent,
            foundedYear = orgSettings.foundedYear,
            onDismiss = { showAboutTextDialog = false },
            onSave = { updated ->
                onUpdateAboutContent(updated)
                showAboutTextDialog = false
            }
        )
    }

    if (isDirector) {
        when (val target = linkEditTarget) {
            LinkEditTarget.Youtube -> {
                EditChannelLinkDialog(
                    dialogTitle = "${strings.editLinkButton}: YouTube",
                    initialTitleBn = orgSettings.youtubeTitleBn,
                    initialTitleEn = orgSettings.youtubeTitleEn,
                    initialUrl = orgSettings.youtubeChannelUrl,
                    onDismiss = { linkEditTarget = null },
                    onSave = { tBn, tEn, url ->
                        onUpdatePrimaryChannelLink(true, tBn, tEn, url)
                        linkEditTarget = null
                    }
                )
            }
            LinkEditTarget.Facebook -> {
                EditChannelLinkDialog(
                    dialogTitle = "${strings.editLinkButton}: Facebook",
                    initialTitleBn = orgSettings.facebookTitleBn,
                    initialTitleEn = orgSettings.facebookTitleEn,
                    initialUrl = orgSettings.facebookPageUrl,
                    onDismiss = { linkEditTarget = null },
                    onSave = { tBn, tEn, url ->
                        onUpdatePrimaryChannelLink(false, tBn, tEn, url)
                        linkEditTarget = null
                    }
                )
            }
            LinkEditTarget.NewCustom -> {
                EditChannelLinkDialog(
                    dialogTitle = strings.addNewLinkButton,
                    initialTitleBn = "",
                    initialTitleEn = "",
                    initialUrl = "https://",
                    onDismiss = { linkEditTarget = null },
                    onSave = { tBn, tEn, url ->
                        onUpsertCustomLink(null, tBn, tEn, url)
                        linkEditTarget = null
                    }
                )
            }
            is LinkEditTarget.ExistingCustom -> {
                EditChannelLinkDialog(
                    dialogTitle = strings.editLinkButton,
                    initialTitleBn = target.item.titleBn,
                    initialTitleEn = target.item.titleEn,
                    initialUrl = target.item.url,
                    onDismiss = { linkEditTarget = null },
                    onSave = { tBn, tEn, url ->
                        onUpsertCustomLink(target.item.id, tBn, tEn, url)
                        linkEditTarget = null
                    }
                )
            }
            null -> Unit
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YouScreen(
    activeUser: UserAccount,
    isDirector: Boolean,
    canManageSecretariat: Boolean,
    currentTheme: AppThemeOption,
    language: AppLanguage,
    notificationsEnabled: Boolean,
    soundEffectsEnabled: Boolean,
    appsScriptUrl: String,
    isSyncing: Boolean,
    syncFeedback: String?,
    onSelectTheme: (AppThemeOption) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onUpdateOwnProfile: (
        fullName: String,
        fatherName: String,
        motherName: String,
        mobile: String,
        bloodGroup: String,
        presentAddress: StructuredAddress,
        permanentAddress: StructuredAddress,
        facebookLink: String,
        dateOfBirth: String,
        educationalInstitution: String,
        photoUri: String?,
        wing: Wing
    ) -> Unit,
    onSubmitApplication: (String, String) -> Unit,
    onSubmitComplaint: (Boolean, Boolean, String, String) -> Unit,
    onOpenDirectorPanel: () -> Unit,
    onOpenSecretariatManager: () -> Unit,
    onOpenPopupManager: () -> Unit,
    onSaveAppsScriptAndSync: (String) -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
    isAppMaker: Boolean = false,
    onOpenAppMakerStudio: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showApplicationDialog by remember { mutableStateOf(false) }
    var showComplaintDialog by remember { mutableStateOf(false) }
    var showGoogleSheetDialog by remember { mutableStateOf(false) }
    var showAppsScriptCodeDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Profile Card
        item {
            GlassCard(
                strong = true,
                borderColor = if (isDirector) DirectorGoldPrimary.copy(alpha = 0.65f) else null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RoleRingAvatar(
                        name = activeUser.fullName,
                        role = activeUser.highestPriorityRole,
                        photoUri = activeUser.photoUri,
                        size = 84.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = activeUser.fullName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (activeUser.memberId.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DirectorGoldPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${strings.memberIdLabel}: ${activeUser.memberId}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DirectorGoldPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    UserRoleBadgesRow(
                        user = activeUser,
                        language = language
                    )
                    if (isAppMaker) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = strings.appMakerBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    if (!activeUser.role.isOfficial) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = strings.wingName(activeUser.wing),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("edit_own_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.editProfileButton)
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.personalDetailsTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        DetailRow(strings.memberIdLabel, activeUser.memberId.ifBlank { activeUser.id })
                        DetailRow(strings.bloodGroupLabel, activeUser.bloodGroup.ifBlank { "-" })
                        DetailRow(strings.fatherName, activeUser.fatherName.ifBlank { "-" })
                        DetailRow(strings.motherName, activeUser.motherName.ifBlank { "-" })
                        DetailRow(strings.mobileNumber, activeUser.mobile)
                        DetailRow(strings.gmail, activeUser.gmail.ifBlank { "-" })
                        DetailRow(strings.facebookAccountOptional, activeUser.facebookLink.ifBlank { "-" })
                        DetailRow(strings.dateOfBirthLabel, activeUser.dateOfBirth.ifBlank { "-" })
                        DetailRow(strings.educationalInstitutionLabel, activeUser.educationalInstitution.ifBlank { "-" })
                        DetailRow(strings.presentAddressTitle, activeUser.displayPresentAddress.ifBlank { "-" })
                        DetailRow(strings.permanentAddressTitle, activeUser.displayPermanentAddress.ifBlank { "-" })
                        if (!activeUser.role.isOfficial) {
                            DetailRow(strings.selectWing, strings.wingName(activeUser.wing))
                        }
                    }
                }
            }
        }

        // Personal UI Color Theme Selector (5 Light Pastels + Full Dark কালো together in one list)
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.themeSelectorTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppThemeOption.entries.forEach { option ->
                            val selected = option == currentTheme
                            val tokens = glassTokensFor(option)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectTheme(option) }
                                    .testTag("theme_swatch_${option.name.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(tokens.swatchPreview)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.themeName(option),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // আবেদনের দরখাস্ত পত্র + Directly beneath it অভিযোগ ও পরামর্শ
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showApplicationDialog = true }
                            .testTag("application_letter_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.applicationLetterTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(strings.applicationLetterSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Directly beneath Application Letter: Complaints & Suggestions
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showComplaintDialog = true }
                            .testTag("complaint_suggestion_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Feedback, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.complaintSuggestionTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(strings.complaintSuggestionSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Secretariat Management (Director & Assistant Director)
        if (canManageSecretariat) {
            item {
                GlassCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    strong = true,
                    onClick = onOpenSecretariatManager,
                    modifier = Modifier.testTag("you_manage_secretariat_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.manageSecretariatTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(strings.manageSecretariatSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Director Admin Panel & Popup Manager (Director Only)
        if (isDirector) {
            item {
                GlassCard(
                    borderColor = DirectorGoldPrimary,
                    strong = true,
                    onClick = onOpenDirectorPanel,
                    modifier = Modifier.testTag("director_admin_panel_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = DirectorGoldPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.directorControlsTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(strings.directorControlsSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                GlassCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    strong = true,
                    onClick = onOpenPopupManager,
                    modifier = Modifier.testTag("popup_manager_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.popupManagerTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(strings.popupManagerSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (isAppMaker) {
            item {
                GlassCard(
                    borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
                    strong = true,
                    onClick = onOpenAppMakerStudio,
                    modifier = Modifier.testTag("app_maker_studio_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.appMakerStudioTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = strings.appMakerStudioSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Google Drive / Apps Script Backend Sync Card
        item {
            GlassCard(onClick = { showGoogleSheetDialog = true }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.googleDriveSyncTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = if (appsScriptUrl.isBlank()) strings.googleDriveSyncSubtitle else appsScriptUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            }
        }

        // Settings & Logout
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.settingsTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleLanguage)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.languageSetting, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = if (language == AppLanguage.BN) "বাংলা" else "English",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.notificationsSetting, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleNotifications(wantEnable)
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (soundEffectsEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(strings.soundEffectsSetting, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = if (soundEffectsEnabled) strings.soundEffectsOnDesc else strings.soundEffectsOffDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = soundEffectsEnabled,
                            onCheckedChange = onToggleSoundEffects,
                            modifier = Modifier.testTag("sound_effects_switch")
                        )
                    }

                    HorizontalDivider()

                    OutlinedButton(
                        onClick = onSwitchAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("switch_google_account_button")
                    ) {
                        Icon(Icons.Filled.SwitchAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.switchGoogleAccount)
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.logout)
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditOwnProfileDialog(
            user = activeUser,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, father, mother, mob, bg, pres, perm, fb, dob, inst, photo, wing ->
                onUpdateOwnProfile(name, father, mother, mob, bg, pres, perm, fb, dob, inst, photo, wing)
                showEditProfileDialog = false
            }
        )
    }

    if (showApplicationDialog) {
        val soundEffects = LocalSoundEffects.current
        var subject by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var showErrors by remember { mutableStateOf(false) }
        val subjectMissing = showErrors && subject.isBlank()
        val bodyMissing = showErrors && body.isBlank()
        val todayDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }
        val formattedFormalLetter = remember(subject, body, activeUser, language, todayDate) {
            buildFormalApplicationLetter(
                language = language,
                dateStr = todayDate,
                subject = subject,
                reasonBody = body,
                applicant = activeUser,
                wingLabel = strings.wingName(activeUser.wing),
                roleLabel = strings.userAllPostNames(activeUser, language).joinToString(", ")
            )
        }

        AlertDialog(
            onDismissRequest = { showApplicationDialog = false },
            title = { Text(strings.applicationLetterTitle) },
            text = {
                Column(
                    modifier = Modifier
                        .height(380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(strings.subjectLabel) },
                        isError = subjectMissing,
                        supportingText = if (subjectMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(strings.letterBodyLabel) },
                        isError = bodyMissing,
                        supportingText = if (bodyMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = strings.formalPreviewLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = formattedFormalLetter,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isBlank() || body.isBlank()) {
                            showErrors = true
                            soundEffects.playError()
                        } else {
                            onSubmitApplication(subject, formattedFormalLetter)
                            showApplicationDialog = false
                        }
                    }
                ) { Text(strings.submitButton) }
            },
            dismissButton = {
                TextButton(onClick = { showApplicationDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }

    if (showComplaintDialog) {
        val soundEffects = LocalSoundEffects.current
        var isComplaint by remember { mutableStateOf(true) }
        var isAnonymous by remember { mutableStateOf(false) }
        var subject by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var showErrors by remember { mutableStateOf(false) }
        val subjectMissing = showErrors && subject.isBlank()
        val detailsMissing = showErrors && details.isBlank()
        AlertDialog(
            onDismissRequest = { showComplaintDialog = false },
            title = { Text(strings.complaintSuggestionTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isComplaint, onClick = { isComplaint = true }, label = { Text(strings.typeComplaint) })
                        FilterChip(selected = !isComplaint, onClick = { isComplaint = false }, label = { Text(strings.typeSuggestion) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isAnonymous, onCheckedChange = { isAnonymous = it })
                        Text(strings.sendAnonymously, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(strings.subjectLabel) },
                        isError = subjectMissing,
                        supportingText = if (subjectMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(strings.detailsLabel) },
                        isError = detailsMissing,
                        supportingText = if (detailsMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isBlank() || details.isBlank()) {
                            showErrors = true
                            soundEffects.playError()
                        } else {
                            onSubmitComplaint(isComplaint, isAnonymous, subject, details)
                            showComplaintDialog = false
                        }
                    }
                ) { Text(strings.submitButton) }
            },
            dismissButton = {
                TextButton(onClick = { showComplaintDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }

    if (showGoogleSheetDialog) {
        var urlInput by remember { mutableStateOf(appsScriptUrl) }
        AlertDialog(
            onDismissRequest = { showGoogleSheetDialog = false },
            title = { Text(strings.googleDriveSyncTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text(strings.appsScriptUrlLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!syncFeedback.isNullOrBlank()) {
                        Text(syncFeedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(
                        onClick = { showAppsScriptCodeDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.viewAppsScriptCode)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onSaveAppsScriptAndSync(urlInput) }) {
                    Text(strings.testSyncNow)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleSheetDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }

    if (showAppsScriptCodeDialog) {
        AlertDialog(
            onDismissRequest = { showAppsScriptCodeDialog = false },
            title = { Text("Google Sheets + Code.gs") },
            text = {
                Column(
                    modifier = Modifier
                        .height(340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(AppsScriptGuide.SHEET_TABS_SCHEMA, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                    HorizontalDivider()
                    Text(AppsScriptGuide.CODE_GS, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                }
            },
            confirmButton = {
                Button(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("UdvabonCodeGs", AppsScriptGuide.CODE_GS))
                    Toast.makeText(context, strings.codeCopiedToast, Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.copyCode)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAppsScriptCodeDialog = false }) { Text("Close") }
            }
        )
    }
}

private fun buildFormalApplicationLetter(
    language: AppLanguage,
    dateStr: String,
    subject: String,
    reasonBody: String,
    applicant: UserAccount,
    wingLabel: String,
    roleLabel: String
): String {
    val cleanSubject = subject.trim().ifBlank { if (language == AppLanguage.BN) "[বিষয় লিখুন]" else "[Enter Subject]" }
    val cleanBody = reasonBody.trim().ifBlank { if (language == AppLanguage.BN) "[মূল বক্তব্য লিখুন]" else "[Write main reason]" }
    val addr = applicant.displayPresentAddress.ifBlank { "জয়পুরহাট" }

    val displayRoleLine = if (!applicant.role.isOfficial) "$roleLabel ($wingLabel)" else roleLabel
    return if (language == AppLanguage.BN) {
        """
তারিখ: $dateStr
বরাবর,
পরিচালক,
উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ,
জয়পুরহাট, বাংলাদেশ।

বিষয়: $cleanSubject

জনাব,
বিনীত নিবেদন এই যে, আমি উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ-এর একজন নিয়মিত সদস্য। $cleanBody

অতএব, মহোদয়ের নিকট বিনীত প্রার্থনা এই যে, আমার আবেদনটি সদয় বিবেচনা করে প্রয়োজনীয় ব্যবস্থা গ্রহণের মর্জি হয়।

বিনীত নিবেদক,
${applicant.fullName}
পদবি: $displayRoleLine
মোবাইল: ${applicant.mobile}
ঠিকানা: $addr
        """.trimIndent()
    } else {
        """
Date: $dateStr
To,
The Director,
Udvabon Sahitto Sangscritik Songsod,
Joypurhat, Bangladesh.

Subject: $cleanSubject

Respected Sir,
I beg to state that I am an active member of Udvabon Sahitto Sangscritik Songsod. $cleanBody

Therefore, I earnestly request you to kindly consider my application and grant necessary approval.

Sincerely yours,
${applicant.fullName}
Post: $displayRoleLine
Mobile: ${applicant.mobile}
Address: $addr
        """.trimIndent()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditOwnProfileDialog(
    user: UserAccount,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        fatherName: String,
        motherName: String,
        mobile: String,
        bloodGroup: String,
        presentAddress: StructuredAddress,
        permanentAddress: StructuredAddress,
        facebookLink: String,
        dateOfBirth: String,
        educationalInstitution: String,
        photoUri: String?,
        wing: Wing
    ) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var fullName by remember { mutableStateOf(user.fullName) }
    var fatherName by remember { mutableStateOf(user.fatherName) }
    var motherName by remember { mutableStateOf(user.motherName) }
    var mobile by remember { mutableStateOf(user.mobile) }
    var showErrors by remember { mutableStateOf(false) }
    val nameMissing = showErrors && fullName.isBlank()
    val mobileMissing = showErrors && mobile.isBlank()
    var bloodGroup by remember { mutableStateOf(user.bloodGroup) }
    var facebookLink by remember { mutableStateOf(user.facebookLink) }
    var dateOfBirth by remember { mutableStateOf(user.dateOfBirth) }
    var institution by remember { mutableStateOf(user.educationalInstitution) }
    var photoUri by remember { mutableStateOf(user.photoUri) }
    var wing by remember { mutableStateOf(user.wing) }

    var presVillage by remember { mutableStateOf(user.presentAddress.village) }
    var presPost by remember { mutableStateOf(user.presentAddress.postOffice) }
    var presUpazila by remember { mutableStateOf(user.presentAddress.upazila) }
    var presDistrict by remember { mutableStateOf(user.presentAddress.district) }
    var presDivision by remember { mutableStateOf(user.presentAddress.division) }

    var permVillage by remember { mutableStateOf(user.permanentAddress.village) }
    var permPost by remember { mutableStateOf(user.permanentAddress.postOffice) }
    var permUpazila by remember { mutableStateOf(user.permanentAddress.upazila) }
    var permDistrict by remember { mutableStateOf(user.permanentAddress.district) }
    var permDivision by remember { mutableStateOf(user.permanentAddress.division) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfileButton) },
        text = {
            Column(
                modifier = Modifier
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.changePhoto)
                }
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(strings.fullName) },
                    isError = nameMissing,
                    supportingText = if (nameMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                OutlinedTextField(value = fatherName, onValueChange = { fatherName = it }, label = { Text(strings.fatherName) }, singleLine = true)
                OutlinedTextField(value = motherName, onValueChange = { motherName = it }, label = { Text(strings.motherName) }, singleLine = true)
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text(strings.mobileNumber) },
                    isError = mobileMissing,
                    supportingText = if (mobileMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                Text(strings.bloodGroupLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-").forEach { bg ->
                        FilterChip(
                            selected = bloodGroup.equals(bg, ignoreCase = true),
                            onClick = { bloodGroup = if (bloodGroup.equals(bg, ignoreCase = true)) "" else bg },
                            label = { Text(bg) }
                        )
                    }
                }
                OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text(strings.bloodGroupLabel) }, singleLine = true)
                OutlinedTextField(value = facebookLink, onValueChange = { facebookLink = it }, label = { Text(strings.facebookAccountOptional) }, singleLine = true)
                OutlinedTextField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, label = { Text(strings.dateOfBirthLabel) }, singleLine = true)
                OutlinedTextField(value = institution, onValueChange = { institution = it }, label = { Text(strings.educationalInstitutionLabel) }, singleLine = true)

                if (!user.role.isOfficial) {
                    Text(strings.selectWing, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Wing.entries.forEach { w ->
                            FilterChip(selected = wing == w, onClick = { wing = w }, label = { Text(strings.wingName(w)) }, modifier = Modifier.weight(1f))
                        }
                    }
                }

                Text(strings.presentAddressTitle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(value = presVillage, onValueChange = { presVillage = it }, label = { Text(strings.villageLabel) }, singleLine = true)
                OutlinedTextField(value = presPost, onValueChange = { presPost = it }, label = { Text(strings.postOfficeLabel) }, singleLine = true)
                OutlinedTextField(value = presUpazila, onValueChange = { presUpazila = it }, label = { Text(strings.upazilaLabel) }, singleLine = true)
                OutlinedTextField(value = presDistrict, onValueChange = { presDistrict = it }, label = { Text(strings.districtLabel) }, singleLine = true)
                OutlinedTextField(value = presDivision, onValueChange = { presDivision = it }, label = { Text(strings.divisionLabel) }, singleLine = true)

                Text(strings.permanentAddressTitle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(value = permVillage, onValueChange = { permVillage = it }, label = { Text(strings.villageLabel) }, singleLine = true)
                OutlinedTextField(value = permPost, onValueChange = { permPost = it }, label = { Text(strings.postOfficeLabel) }, singleLine = true)
                OutlinedTextField(value = permUpazila, onValueChange = { permUpazila = it }, label = { Text(strings.upazilaLabel) }, singleLine = true)
                OutlinedTextField(value = permDistrict, onValueChange = { permDistrict = it }, label = { Text(strings.districtLabel) }, singleLine = true)
                OutlinedTextField(value = permDivision, onValueChange = { permDivision = it }, label = { Text(strings.divisionLabel) }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isBlank() || mobile.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(
                            fullName,
                            fatherName,
                            motherName,
                            mobile,
                            bloodGroup,
                            StructuredAddress(presVillage.trim(), presPost.trim(), presUpazila.trim(), presDistrict.trim(), presDivision.trim()),
                            StructuredAddress(permVillage.trim(), permPost.trim(), permUpazila.trim(), permDistrict.trim(), permDivision.trim()),
                            facebookLink,
                            dateOfBirth,
                            institution,
                            photoUri,
                            wing
                        )
                    }
                }
            ) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.44f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.56f)
        )
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.ApplicationLetter
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.CustomOfficialPost
import com.example.data.model.PopupBanner
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.RoleRingAvatar
import com.example.ui.components.UserRoleBadgesRow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.util.LocalSoundEffects

@Composable
fun OfficialInboxDialog(
    activeUser: UserAccount,
    isDirector: Boolean,
    isOfficial: Boolean,
    language: AppLanguage,
    pendingRegistrations: List<UserAccount>,
    applications: List<ApplicationLetter>,
    complaints: List<ComplaintSuggestion>,
    onDismiss: () -> Unit,
    onInspectUser: (UserAccount) -> Unit = {},
    onRespondRegistration: (String, Boolean) -> Unit,
    onRespondApplication: (String, Boolean) -> Unit,
    onMarkComplaintReviewed: (String) -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.officialInbox) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("${strings.registrationRequestsTab} (${pendingRegistrations.size})") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("${strings.applicationsTab} (${applications.size})") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("${strings.complaintsTab} (${complaints.size})") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            if (pendingRegistrations.isEmpty()) {
                                Text(strings.noResultsFound, style = MaterialTheme.typography.bodySmall)
                            } else {
                                pendingRegistrations.forEach { req ->
                                    GlassCard(
                                        cornerRadius = 16.dp,
                                        onClick = { onInspectUser(req) }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            val reqTopRole = listOfNotNull(
                                                req.requestedBuiltInRoles().minByOrNull { it.hierarchyRank },
                                                if (req.requestedCustomPosts().isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
                                            ).minByOrNull { it.hierarchyRank } ?: req.requestedRole
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                RoleRingAvatar(req.fullName, reqTopRole, req.photoUri, size = 40.dp)
                                                Spacer(Modifier.width(10.dp))
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(req.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                                    UserRoleBadgesRow(
                                                        user = req,
                                                        language = language,
                                                        isPendingRequest = true
                                                    )
                                                }
                                            }
                                            Text("${strings.mobileNumber}: ${req.mobile}", style = MaterialTheme.typography.bodySmall)
                                            if (req.bloodGroup.isNotBlank()) {
                                                Text("${strings.bloodGroupLabel}: ${req.bloodGroup}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            if (!req.requestedRole.isOfficial) {
                                                Text("${strings.selectWing}: ${strings.wingName(req.wing)}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            if (isDirector) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = { onRespondRegistration(req.id, true) },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(strings.acceptYes)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onRespondRegistration(req.id, false) },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(strings.rejectNo)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (applications.isEmpty()) {
                                Text(strings.noResultsFound, style = MaterialTheme.typography.bodySmall)
                            } else {
                                applications.forEach { app ->
                                    GlassCard(cornerRadius = 16.dp) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(app.subject, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Text(app.status, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                                }
                                            }
                                            val applicantMeta = if (!app.applicantRole.isOfficial) {
                                                "${app.applicantName} • ${strings.wingName(app.applicantWing)}"
                                            } else app.applicantName
                                            Text(applicantMeta, style = MaterialTheme.typography.labelSmall)
                                            Text(app.body, style = MaterialTheme.typography.bodySmall)
                                            if (app.status == "PENDING" && isOfficial) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(onClick = { onRespondApplication(app.id, true) }, modifier = Modifier.weight(1f)) {
                                                        Text(strings.acceptYes)
                                                    }
                                                    OutlinedButton(onClick = { onRespondApplication(app.id, false) }, modifier = Modifier.weight(1f)) {
                                                        Text(strings.rejectNo)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            if (complaints.isEmpty()) {
                                Text(strings.noResultsFound, style = MaterialTheme.typography.bodySmall)
                            } else {
                                complaints.forEach { cmp ->
                                    GlassCard(cornerRadius = 16.dp) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (cmp.isComplaint) strings.typeComplaint else strings.typeSuggestion,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(cmp.status, style = MaterialTheme.typography.labelSmall)
                                            }
                                            Text(cmp.subject, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(cmp.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(cmp.details, style = MaterialTheme.typography.bodySmall)
                                            if (cmp.status == "OPEN") {
                                                OutlinedButton(
                                                    onClick = { onMarkComplaintReviewed(cmp.id) },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(strings.markReviewed)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DirectorAdminPanelDialog(
    currentDirector: UserAccount,
    users: List<UserAccount>,
    customOfficialPosts: List<CustomOfficialPost>,
    language: AppLanguage,
    initialSetupComplete: Boolean,
    onToggleInitialSetupComplete: (Boolean) -> Unit,
    onUpsertCustomOfficialPost: (existingId: String?, titleBn: String, titleEn: String, defaultWing: Wing) -> Unit,
    onDeleteCustomOfficialPost: (String) -> Unit,
    onDismiss: () -> Unit,
    onInspectUser: (UserAccount) -> Unit = {},
    onUpdateUserPosts: (String, List<UserRole>, List<CustomOfficialPost>) -> Unit,
    onUpdateUserMemberId: (String, String) -> Unit = { _, _ -> },
    onSetGameAccessRevoked: (String, Boolean, String) -> Unit = { _, _, _ -> },
    onSuspendUser: (String, Int, String) -> Unit,
    onUnsuspendUser: (String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    val strings = LocalStrings.current
    var roleTargetUser by remember { mutableStateOf<UserAccount?>(null) }
    var memberIdTargetUser by remember { mutableStateOf<UserAccount?>(null) }
    var revokeGameTargetUser by remember { mutableStateOf<UserAccount?>(null) }
    var suspendTargetUser by remember { mutableStateOf<UserAccount?>(null) }
    var deleteTargetUser by remember { mutableStateOf<UserAccount?>(null) }
    var showAddOfficialPostDialog by remember { mutableStateOf(false) }
    var editingOfficialPost by remember { mutableStateOf<CustomOfficialPost?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.directorControlsTitle) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(cornerRadius = 16.dp, strong = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = strings.initialSetupSwitchLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = strings.initialSetupSwitchHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = initialSetupComplete,
                            onCheckedChange = onToggleInitialSetupComplete,
                            modifier = Modifier.testTag("initial_setup_complete_switch")
                        )
                    }
                }

                // Custom Designated Official Posts Management (Director Only)
                GlassCard(cornerRadius = 16.dp, strong = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.customOfficialPostsTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        customOfficialPosts.forEach { post ->
                            val title = if (language == AppLanguage.BN) {
                                post.titleBn.ifBlank { post.titleEn }
                            } else {
                                post.titleEn.ifBlank { post.titleBn }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = strings.wingName(post.defaultWing),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { editingOfficialPost = post },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("edit_official_post_${post.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = strings.editOfficialPostTitle,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCustomOfficialPost(post.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("delete_official_post_${post.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = strings.deleteLinkButton,
                                        tint = StatusDanger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { showAddOfficialPostDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_official_post_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.addOfficialPostButton)
                        }
                    }
                }

                users.forEach { member ->
                    GlassCard(
                        cornerRadius = 16.dp,
                        onClick = { onInspectUser(member) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RoleRingAvatar(member.fullName, member.highestPriorityRole, member.photoUri, size = 42.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            member.fullName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (member.memberId.isNotBlank()) {
                                            Text(
                                                text = member.memberId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DirectorGoldPrimary
                                            )
                                        }
                                    }
                                    UserRoleBadgesRow(user = member, language = language)
                                    if (!member.role.isOfficial) {
                                        Text(
                                            text = strings.wingName(member.wing),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (member.status == AccountStatus.SUSPENDED) {
                                        Surface(shape = RoundedCornerShape(50), color = StatusDanger.copy(alpha = 0.16f)) {
                                            Text(
                                                text = "SUSPENDED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StatusDanger,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (member.gameAccessRevoked) {
                                        Surface(shape = RoundedCornerShape(50), color = StatusWarning.copy(alpha = 0.18f)) {
                                            Text(
                                                text = strings.apexGliderBlockedBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StatusWarning,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { roleTargetUser = member },
                                    modifier = Modifier.testTag("change_post_${member.id}")
                                ) {
                                    Text(strings.changePost)
                                }
                                OutlinedButton(
                                    onClick = { memberIdTargetUser = member },
                                    modifier = Modifier.testTag("admin_edit_id_${member.id}")
                                ) {
                                    Text(strings.editMemberIdButton)
                                }
                                if (member.id != currentDirector.id) {
                                    if (member.status == AccountStatus.SUSPENDED) {
                                        Button(
                                            onClick = { onUnsuspendUser(member.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                                        ) {
                                            Text("Restore")
                                        }
                                    } else {
                                        OutlinedButton(onClick = { suspendTargetUser = member }) {
                                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.suspendAccount)
                                        }
                                    }
                                    if (member.gameAccessRevoked) {
                                        Button(
                                            onClick = { onSetGameAccessRevoked(member.id, false, "") },
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                            modifier = Modifier.testTag("toggle_game_access_${member.id}")
                                        ) {
                                            Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.restoreGameAccessButton)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { revokeGameTargetUser = member },
                                            modifier = Modifier.testTag("toggle_game_access_${member.id}")
                                        ) {
                                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(15.dp), tint = StatusWarning)
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.revokeGameAccessButton)
                                        }
                                    }
                                    OutlinedButton(onClick = { deleteTargetUser = member }) {
                                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(15.dp), tint = StatusDanger)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.deleteAccount, color = StatusDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )

    if (showAddOfficialPostDialog) {
        AddOrEditOfficialPostDialog(
            dialogTitle = strings.addOfficialPostButton,
            initialTitleBn = "",
            initialTitleEn = "",
            initialWing = Wing.KISHOR,
            onDismiss = { showAddOfficialPostDialog = false },
            onSave = { titleBn, titleEn, wing ->
                onUpsertCustomOfficialPost(null, titleBn, titleEn, wing)
                showAddOfficialPostDialog = false
            }
        )
    }

    editingOfficialPost?.let { post ->
        AddOrEditOfficialPostDialog(
            dialogTitle = strings.editOfficialPostTitle,
            initialTitleBn = post.titleBn,
            initialTitleEn = post.titleEn,
            initialWing = post.defaultWing,
            onDismiss = { editingOfficialPost = null },
            onSave = { titleBn, titleEn, wing ->
                onUpsertCustomOfficialPost(post.id, titleBn, titleEn, wing)
                editingOfficialPost = null
            }
        )
    }

    // Change / Multi-Assign Posts Dialog
    roleTargetUser?.let { target ->
        val isEditingSelfDirector = target.id == currentDirector.id
        var chosenBuiltInRoles by remember(target.id) {
            mutableStateOf(
                target.activeBuiltInRoles()
                    .filter { it != UserRole.STUDENT && it != UserRole.CUSTOM_OFFICIAL }
                    .toSet()
            )
        }
        var chosenCustomPosts by remember(target.id) {
            val activeIds = target.activeCustomPosts().map { it.id }.toSet()
            mutableStateOf(customOfficialPosts.filter { it.id in activeIds })
        }
        AlertDialog(
            onDismissRequest = { roleTargetUser = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${strings.changePost}: ${target.fullName}")
                    Text(
                        text = strings.multiPostSelectionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                FlowRow(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UserRole.entries
                        .filter { role ->
                            role != UserRole.CUSTOM_OFFICIAL &&
                                (role != UserRole.DIRECTOR || isEditingSelfDirector) &&
                                (!isEditingSelfDirector || role != UserRole.STUDENT)
                        }
                        .forEach { role ->
                            val isSelected = if (role == UserRole.STUDENT) {
                                chosenBuiltInRoles.isEmpty() && chosenCustomPosts.isEmpty()
                            } else {
                                role in chosenBuiltInRoles
                            }
                            val isLockedSelfDirector = isEditingSelfDirector && role == UserRole.DIRECTOR
                            FilterChip(
                                selected = isSelected,
                                enabled = !isLockedSelfDirector,
                                onClick = {
                                    if (!isLockedSelfDirector) {
                                        if (role == UserRole.STUDENT) {
                                            chosenBuiltInRoles = emptySet()
                                            chosenCustomPosts = emptyList()
                                        } else {
                                            chosenBuiltInRoles = if (role in chosenBuiltInRoles) {
                                                chosenBuiltInRoles - role
                                            } else {
                                                chosenBuiltInRoles + role
                                            }
                                        }
                                    }
                                },
                                leadingIcon = {
                                    when {
                                        isLockedSelfDirector -> Icon(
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
                                modifier = Modifier.testTag("assign_role_${role.name.lowercase()}")
                            )
                        }
                    customOfficialPosts.forEach { post ->
                        val title = if (language == AppLanguage.BN) {
                            post.titleBn.ifBlank { post.titleEn }
                        } else {
                            post.titleEn.ifBlank { post.titleBn }
                        }
                        val isSelected = chosenCustomPosts.any { it.id == post.id }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                chosenCustomPosts = if (isSelected) {
                                    chosenCustomPosts.filterNot { it.id == post.id }
                                } else {
                                    chosenCustomPosts + post
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isSelected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(title) },
                            modifier = Modifier.testTag("assign_custom_post_${post.id}")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateUserPosts(
                            target.id,
                            chosenBuiltInRoles.sortedBy { it.hierarchyRank },
                            chosenCustomPosts
                        )
                        roleTargetUser = null
                    },
                    modifier = Modifier.testTag("save_user_posts_button")
                ) { Text(strings.saveButton) }
            },
            dismissButton = {
                TextButton(onClick = { roleTargetUser = null }) { Text(strings.cancelButton) }
            }
        )
    }

    // Suspend User Dialog (3 days, 7 days, 1 month, or custom days)
    suspendTargetUser?.let { target ->
        var selectedDays by remember { mutableStateOf(3) }
        var isCustom by remember { mutableStateOf(false) }
        var customDaysText by remember { mutableStateOf("14") }
        var reason by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { suspendTargetUser = null },
            title = { Text("${strings.suspendAccount}: ${target.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = !isCustom && selectedDays == 3, onClick = { isCustom = false; selectedDays = 3 }, label = { Text(strings.suspend3Days) })
                        FilterChip(selected = !isCustom && selectedDays == 7, onClick = { isCustom = false; selectedDays = 7 }, label = { Text(strings.suspend7Days) })
                        FilterChip(selected = !isCustom && selectedDays == 30, onClick = { isCustom = false; selectedDays = 30 }, label = { Text(strings.suspend1Month) })
                        FilterChip(selected = isCustom, onClick = { isCustom = true }, label = { Text(strings.suspendCustomDays) })
                    }
                    if (isCustom) {
                        OutlinedTextField(
                            value = customDaysText,
                            onValueChange = { customDaysText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(strings.customDaysHint) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(strings.suspensionReasonHint) }
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    onClick = {
                        val days = if (isCustom) customDaysText.toIntOrNull() ?: 7 else selectedDays
                        onSuspendUser(target.id, days, reason)
                        suspendTargetUser = null
                    }
                ) { Text(strings.suspendAccount) }
            },
            dismissButton = {
                TextButton(onClick = { suspendTargetUser = null }) { Text(strings.cancelButton) }
            }
        )
    }

    // Delete Confirmation Dialog
    deleteTargetUser?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTargetUser = null },
            title = { Text(strings.confirmDeleteTitle) },
            text = { Text("${target.fullName}\n${strings.confirmDeleteMessage}") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    onClick = {
                        onDeleteUser(target.id)
                        deleteTargetUser = null
                    }
                ) { Text(strings.deleteAccount) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetUser = null }) { Text(strings.cancelButton) }
            }
        )
    }

    memberIdTargetUser?.let { target ->
        val soundEffects = LocalSoundEffects.current
        var editedId by remember(target.id) { mutableStateOf(target.memberId) }
        var showErrors by remember(target.id) { mutableStateOf(false) }
        val idMissing = showErrors && editedId.isBlank()
        AlertDialog(
            onDismissRequest = { memberIdTargetUser = null },
            title = { Text("${strings.editMemberIdButton}: ${target.fullName}") },
            text = {
                OutlinedTextField(
                    value = editedId,
                    onValueChange = { editedId = it },
                    label = { Text(strings.memberIdLabel) },
                    isError = idMissing,
                    supportingText = if (idMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_member_id_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedId.isBlank()) {
                            showErrors = true
                            soundEffects.playError()
                        } else {
                            onUpdateUserMemberId(target.id, editedId)
                            memberIdTargetUser = null
                        }
                    },
                    modifier = Modifier.testTag("admin_save_member_id_button")
                ) { Text(strings.saveButton) }
            },
            dismissButton = {
                TextButton(onClick = { memberIdTargetUser = null }) { Text(strings.cancelButton) }
            }
        )
    }

    revokeGameTargetUser?.let { target ->
        var reason by remember(target.id) { mutableStateOf(target.gameRevocationReason.orEmpty()) }
        AlertDialog(
            onDismissRequest = { revokeGameTargetUser = null },
            title = { Text("${strings.revokeGameAccessButton}: ${target.fullName}") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(strings.revokeGameReasonHint) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_revoke_game_reason_input")
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    onClick = {
                        onSetGameAccessRevoked(target.id, true, reason)
                        revokeGameTargetUser = null
                    },
                    modifier = Modifier.testTag("admin_confirm_revoke_game_button")
                ) {
                    Text(strings.revokeGameAccessButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { revokeGameTargetUser = null }) { Text(strings.cancelButton) }
            }
        )
    }
}

@Composable
fun DirectorPopupOverlay(
    popup: PopupBanner,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val title = (if (language == AppLanguage.BN) popup.titleBn else popup.titleEn)
        .ifBlank { popup.titleBn.ifBlank { popup.titleEn } }
    val message = (if (language == AppLanguage.BN) popup.messageBn else popup.messageEn)
        .ifBlank { popup.messageBn.ifBlank { popup.messageEn } }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            cornerRadius = 22.dp,
            strong = true,
            borderColor = DirectorGoldPrimary.copy(alpha = 0.75f),
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("director_popup_overlay")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = DirectorGoldPrimary
                        )
                        Text(
                            text = LocalStrings.current.appTitleShort,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DirectorGoldPrimary
                        )
                    }

                    if (popup.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = popup.imageUrl,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                        .testTag("dismiss_popup_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close popup",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun PopupManagerDialog(
    activePopup: PopupBanner?,
    onDismiss: () -> Unit,
    onPublishPopup: (
        titleBn: String,
        titleEn: String,
        msgBn: String,
        msgEn: String,
        imageUrl: String,
        isIndefinite: Boolean,
        days: Int
    ) -> Unit,
    onDisablePopup: () -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    val currentlyActive = activePopup?.isCurrentlyValid() == true

    var titleBn by remember { mutableStateOf(activePopup?.titleBn ?: "") }
    var titleEn by remember { mutableStateOf(activePopup?.titleEn ?: "") }
    var msgBn by remember { mutableStateOf(activePopup?.messageBn ?: "") }
    var msgEn by remember { mutableStateOf(activePopup?.messageEn ?: "") }
    var imageUrl by remember { mutableStateOf(activePopup?.imageUrl ?: "") }
    var isIndefinite by remember { mutableStateOf(activePopup?.isIndefinite ?: true) }
    var daysInput by remember { mutableStateOf("3") }
    var showErrors by remember { mutableStateOf(false) }
    val popupEmpty = showErrors && titleBn.isBlank() && msgBn.isBlank() && imageUrl.isBlank()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUrl = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.popupManagerTitle) },
        text = {
            Column(
                modifier = Modifier
                    .height(410.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentlyActive) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusSuccess.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.popupActiveBadge,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = StatusSuccess
                            )
                            TextButton(onClick = onDisablePopup) {
                                Text(strings.popupRemoveButton, color = StatusDanger)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.popupTitleBnLabel) },
                    isError = popupEmpty,
                    supportingText = if (popupEmpty) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text(strings.popupTitleEnLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = msgBn,
                    onValueChange = { msgBn = it },
                    label = { Text(strings.popupMessageBnLabel) },
                    isError = popupEmpty,
                    supportingText = if (popupEmpty) { { Text(strings.requiredFieldErrorHint) } } else null,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = msgEn,
                    onValueChange = { msgEn = it },
                    label = { Text(strings.popupMessageEnLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text(strings.popupImageLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = strings.popupImageLabel, modifier = Modifier.size(18.dp))
                    }
                }

                Text(
                    text = strings.popupDurationLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isIndefinite,
                        onClick = { isIndefinite = false },
                        label = { Text(strings.popupDaysOption) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isIndefinite,
                        onClick = { isIndefinite = true },
                        label = { Text(strings.popupIndefiniteOption) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!isIndefinite) {
                    OutlinedTextField(
                        value = daysInput,
                        onValueChange = { daysInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.popupDaysCountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleBn.isBlank() && msgBn.isBlank() && imageUrl.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        val days = daysInput.toIntOrNull()?.coerceAtLeast(1) ?: 3
                        onPublishPopup(titleBn, titleEn, msgBn, msgEn, imageUrl, isIndefinite, days)
                    }
                }
            ) {
                Text(strings.popupPublishButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
private fun AddOrEditOfficialPostDialog(
    dialogTitle: String,
    initialTitleBn: String,
    initialTitleEn: String,
    initialWing: Wing,
    onDismiss: () -> Unit,
    onSave: (titleBn: String, titleEn: String, defaultWing: Wing) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf(initialTitleBn) }
    var titleEn by remember { mutableStateOf(initialTitleEn) }
    var wing by remember { mutableStateOf(initialWing) }
    var showErrors by remember { mutableStateOf(false) }
    val bothMissing = showErrors && titleBn.isBlank() && titleEn.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.postTitleBnLabel) },
                    isError = bothMissing,
                    supportingText = if (bothMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("official_post_title_bn_input")
                )
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text(strings.postTitleEnLabel) },
                    isError = bothMissing,
                    supportingText = if (bothMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("official_post_title_en_input")
                )
                Text(
                    text = strings.selectWing,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Wing.entries.forEach { option ->
                        FilterChip(
                            selected = wing == option,
                            onClick = { wing = option },
                            label = { Text(strings.wingName(option)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleBn.isBlank() && titleEn.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(titleBn, titleEn, wing)
                    }
                },
                modifier = Modifier.testTag("save_official_post_button")
            ) {
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
fun SecretariatManagerDialog(
    users: List<UserAccount>,
    language: AppLanguage,
    onToggleSecretariat: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val activeMembers = remember(users) {
        users.filter { it.status == AccountStatus.ACTIVE }.sortedBy { it.highestPriorityRole.hierarchyRank }
    }
    val secretariatCount = activeMembers.count { it.isSecretariat }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(strings.manageSecretariatTitle)
                Text(
                    text = "${strings.secretariatChannelName}: $secretariatCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.manageSecretariatSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                activeMembers.forEach { member ->
                    GlassCard(
                        cornerRadius = 14.dp,
                        strong = member.isSecretariat,
                        borderColor = if (member.isSecretariat) DirectorGoldPrimary.copy(alpha = 0.6f) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoleRingAvatar(
                                name = member.fullName,
                                role = member.highestPriorityRole,
                                photoUri = member.photoUri,
                                size = 38.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(2.dp))
                                UserRoleBadgesRow(user = member, language = language)
                            }
                            Switch(
                                checked = member.isSecretariat,
                                onCheckedChange = { checked -> onToggleSecretariat(member.id, checked) },
                                modifier = Modifier.testTag("secretariat_toggle_${member.id}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
fun ProgramPrepManagerDialog(
    users: List<UserAccount>,
    language: AppLanguage,
    onInspectUser: (UserAccount) -> Unit = {},
    onToggleProgramPrep: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val activeMembers = remember(users) {
        users.filter { it.status == AccountStatus.ACTIVE }.sortedBy { it.highestPriorityRole.hierarchyRank }
    }
    val prepCount = activeMembers.count { it.isProgramPrepMember }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(strings.manageProgramPrepTitle)
                Text(
                    text = "${strings.programPrepChatTitle}: $prepCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.programPrepChatSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                activeMembers.forEach { member ->
                    GlassCard(
                        cornerRadius = 14.dp,
                        strong = member.isProgramPrepMember,
                        borderColor = if (member.isProgramPrepMember) DirectorGoldPrimary.copy(alpha = 0.6f) else null,
                        onClick = { onInspectUser(member) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoleRingAvatar(
                                name = member.fullName,
                                role = member.highestPriorityRole,
                                photoUri = member.photoUri,
                                size = 38.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(2.dp))
                                UserRoleBadgesRow(user = member, language = language)
                            }
                            Switch(
                                checked = member.isProgramPrepMember,
                                onCheckedChange = { checked -> onToggleProgramPrep(member.id, checked) },
                                modifier = Modifier.testTag("program_prep_toggle_${member.id}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}



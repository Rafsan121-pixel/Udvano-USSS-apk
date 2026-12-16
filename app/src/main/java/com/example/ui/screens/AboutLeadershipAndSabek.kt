package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CustomOfficialPost
import com.example.data.model.SabekMember
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.RoleRingAvatar
import com.example.ui.components.SabekProfileDialog
import com.example.ui.components.UserRoleBadgesRow
import com.example.ui.theme.AsstDirectorCyanPrimary
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.LocalSoundEffects
import kotlinx.coroutines.launch

@Composable
fun AboutLeadershipSliderCard(
    officials: List<UserAccount>,
    secretariatMembers: List<UserAccount>,
    customOfficialPosts: List<CustomOfficialPost>,
    language: AppLanguage,
    onInspectUser: (UserAccount) -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })

    val centralLeaders = remember(officials) {
        officials.filter { user ->
            val roles = user.activeBuiltInRoles()
            UserRole.DIRECTOR in roles || UserRole.ASSISTANT_DIRECTOR in roles || UserRole.BM_SECRETARY in roles
        }
    }

    val shishuLeaders = remember(officials, customOfficialPosts) {
        officials.filter { user ->
            val roles = user.activeBuiltInRoles()
            val customs = user.activeCustomPosts()
            UserRole.SHISHU_DIRECTOR in roles ||
                UserRole.SHISHU_ASST_DIRECTOR in roles ||
                customs.any { post ->
                    customOfficialPosts.firstOrNull { it.id == post.id }?.defaultWing == Wing.SHISHU
                }
        }
    }

    val kishorLeaders = remember(officials, customOfficialPosts) {
        officials.filter { user ->
            val roles = user.activeBuiltInRoles()
            val customs = user.activeCustomPosts()
            UserRole.KISHOR_DIRECTOR in roles ||
                UserRole.KISHOR_ASST_DIRECTOR in roles ||
                customs.any { post ->
                    (customOfficialPosts.firstOrNull { it.id == post.id }?.defaultWing ?: post.defaultWing) == Wing.KISHOR
                }
        }
    }

    GlassCard(strong = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = strings.leadershipTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.leadershipSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Top Secretariat Box with 3 circular icons
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DirectorGoldPrimary.copy(alpha = 0.10f),
                border = BorderStroke(1.2.dp, DirectorGoldPrimary.copy(alpha = 0.48f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_secretariat_block")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = DirectorGoldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.secretariatHighlightTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DirectorGoldPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top
                    ) {
                        for (slot in 0 until 3) {
                            val member = secretariatMembers.getOrNull(slot)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (member != null) {
                                            Modifier.clickable { onInspectUser(member) }
                                        } else Modifier
                                    )
                                    .padding(vertical = 4.dp)
                            ) {
                                if (member != null) {
                                    RoleRingAvatar(
                                        name = member.fullName,
                                        role = member.highestPriorityRole,
                                        photoUri = member.photoUri,
                                        size = 48.dp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = member.fullName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(DirectorGoldPrimary.copy(alpha = 0.14f))
                                            .border(1.5.dp, DirectorGoldPrimary.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PersonOutline,
                                            contentDescription = strings.secretariatHighlightTitle,
                                            tint = DirectorGoldPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.secretariatBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (secretariatMembers.size > 3) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            secretariatMembers.drop(3).forEach { extra ->
                                OfficialLeadershipRow(
                                    official = extra,
                                    language = language,
                                    onClick = { onInspectUser(extra) }
                                )
                            }
                        }
                    }
                }
            }

            // Central Leadership (Director / Assistant Director / BM Secretary)
            if (centralLeaders.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    centralLeaders.forEach { official ->
                        OfficialLeadershipRow(
                            official = official,
                            language = language,
                            onClick = { onInspectUser(official) }
                        )
                    }
                }
            }

            // Sliding Shishu Bibag (4 cyan expanding circles) <-> Kishor Bibag (4 red expanding circles)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.wingSliderHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isShishuActive = pagerState.currentPage == 0
                    val isKishorActive = pagerState.currentPage == 1

                    WingCircleIndicatorPill(
                        title = strings.wingName(Wing.SHISHU),
                        isActive = isShishuActive,
                        circleColor = AsstDirectorCyanPrimary,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slider_tab_shishu")
                    )

                    WingCircleIndicatorPill(
                        title = strings.wingName(Wing.KISHOR),
                        isActive = isKishorActive,
                        circleColor = StatusDanger,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slider_tab_kishor")
                    )
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val pageOfficials = if (page == 0) shishuLeaders else kishorLeaders
                    val accentColor = if (page == 0) AsstDirectorCyanPrimary else StatusDanger
                    val pageTitle = if (page == 0) strings.wingName(Wing.SHISHU) else strings.wingName(Wing.KISHOR)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = accentColor.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = pageTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor
                            )
                            if (pageOfficials.isEmpty()) {
                                Text(
                                    text = strings.noResultsFound,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                pageOfficials.forEach { official ->
                                    OfficialLeadershipRow(
                                        official = official,
                                        language = language,
                                        onClick = { onInspectUser(official) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WingCircleIndicatorPill(
    title: String,
    isActive: Boolean,
    circleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) circleColor.copy(alpha = 0.16f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        label = "wingPillBg"
    )
    val circleSize by animateDpAsState(
        targetValue = if (isActive) 15.dp else 9.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "wingCircleSize"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isActive) 1.6.dp else 1.dp,
            color = if (isActive) circleColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isActive) circleColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // 4 circles expanding smoothly when active
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(18.dp)
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .background(if (isActive) circleColor else circleColor.copy(alpha = 0.42f))
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficialLeadershipRow(
    official: UserAccount,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoleRingAvatar(
            name = official.fullName,
            role = official.highestPriorityRole,
            photoUri = official.photoUri,
            size = 44.dp
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = official.fullName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (official.memberId.isNotBlank()) {
                    Text(
                        text = official.memberId,
                        style = MaterialTheme.typography.labelSmall,
                        color = DirectorGoldPrimary
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            UserRoleBadgesRow(
                user = official,
                language = language
            )
        }
    }
}

@Composable
fun SabekSectionCard(
    sabekMembers: List<SabekMember>,
    isDirector: Boolean,
    onUpsertSabek: (existingId: String?, name: String, postTitle: String, mobile: String, tenure: String, note: String) -> Unit,
    onDeleteSabek: (String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSabek by remember { mutableStateOf<SabekMember?>(null) }
    var inspectingSabek by remember { mutableStateOf<SabekMember?>(null) }

    GlassCard(strong = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.HistoryEdu,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.sabekSectionTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = strings.sabekSectionSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isDirector) {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_sabek_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addSabekButton)
                    }
                }
            }

            if (sabekMembers.isEmpty()) {
                Text(
                    text = strings.noResultsFound,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                sabekMembers.forEach { sabek ->
                    val dialNumber = sabek.mobile.filter { ch -> ch.isDigit() || ch == '+' }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .clickable { inspectingSabek = sabek }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sabek.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            val meta = listOf(sabek.postTitle, sabek.tenure)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (sabek.mobile.isNotBlank()) {
                                Text(
                                    text = sabek.mobile,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (dialNumber.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialNumber")))
                                    }
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = strings.callActionLabel,
                                    tint = StatusSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (isDirector) {
                            IconButton(
                                onClick = { editingSabek = sabek },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("edit_sabek_${sabek.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = strings.editLinkButton,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSabek(sabek.id) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("delete_sabek_${sabek.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = strings.deleteMediaButton,
                                    tint = StatusDanger,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingSabek?.let { target ->
        SabekProfileDialog(
            sabek = target,
            isDirector = isDirector,
            onDismiss = { inspectingSabek = null },
            onEdit = {
                inspectingSabek = null
                editingSabek = target
            },
            onDelete = {
                inspectingSabek = null
                onDeleteSabek(target.id)
            }
        )
    }

    if (showAddDialog && isDirector) {
        AddOrEditSabekDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, post, mobile, tenure, note ->
                onUpsertSabek(null, name, post, mobile, tenure, note)
                showAddDialog = false
            }
        )
    }

    editingSabek?.let { target ->
        if (isDirector) {
            AddOrEditSabekDialog(
                initial = target,
                onDismiss = { editingSabek = null },
                onSave = { name, post, mobile, tenure, note ->
                    onUpsertSabek(target.id, name, post, mobile, tenure, note)
                    editingSabek = null
                }
            )
        }
    }
}

@Composable
private fun AddOrEditSabekDialog(
    initial: SabekMember?,
    onDismiss: () -> Unit,
    onSave: (name: String, postTitle: String, mobile: String, tenure: String, note: String) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var postTitle by remember { mutableStateOf(initial?.postTitle ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var tenure by remember { mutableStateOf(initial?.tenure ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var showErrors by remember { mutableStateOf(false) }
    val nameMissing = showErrors && name.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addSabekButton else strings.editLinkButton) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.fullName) },
                    isError = nameMissing,
                    supportingText = if (nameMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                OutlinedTextField(value = postTitle, onValueChange = { postTitle = it }, label = { Text(strings.selectPost) }, singleLine = true)
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text(strings.mobileNumber) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(value = tenure, onValueChange = { tenure = it }, label = { Text(strings.tenureLabel) }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(strings.detailsLabel) }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(name, postTitle, mobile, tenure, note)
                    }
                }
            ) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

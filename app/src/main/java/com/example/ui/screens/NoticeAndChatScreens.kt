package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.ChatChannel
import com.example.data.model.ChatMessage
import com.example.data.model.NoticeAudience
import com.example.data.model.NoticeItem
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.data.model.isPermanentDirectorEmail
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.RoleBadgePill
import com.example.ui.components.RoleRingAvatar
import com.example.ui.components.UserRoleBadgesRow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.StatusSuccess
import com.example.util.LocalSoundEffects

@Composable
fun NoticeScreen(
    notices: List<NoticeItem>,
    latestBanner: NoticeItem?,
    language: AppLanguage,
    activeUser: UserAccount,
    isDirector: Boolean,
    isOfficial: Boolean,
    onDismissBanner: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onPublishNotice: (String, String, String, String, NoticeAudience) -> Unit
) {
    val strings = LocalStrings.current
    var selectedNotice by remember { mutableStateOf<NoticeItem?>(null) }
    var showCreateNoticeDialog by remember { mutableStateOf(false) }
    var createNoticeDefaultAudience by remember { mutableStateOf(NoticeAudience.ALL) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.noticesTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (notices.any { !it.isRead }) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.markAllRead)
                        }
                    }
                }
            }

            if (isDirector) {
                item {
                    GlassCard(
                        borderColor = DirectorGoldPrimary.copy(alpha = 0.7f),
                        strong = true,
                        onClick = {
                            createNoticeDefaultAudience = NoticeAudience.OFFICIALS_ONLY
                            showCreateNoticeDialog = true
                        },
                        modifier = Modifier.testTag("director_officials_notice_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = DirectorGoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.officialsNoticeButton,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.noticeAudienceOfficialsOnly,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = strings.officialsNoticeButton,
                                tint = DirectorGoldPrimary
                            )
                        }
                    }
                }
            }

            if (latestBanner != null) {
                item {
                    AnimatedVisibility(visible = true) {
                        GlassCard(
                            borderColor = DirectorGoldPrimary,
                            strong = true,
                            onClick = {
                                onMarkRead(latestBanner.id)
                                selectedNotice = latestBanner
                                onDismissBanner()
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = DirectorGoldPrimary
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.newNoticeAlert,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DirectorGoldPrimary
                                    )
                                    Text(
                                        text = if (language == AppLanguage.BN) latestBanner.titleBn else latestBanner.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = onDismissBanner) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (!isOfficial) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = strings.viewOnlyNoticeHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            items(notices, key = { it.id }) { notice ->
                val title = if (language == AppLanguage.BN) notice.titleBn else notice.titleEn
                val body = if (language == AppLanguage.BN) notice.bodyBn else notice.bodyEn
                GlassCard(
                    strong = !notice.isRead,
                    borderColor = if (!notice.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else null,
                    onClick = {
                        onMarkRead(notice.id)
                        selectedNotice = notice
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (!notice.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                                RoleBadgePill(
                                    role = notice.authorRole,
                                    customTitle = notice.authorCustomTitle
                                )
                                if (notice.audience == NoticeAudience.OFFICIALS_ONLY) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = strings.officialsOnlyBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                                if (notice.isAutoGenerated) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = DirectorGoldPrimary.copy(alpha = 0.18f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = DirectorGoldPrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = strings.autoNoticeTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DirectorGoldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = notice.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (isOfficial) {
            FloatingActionButton(
                onClick = {
                    createNoticeDefaultAudience = NoticeAudience.ALL
                    showCreateNoticeDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 94.dp)
                    .testTag("post_notice_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.postNotice)
            }
        }
    }

    selectedNotice?.let { notice ->
        AlertDialog(
            onDismissRequest = { selectedNotice = null },
            title = {
                Text(if (language == AppLanguage.BN) notice.titleBn else notice.titleEn)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoleBadgePill(
                            role = notice.authorRole,
                            customTitle = notice.authorCustomTitle
                        )
                        Text(notice.authorName, style = MaterialTheme.typography.labelMedium)
                    }
                    if (notice.audience == NoticeAudience.OFFICIALS_ONLY) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = strings.noticeAudienceOfficialsOnly,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    Text(notice.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (language == AppLanguage.BN) notice.bodyBn else notice.bodyEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = { selectedNotice = null }) { Text("OK") }
            }
        )
    }

    if (showCreateNoticeDialog) {
        val soundEffects = LocalSoundEffects.current
        var titleBn by remember { mutableStateOf("") }
        var titleEn by remember { mutableStateOf("") }
        var bodyBn by remember { mutableStateOf("") }
        var bodyEn by remember { mutableStateOf("") }
        var showErrors by remember { mutableStateOf(false) }
        val titleMissing = showErrors && titleBn.isBlank()
        val bodyMissing = showErrors && bodyBn.isBlank()
        var selectedAudience by remember(createNoticeDefaultAudience) {
            mutableStateOf(
                if (isDirector) createNoticeDefaultAudience else NoticeAudience.ALL
            )
        }

        AlertDialog(
            onDismissRequest = { showCreateNoticeDialog = false },
            title = {
                Text(
                    if (selectedAudience == NoticeAudience.OFFICIALS_ONLY) {
                        strings.officialsNoticeButton
                    } else {
                        strings.postNotice
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isDirector) {
                        Text(
                            text = strings.noticeAudienceLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedAudience == NoticeAudience.ALL,
                                onClick = { selectedAudience = NoticeAudience.ALL },
                                label = { Text(strings.noticeAudienceAll, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("notice_audience_all")
                            )
                            FilterChip(
                                selected = selectedAudience == NoticeAudience.OFFICIALS_ONLY,
                                onClick = { selectedAudience = NoticeAudience.OFFICIALS_ONLY },
                                leadingIcon = {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text(strings.noticeAudienceOfficialsOnly, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("notice_audience_officials")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = titleBn,
                        onValueChange = { titleBn = it },
                        label = { Text("${strings.noticeHeading} (বাংলা)") },
                        isError = titleMissing,
                        supportingText = if (titleMissing) { { Text(strings.requiredFieldErrorHint) } } else null
                    )
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("${strings.noticeHeading} (EN)") })
                    OutlinedTextField(
                        value = bodyBn,
                        onValueChange = { bodyBn = it },
                        label = { Text("${strings.noticeDetails} (বাংলা)") },
                        isError = bodyMissing,
                        supportingText = if (bodyMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                        minLines = 3
                    )
                    OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("${strings.noticeDetails} (EN)") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleBn.isBlank() || bodyBn.isBlank()) {
                            showErrors = true
                            soundEffects.playError()
                        } else {
                            onPublishNotice(titleBn, titleEn, bodyBn, bodyEn, selectedAudience)
                            showCreateNoticeDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_notice_button")
                ) { Text(strings.submitButton) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateNoticeDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }
}

@Composable
fun ChatBoxScreen(
    chats: List<ChatMessage>,
    allUsers: List<UserAccount>,
    activeUser: UserAccount,
    isOfficial: Boolean,
    canManageSecretariat: Boolean,
    language: AppLanguage,
    availableChannels: List<ChatChannel>,
    effectiveChannel: ChatChannel,
    onSelectChannel: (ChatChannel) -> Unit,
    onOpenSecretariatManager: () -> Unit,
    onInspectUser: (UserAccount) -> Unit,
    onSendMessage: (ChatChannel, String, String?) -> Unit,
    onToggleReaction: (String, String) -> Unit
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    val context = LocalContext.current
    val channelChats = remember(chats, effectiveChannel) {
        chats.filter { it.effectiveChannel == effectiveChannel }
    }
    val groupMembers = remember(allUsers, effectiveChannel) {
        allUsers
            .filter { user ->
                user.status == AccountStatus.ACTIVE && when (effectiveChannel) {
                    ChatChannel.PROGRAM_PREP -> user.isProgramPrepMember ||
                        (user.role == UserRole.DIRECTOR && isPermanentDirectorEmail(user.gmail))
                    ChatChannel.SECRETARIAT -> user.isSecretariat
                    ChatChannel.SHISHU -> user.role.isOfficial || user.wing == Wing.SHISHU
                    ChatChannel.KISHOR -> user.role.isOfficial || user.wing == Wing.KISHOR
                }
            }
            .sortedBy { it.highestPriorityRole.hierarchyRank }
    }

    var showMembersTab by remember { mutableStateOf(false) }
    var messageInput by remember { mutableStateOf("") }
    var pendingAttachmentUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingAttachmentUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        GlassCard(cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.chatBoxTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${groupMembers.size} ${strings.memberListTab}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when {
                        effectiveChannel == ChatChannel.PROGRAM_PREP -> strings.programPrepChatSubtitle
                        effectiveChannel == ChatChannel.SECRETARIAT -> strings.secretariatAccessHint
                        isOfficial -> strings.chatAccessHintOfficial
                        activeUser.wing == Wing.SHISHU -> strings.chatAccessHintShishu
                        else -> strings.chatAccessHintKishor
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (availableChannels.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableChannels.forEach { channel ->
                            FilterChip(
                                selected = effectiveChannel == channel,
                                onClick = { onSelectChannel(channel) },
                                leadingIcon = if (channel == ChatChannel.SECRETARIAT || channel == ChatChannel.PROGRAM_PREP) {
                                    {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                } else null,
                                label = { Text(strings.chatChannelName(channel), maxLines = 1) },
                                modifier = Modifier.testTag("chat_channel_${channel.name.lowercase()}")
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = strings.chatChannelName(effectiveChannel),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                if (canManageSecretariat) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onOpenSecretariatManager,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_manage_secretariat_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.manageSecretariatTitle)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showMembersTab,
                        onClick = { showMembersTab = false },
                        leadingIcon = {
                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(strings.chatRoomTab) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_room_tab")
                    )
                    FilterChip(
                        selected = showMembersTab,
                        onClick = { showMembersTab = true },
                        leadingIcon = {
                            Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("${strings.memberListTab} (${groupMembers.size})") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_members_tab")
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (showMembersTab) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "${strings.membersInGroupLabel} • ${strings.chatChannelName(effectiveChannel)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                items(groupMembers, key = { it.id }) { member ->
                    val dialNumber = member.mobile.filter { ch -> ch.isDigit() || ch == '+' }
                    GlassCard(
                        cornerRadius = 16.dp,
                        strong = member.role.isOfficial,
                        onClick = { onInspectUser(member) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoleRingAvatar(
                                name = member.fullName,
                                role = member.highestPriorityRole,
                                photoUri = member.photoUri,
                                size = 44.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = member.fullName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
                                Spacer(Modifier.height(4.dp))
                                UserRoleBadgesRow(user = member, language = language)
                                if (member.isSecretariat && activeUser.isSecretariat) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = DirectorGoldPrimary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = strings.secretariatBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DirectorGoldPrimary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (member.mobile.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = member.mobile,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (dialNumber.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialNumber"))
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(StatusSuccess.copy(alpha = 0.14f))
                                        .testTag("call_member_${member.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "${strings.callMemberLabel} ${member.fullName}",
                                        tint = StatusSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(channelChats, key = { it.id }) { msg ->
                    val isMine = msg.senderId == activeUser.id
                    val senderUser = remember(allUsers, msg.senderId) {
                        allUsers.firstOrNull { it.id == msg.senderId }
                    }
                    ChatBubbleItem(
                        message = msg,
                        sender = senderUser,
                        language = language,
                        isMine = isMine,
                        glassSurface = glass.glassSurfaceStrong,
                        onInspectSender = {
                            senderUser?.let(onInspectUser)
                        },
                        onToggleReaction = { emoji -> onToggleReaction(msg.id, emoji) }
                    )
                }
            }

            if (pendingAttachmentUri != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = pendingAttachmentUri,
                        contentDescription = strings.attachImage,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { pendingAttachmentUri = null }) {
                        Text(strings.cancelButton)
                    }
                }
            }

            // Message Composer above floating bottom bar
            GlassCard(
                cornerRadius = 22.dp,
                strong = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 92.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.testTag("chat_attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = strings.attachImage,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text(strings.typeMessageHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    Spacer(Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            onSendMessage(effectiveChannel, messageInput, pendingAttachmentUri)
                            messageInput = ""
                            pendingAttachmentUri = null
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.sendButton,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    sender: UserAccount?,
    language: AppLanguage,
    isMine: Boolean,
    glassSurface: Color,
    onInspectSender: () -> Unit,
    onToggleReaction: (String) -> Unit
) {
    val quickEmojis = listOf("❤️", "👍", "🌟", "🤲")
    val avatarRole = sender?.highestPriorityRole ?: message.senderRole

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            RoleRingAvatar(
                name = message.senderName,
                role = avatarRole,
                photoUri = sender?.photoUri ?: message.senderPhotoUri,
                size = 36.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = sender != null, onClick = onInspectSender)
            )
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 285.dp),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            if (!isMine) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = sender != null, onClick = onInspectSender)
                ) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (sender != null) {
                        UserRoleBadgesRow(user = sender, language = language)
                    } else {
                        RoleBadgePill(
                            role = message.senderRole,
                            customTitle = message.senderCustomTitle
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine) 18.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 18.dp
                ),
                color = if (isMine) MaterialTheme.colorScheme.primaryContainer else glassSurface,
                border = BorderStroke(
                    1.dp,
                    if (isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            ) {
                Column(modifier = Modifier.padding(11.dp)) {
                    if (!message.attachmentUri.isNullOrBlank()) {
                        AsyncImage(
                            model = message.attachmentUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = message.timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Emoji Reactions Row
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                quickEmojis.forEach { emoji ->
                    val count = message.reactions[emoji] ?: 0
                    val active = emoji in message.myReactions
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onToggleReaction(emoji) },
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = if (count > 0) "$emoji $count" else emoji,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramPrepChatDialog(
    chats: List<ChatMessage>,
    allUsers: List<UserAccount>,
    activeUser: UserAccount,
    isDirector: Boolean,
    language: AppLanguage,
    onOpenProgramPrepManager: () -> Unit,
    onInspectUser: (UserAccount) -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    val prepMessages = remember(chats) {
        chats.filter { it.effectiveChannel == ChatChannel.PROGRAM_PREP }
    }
    val prepMembers = remember(allUsers) {
        allUsers
            .filter {
                it.status == AccountStatus.ACTIVE &&
                    (it.isProgramPrepMember || (it.role == UserRole.DIRECTOR && isPermanentDirectorEmail(it.gmail)))
            }
            .sortedBy { it.highestPriorityRole.hierarchyRank }
    }

    var showMembersTab by remember { mutableStateOf(false) }
    var messageInput by remember { mutableStateOf("") }
    var pendingAttachmentUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingAttachmentUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.programPrepChatTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = strings.programPrepChatSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isDirector) {
                    IconButton(
                        onClick = onOpenProgramPrepManager,
                        modifier = Modifier.testTag("program_prep_dialog_manage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = strings.manageProgramPrepTitle,
                            tint = DirectorGoldPrimary
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showMembersTab,
                        onClick = { showMembersTab = false },
                        label = { Text(strings.chatRoomTab) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = showMembersTab,
                        onClick = { showMembersTab = true },
                        label = { Text("${strings.memberListTab} (${prepMembers.size})") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))

                if (showMembersTab) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(prepMembers, key = { it.id }) { member ->
                            GlassCard(
                                cornerRadius = 14.dp,
                                onClick = { onInspectUser(member) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoleRingAvatar(member.fullName, member.highestPriorityRole, member.photoUri, size = 38.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        UserRoleBadgesRow(user = member, language = language)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(prepMessages, key = { it.id }) { msg ->
                            val sender = remember(allUsers, msg.senderId) {
                                allUsers.firstOrNull { it.id == msg.senderId }
                            }
                            ChatBubbleItem(
                                message = msg,
                                sender = sender,
                                language = language,
                                isMine = msg.senderId == activeUser.id,
                                glassSurface = glass.glassSurfaceStrong,
                                onInspectSender = { sender?.let(onInspectUser) },
                                onToggleReaction = { emoji -> onToggleReaction(msg.id, emoji) }
                            )
                        }
                    }

                    if (pendingAttachmentUri != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = pendingAttachmentUri,
                                contentDescription = strings.attachImage,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                            )
                            TextButton(onClick = { pendingAttachmentUri = null }) { Text(strings.cancelButton) }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = strings.attachImage, tint = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            placeholder = { Text(strings.typeMessageHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("program_prep_message_input")
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                onSendMessage(messageInput, pendingAttachmentUri)
                                messageInput = ""
                                pendingAttachmentUri = null
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("program_prep_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = strings.sendButton,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}


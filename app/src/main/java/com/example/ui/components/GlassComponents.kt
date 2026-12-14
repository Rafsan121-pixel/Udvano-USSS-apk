package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AppLanguage
import com.example.data.model.BottomTab
import com.example.data.model.MakerCornerStyle
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.i18n.LocalStrings
import com.example.ui.theme.AsstDirectorCyanPrimary
import com.example.ui.theme.AsstDirectorDeep
import com.example.ui.theme.AsstDirectorSilver
import com.example.ui.theme.DirectorGoldDeep
import com.example.ui.theme.DirectorGoldGlow
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.LocalMakerUiConfig
import com.example.ui.theme.OfficialEmeraldDeep
import com.example.ui.theme.OfficialEmeraldGlow
import com.example.ui.theme.OfficialEmeraldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudentRingBorder

@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassTokens.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(glass.backgroundStart, glass.backgroundMiddle, glass.backgroundEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbPrimary, Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.15f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbSecondary, Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.55f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = Offset(size.width * 0.88f, size.height * 0.55f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    borderColor: Color? = null,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassTokens.current
    val makerConfig = LocalMakerUiConfig.current
    val effectiveRadius = when (makerConfig.cornerStyle) {
        MakerCornerStyle.SHARP -> (cornerRadius.value * 0.45f).coerceAtLeast(8f).dp
        MakerCornerStyle.ROUNDED -> cornerRadius
        MakerCornerStyle.PILL -> (cornerRadius.value * 1.32f).coerceAtMost(32f).dp
    }
    val shape = RoundedCornerShape(effectiveRadius)
    val bgColor by animateColorAsState(
        targetValue = if (strong) glass.glassSurfaceStrong else glass.glassSurface,
        animationSpec = tween(250),
        label = "glassBg"
    )
    val effectiveBorder = borderColor ?: glass.glassBorder

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.2.dp, effectiveBorder)
    ) {
        Column(content = content)
    }
}

@Composable
fun RoleRingAvatar(
    name: String,
    role: UserRole,
    photoUri: String?,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "ringPulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val ringBrush = when (role) {
        UserRole.DIRECTOR -> Brush.linearGradient(
            listOf(DirectorGoldPrimary, DirectorGoldGlow, DirectorGoldPrimary)
        )
        UserRole.ASSISTANT_DIRECTOR -> Brush.linearGradient(
            listOf(AsstDirectorCyanPrimary, AsstDirectorSilver, AsstDirectorCyanPrimary)
        )
        UserRole.STUDENT -> Brush.linearGradient(
            listOf(StudentRingBorder.copy(alpha = 0.45f), StudentRingBorder.copy(alpha = 0.45f))
        )
        else -> Brush.linearGradient(
            listOf(OfficialEmeraldPrimary, OfficialEmeraldGlow, OfficialEmeraldPrimary)
        )
    }

    val ringWidth = when (role) {
        UserRole.DIRECTOR -> 3.dp
        UserRole.ASSISTANT_DIRECTOR -> 2.75.dp
        UserRole.STUDENT -> 1.5.dp
        else -> 2.5.dp
    }

    val badgeColor = when (role) {
        UserRole.DIRECTOR -> DirectorGoldPrimary
        UserRole.ASSISTANT_DIRECTOR -> AsstDirectorCyanPrimary
        UserRole.STUDENT -> null
        else -> OfficialEmeraldPrimary
    }

    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().toString() }
        .ifBlank { "U" }

    Box(
        modifier = modifier.size(size + 6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (role != UserRole.STUDENT) {
            Box(
                modifier = Modifier
                    .size(size + 6.dp)
                    .clip(CircleShape)
                    .background(
                        when (role) {
                            UserRole.DIRECTOR -> DirectorGoldPrimary.copy(alpha = 0.20f * glowAlpha)
                            UserRole.ASSISTANT_DIRECTOR -> AsstDirectorCyanPrimary.copy(alpha = 0.18f * glowAlpha)
                            else -> OfficialEmeraldPrimary.copy(alpha = 0.16f * glowAlpha)
                        }
                    )
            )
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(ringWidth, ringBrush, CircleShape)
                .padding(ringWidth + 1.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = (size.value * 0.34f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (badgeColor != null) {
            val emblemIcon = when (role) {
                UserRole.DIRECTOR -> Icons.Filled.Star
                UserRole.ASSISTANT_DIRECTOR -> Icons.Filled.Shield
                else -> Icons.Filled.Check
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.36f).coerceIn(16f, 24f).dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = emblemIcon,
                    contentDescription = role.name,
                    tint = Color.White,
                    modifier = Modifier.size((size.value * 0.22f).coerceIn(10f, 15f).dp)
                )
            }
        }
    }
}

@Composable
fun RoleBadgePill(
    role: UserRole,
    customTitle: String = "",
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    val (bg, fg, border) = when (role) {
        UserRole.DIRECTOR -> Triple(
            DirectorGoldPrimary.copy(alpha = if (glass.isDark) 0.22f else 0.16f),
            if (glass.isDark) DirectorGoldGlow else DirectorGoldDeep,
            DirectorGoldPrimary.copy(alpha = 0.55f)
        )
        UserRole.ASSISTANT_DIRECTOR -> Triple(
            AsstDirectorCyanPrimary.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
            if (glass.isDark) Color(0xFF67E8F9) else AsstDirectorDeep,
            AsstDirectorCyanPrimary.copy(alpha = 0.55f)
        )
        UserRole.STUDENT -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        else -> Triple(
            OfficialEmeraldPrimary.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
            if (glass.isDark) OfficialEmeraldGlow else OfficialEmeraldDeep,
            OfficialEmeraldPrimary.copy(alpha = 0.55f)
        )
    }

    val label = if (role == UserRole.CUSTOM_OFFICIAL && customTitle.isNotBlank()) {
        "✓ $customTitle"
    } else {
        strings.roleBadgeLabel(role)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserRoleBadgesRow(
    user: UserAccount,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    isPendingRequest: Boolean = false
) {
    val builtIns = if (isPendingRequest) user.requestedBuiltInRoles() else user.activeBuiltInRoles()
    val customs = if (isPendingRequest) user.requestedCustomPosts() else user.activeCustomPosts()

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        builtIns.forEach { role ->
            RoleBadgePill(role = role)
        }
        customs.forEach { post ->
            val title = if (language == AppLanguage.BN) {
                post.titleBn.ifBlank { post.titleEn }
            } else {
                post.titleEn.ifBlank { post.titleBn }
            }
            if (title.isNotBlank()) {
                RoleBadgePill(
                    role = UserRole.CUSTOM_OFFICIAL,
                    customTitle = title
                )
            }
        }
    }
}

@Composable
fun UdvabonTopHeader(
    language: AppLanguage,
    isOnline: Boolean,
    isOfficial: Boolean,
    officialInboxCount: Int,
    onToggleLanguage: () -> Unit,
    onOpenOfficialInbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = glass.glassSurfaceStrong,
        border = BorderStroke(1.2.dp, glass.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                    text = strings.orgFullName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = if (isOnline) strings.onlineSynced else strings.offlineMode,
                        tint = if (isOnline) StatusSuccess else StatusDanger,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isOnline) strings.onlineSynced else strings.offlineMode,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) StatusSuccess else StatusDanger
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isOfficial) {
                    IconButton(
                        onClick = onOpenOfficialInbox,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("official_inbox_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (officialInboxCount > 0) {
                                    Badge(containerColor = DirectorGoldPrimary) {
                                        Text(
                                            text = officialInboxCount.toString(),
                                            color = Color.White,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MarkEmailUnread,
                                contentDescription = strings.officialInbox,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Prominent বাং | EN pill toggle
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("language_toggle_pill"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "বাং",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (language == AppLanguage.BN) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (language == AppLanguage.BN)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                        Text(
                            text = "|",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "EN",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (language == AppLanguage.EN) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (language == AppLanguage.EN)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingGlassBottomBar(
    activeTab: BottomTab,
    unreadNoticeCount: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
    unreadChatCount: Int = 0,
    userPhotoUri: String? = null,
    userName: String = ""
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = glass.navBarSurface,
            border = BorderStroke(1.2.dp, glass.glassBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val items = listOf(
                    Triple(BottomTab.HOME, strings.tabHome, Icons.Filled.Home to Icons.Outlined.Home),
                    Triple(BottomTab.NOTICE, strings.tabNotice, Icons.Filled.Notifications to Icons.Outlined.Notifications),
                    Triple(BottomTab.CHAT, strings.tabChat, Icons.Filled.ChatBubble to Icons.Outlined.ChatBubbleOutline),
                    Triple(BottomTab.ABOUT, strings.tabAbout, Icons.Filled.Info to Icons.Outlined.Info),
                    Triple(BottomTab.YOU, strings.tabYou, Icons.Filled.Person to Icons.Outlined.Person)
                )

                items.forEach { (tab, label, icons) ->
                    val selected = tab == activeTab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(220),
                        label = "tabPill"
                    )
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BadgedBox(
                            badge = {
                                if (tab == BottomTab.NOTICE && unreadNoticeCount > 0) {
                                    Badge(containerColor = StatusDanger) {
                                        Text(
                                            text = unreadNoticeCount.coerceAtMost(99).toString(),
                                            color = Color.White,
                                            fontSize = 9.sp
                                        )
                                    }
                                } else if (tab == BottomTab.CHAT && unreadChatCount > 0) {
                                    Badge(containerColor = DirectorGoldPrimary) {
                                        Text(
                                            text = unreadChatCount.coerceAtMost(99).toString(),
                                            color = Color.White,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            if (tab == BottomTab.YOU && (!userPhotoUri.isNullOrBlank() || userName.isNotBlank())) {
                                val initials = userName.trim().split(" ")
                                    .filter { it.isNotBlank() }
                                    .take(1)
                                    .joinToString("") { it.first().toString() }
                                    .ifBlank { "U" }
                                Box(
                                    modifier = Modifier
                                        .size(23.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                            shape = CircleShape
                                        )
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!userPhotoUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = userPhotoUri,
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

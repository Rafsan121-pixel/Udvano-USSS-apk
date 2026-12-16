package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ContentCategory
import com.example.data.model.CustomTopicItem
import com.example.data.model.LyricItem
import com.example.data.model.MakerUiDensity
import com.example.data.model.MediaContent
import com.example.data.model.PerformanceMode
import com.example.data.model.SongSubCategory
import com.example.data.model.UserAccount
import com.example.i18n.LocalStrings
import com.example.ui.UdvabonUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.OfflineNoInternetCard
import com.example.ui.components.OfficialSocialQrSection
import com.example.ui.components.YouTubeEmbeddedCardPlayer
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.LocalMakerUiConfig
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.LocalSoundEffects

@Composable
fun HomeScreen(
    state: UdvabonUiState,
    activeUser: UserAccount,
    onSearchChange: (String) -> Unit,
    onLyricSearchChange: (String) -> Unit,
    onDramaSearchChange: (String) -> Unit,
    onSelectCategory: (ContentCategory) -> Unit,
    onSelectSubCategory: (SongSubCategory) -> Unit,
    onOpenLyricsDirectory: (Boolean) -> Unit,
    onOpenLyricDetail: (String?) -> Unit,
    onOpenDramasDirectory: (Boolean) -> Unit,
    onOpenDramaDetail: (String?) -> Unit,
    onOpenProgramPrepChat: () -> Unit,
    onOpenProgramPrepManager: () -> Unit,
    onToggleOfflineLyric: (LyricItem) -> Unit,
    onAddMediaAndLyric: (
        titleBn: String,
        titleEn: String,
        category: ContentCategory,
        subCategory: SongSubCategory,
        topicLabel: String,
        youtubeUrl: String,
        artistName: String,
        composer: String,
        performanceMode: PerformanceMode,
        lyricsText: String
    ) -> Unit,
    onUpdateMediaItem: (
        mediaId: String,
        titleBn: String,
        titleEn: String,
        category: ContentCategory,
        subCategory: SongSubCategory,
        topicLabel: String,
        youtubeUrl: String,
        artistName: String
    ) -> Unit,
    onDeleteMediaItem: (String) -> Unit,
    onAddLyricOnly: (
        titleBn: String,
        titleEn: String,
        subCategory: SongSubCategory,
        topicLabel: String,
        lyricist: String,
        composer: String,
        singer: String,
        performanceMode: PerformanceMode,
        lyricsText: String,
        youtubeUrl: String?
    ) -> Unit,
    onUpdateLyricItem: (
        lyricId: String,
        titleBn: String,
        titleEn: String,
        subCategory: SongSubCategory,
        topicLabel: String,
        lyricist: String,
        composer: String,
        singer: String,
        performanceMode: PerformanceMode,
        lyricsText: String,
        youtubeUrl: String?
    ) -> Unit,
    onAddDramaTheme: (String, String, String, String, String, String?) -> Unit,
    onUpdateDramaTheme: (String, String, String, String, String, String, String?) -> Unit,
    onDeleteDramaTheme: (String) -> Unit,
    onUpdateOrgLogo: (String) -> Unit,
    onUpdateOrgCoverPhoto: (String) -> Unit,
    onUpdateHomeLocation: (String, String) -> Unit,
    onUpdateTopicsSettings: (Map<String, String>, List<CustomTopicItem>) -> Unit,
    onRetryConnection: () -> Unit,
    onOpenFullscreenVideo: (MediaContent) -> Unit = {},
    onOpenApexGlider: () -> Unit = {}
) {
    val strings = LocalStrings.current
    var showAddMediaDialog by remember { mutableStateOf(false) }
    var showAddLyricDialog by remember { mutableStateOf(false) }
    var showAddDramaDialog by remember { mutableStateOf(false) }
    var editingLyric by remember { mutableStateOf<LyricItem?>(null) }
    var editingMedia by remember { mutableStateOf<MediaContent?>(null) }
    var deletingMedia by remember { mutableStateOf<MediaContent?>(null) }
    var editingDramaId by remember { mutableStateOf<String?>(null) }
    var showChangeLogoDialog by remember { mutableStateOf(false) }
    var showChangeCoverDialog by remember { mutableStateOf(false) }
    var showEditLocationDialog by remember { mutableStateOf(false) }
    var showTopicsEditorDialog by remember { mutableStateOf(false) }
    var selectedCustomTopic by remember { mutableStateOf<CustomTopicItem?>(null) }

    if (state.openedLyricId != null) {
        BackHandler { onOpenLyricDetail(null) }
        val lyric = state.lyrics.firstOrNull { it.id == state.openedLyricId }
            ?: state.offlineSavedLyrics.firstOrNull { it.id == state.openedLyricId }
        if (lyric != null) {
            LyricReaderScreen(
                lyric = lyric,
                language = state.language,
                isDirector = state.isDirector,
                topicOverrides = state.orgSettings.topicOverrides,
                onBack = { onOpenLyricDetail(null) },
                onToggleOffline = { onToggleOfflineLyric(lyric) },
                onEditLyric = { editingLyric = lyric }
            )
            editingLyric?.let { target ->
                EditLyricDialog(
                    lyric = target,
                    topicOverrides = state.orgSettings.topicOverrides,
                    customTopics = state.orgSettings.customTopics,
                    language = state.language,
                    onDismiss = { editingLyric = null },
                    onSave = { tBn, tEn, sub, topicLbl, lyr, comp, sgr, mode, text, yt ->
                        onUpdateLyricItem(target.id, tBn, tEn, sub, topicLbl, lyr, comp, sgr, mode, text, yt)
                        editingLyric = null
                    }
                )
            }
            return
        }
    }

    if (state.isLyricsDirectoryOpen) {
        BackHandler { onOpenLyricsDirectory(false) }
        LyricsDirectoryScreen(
            allLyrics = state.lyrics,
            offlineLyrics = state.offlineSavedLyrics,
            searchQuery = state.lyricSearchQuery,
            topicOverrides = state.orgSettings.topicOverrides,
            language = state.language,
            canAddLyric = state.canAddContentAndLyrics,
            onSearchChange = onLyricSearchChange,
            onBack = { onOpenLyricsDirectory(false) },
            onSelectLyric = { onOpenLyricDetail(it) },
            onOpenAddLyric = { showAddLyricDialog = true }
        )
        if (showAddLyricDialog) {
            AddLyricDialog(
                topicOverrides = state.orgSettings.topicOverrides,
                customTopics = state.orgSettings.customTopics,
                language = state.language,
                onDismiss = { showAddLyricDialog = false },
                onSave = { tBn, tEn, sub, topicLbl, lyr, comp, sgr, mode, text, yt ->
                    onAddLyricOnly(tBn, tEn, sub, topicLbl, lyr, comp, sgr, mode, text, yt)
                    showAddLyricDialog = false
                }
            )
        }
        return
    }

    if (state.openedDramaId != null) {
        BackHandler { onOpenDramaDetail(null) }
        val drama = state.dramas.firstOrNull { it.id == state.openedDramaId }
        if (drama != null) {
            DramaReaderScreen(
                drama = drama,
                language = state.language,
                isOnline = state.effectiveOnline,
                isDirector = state.isDirector,
                onBack = { onOpenDramaDetail(null) },
                onEditDrama = { editingDramaId = drama.id },
                onDeleteDrama = { onDeleteDramaTheme(drama.id) }
            )
            if (editingDramaId == drama.id && state.isDirector) {
                AddOrEditDramaDialog(
                    initialDrama = drama,
                    onDismiss = { editingDramaId = null },
                    onSave = { tBn, tEn, top, chars, themeBody, yt ->
                        onUpdateDramaTheme(drama.id, tBn, tEn, top, chars, themeBody, yt)
                        editingDramaId = null
                    }
                )
            }
            return
        }
    }

    if (state.isDramasDirectoryOpen) {
        BackHandler { onOpenDramasDirectory(false) }
        DramasDirectoryScreen(
            dramas = state.dramas,
            searchQuery = state.dramaSearchQuery,
            language = state.language,
            canAddDrama = state.canAddContentAndLyrics,
            onSearchChange = onDramaSearchChange,
            onBack = { onOpenDramasDirectory(false) },
            onSelectDrama = { onOpenDramaDetail(it) },
            onOpenAddDrama = { showAddDramaDialog = true }
        )
        if (showAddDramaDialog) {
            AddOrEditDramaDialog(
                onDismiss = { showAddDramaDialog = false },
                onSave = { tBn, tEn, top, chars, themeBody, yt ->
                    onAddDramaTheme(tBn, tEn, top, chars, themeBody, yt)
                    showAddDramaDialog = false
                }
            )
        }
        return
    }

    val q = state.searchQuery.trim().lowercase()
    val filteredMedia = remember(
        state.mediaItems,
        state.lyrics,
        q,
        state.selectedCategory,
        state.selectedSubCategory,
        selectedCustomTopic
    ) {
        state.mediaItems.filter { item ->
            val categoryMatch = if (selectedCustomTopic != null) {
                item.topicLabel.equals(selectedCustomTopic!!.titleBn, ignoreCase = true) ||
                    item.topicLabel.equals(selectedCustomTopic!!.titleEn, ignoreCase = true)
            } else {
                state.selectedCategory == ContentCategory.ALL || item.category == state.selectedCategory
            }
            val subMatch = selectedCustomTopic != null ||
                item.category != ContentCategory.SONG ||
                state.selectedSubCategory == SongSubCategory.ALL ||
                item.subCategory == state.selectedSubCategory
            val linkedLyric = state.lyrics.firstOrNull { it.id == item.lyricId }?.lyricsText.orEmpty()
            val queryMatch = q.isBlank() ||
                item.titleBn.lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q) ||
                item.artistName.lowercase().contains(q) ||
                item.topicLabel.lowercase().contains(q) ||
                linkedLyric.lowercase().contains(q)
            categoryMatch && subMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cover Banner + Circular Udvabon Logo + Optional Location (Director editable/removable)
            item {
                GlassCard(cornerRadius = 24.dp, strong = true) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (state.orgSettings.coverPhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = state.orgSettings.coverPhotoUrl,
                                contentDescription = strings.orgFullName,
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(id = R.drawable.img_udvabon_cover),
                                error = painterResource(id = R.drawable.img_udvabon_cover),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_udvabon_cover),
                                contentDescription = strings.orgFullName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.60f)
                                        )
                                    )
                                )
                        )

                        if (state.isDirector) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showChangeCoverDialog = true }
                                    .testTag("change_cover_button"),
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.60f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = strings.changeCoverPhoto,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.changeCoverPhoto,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(64.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(2.5.dp, DirectorGoldPrimary, CircleShape)
                                        .background(Color.White)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                ) {
                                    if (state.orgSettings.logoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = state.orgSettings.logoUrl,
                                            contentDescription = strings.orgFullName,
                                            contentScale = ContentScale.Crop,
                                            placeholder = painterResource(id = R.drawable.img_udvabon_logo),
                                            error = painterResource(id = R.drawable.img_udvabon_logo),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_udvabon_logo),
                                            contentDescription = strings.orgFullName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                if (state.isDirector) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 2.dp, y = 2.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .clickable { showChangeLogoDialog = true }
                                            .testTag("change_logo_button"),
                                        shape = CircleShape,
                                        color = DirectorGoldPrimary
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = strings.changeLogo,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state.language == AppLanguage.BN)
                                        state.orgSettings.orgNameBn else state.orgSettings.orgNameEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val locationText = if (state.language == AppLanguage.BN) {
                                    state.orgSettings.locationBn.ifBlank { state.orgSettings.locationEn }
                                } else {
                                    state.orgSettings.locationEn.ifBlank { state.orgSettings.locationBn }
                                }
                                if (locationText.isNotBlank() || state.isDirector) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (locationText.isNotBlank()) {
                                            Text(
                                                text = locationText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFFDE68A),
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        if (state.isDirector) {
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable { showEditLocationDialog = true }
                                                    .testTag("edit_home_location_button"),
                                                shape = RoundedCornerShape(50),
                                                color = Color.Black.copy(alpha = 0.50f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Edit,
                                                        contentDescription = strings.editLocationTitle,
                                                        tint = Color(0xFFFDE68A),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    if (locationText.isBlank()) {
                                                        Spacer(Modifier.width(3.dp))
                                                        Text(
                                                            text = strings.address,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFFDE68A)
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
                }
            }

            // Program Prep Entry Card (Director & Authorized Program Prep Members ONLY)
            if (state.canAccessProgramPrep) {
                item {
                    GlassCard(
                        cornerRadius = 18.dp,
                        strong = true,
                        borderColor = DirectorGoldPrimary.copy(alpha = 0.65f),
                        onClick = onOpenProgramPrepChat,
                        modifier = Modifier.testTag("home_program_prep_button")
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
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DirectorGoldPrimary.copy(alpha = 0.16f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.EventNote,
                                            contentDescription = strings.programPrepChatTitle,
                                            tint = DirectorGoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.programPrepChatTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.programPrepChatSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (state.unreadProgramPrepCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = StatusDanger
                                    ) {
                                        Text(
                                            text = state.unreadProgramPrepCount.coerceAtMost(99).toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (state.isDirector) {
                                    IconButton(
                                        onClick = onOpenProgramPrepManager,
                                        modifier = Modifier.testTag("home_manage_program_prep_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ManageAccounts,
                                            contentDescription = strings.manageProgramPrepTitle,
                                            tint = DirectorGoldPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar + Quick Buttons (Lyrics + Drama Theme side-by-side)
            item {
                val glass = LocalGlassTokens.current
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = glass.glassSurfaceStrong,
                            unfocusedContainerColor = glass.glassSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = glass.glassBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenLyricsDirectory(true) }
                                .testTag("small_lyrics_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LibraryMusic,
                                    contentDescription = strings.lyricsButton,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.lyricsButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenDramasDirectory(true) }
                                .testTag("drama_theme_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TheaterComedy,
                                    contentDescription = strings.dramaThemeButton,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.dramaThemeButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Apex Glider Offline Arcade Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenApexGlider() }
                            .testTag("home_apex_glider_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (activeUser.isGamePlayBlocked) {
                            StatusDanger.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeUser.isGamePlayBlocked) {
                                StatusDanger.copy(alpha = 0.55f)
                            } else {
                                DirectorGoldPrimary.copy(alpha = 0.55f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (activeUser.isGamePlayBlocked) {
                                            StatusDanger.copy(alpha = 0.18f)
                                        } else {
                                            DirectorGoldPrimary.copy(alpha = 0.22f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (activeUser.isGamePlayBlocked) {
                                        Icons.Filled.Block
                                    } else {
                                        Icons.Filled.FlightTakeoff
                                    },
                                    contentDescription = strings.apexGliderTitle,
                                    tint = if (activeUser.isGamePlayBlocked) StatusDanger else DirectorGoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.apexGliderTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.apexGliderSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (activeUser.isGamePlayBlocked) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = StatusDanger.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = strings.apexGliderBlockedBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = StatusDanger,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = StatusSuccess.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = DirectorGoldPrimary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (state.apexGliderBestScore > 0) {
                                                "${strings.apexGliderBestScoreLabel}: ${state.apexGliderBestScore}"
                                            } else {
                                                strings.apexGliderOfflineReady
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = StatusSuccess
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Offline / No-Internet Custom Animation Banner when offline
            if (!state.effectiveOnline) {
                item {
                    OfflineNoInternetCard(
                        onRetry = onRetryConnection,
                        onOpenOfflineLyrics = { onOpenLyricsDirectory(true) }
                    )
                }
            }

            // Category & Topic Chips (Editable by Director)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContentCategory.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCustomTopic == null && state.selectedCategory == category,
                                onClick = {
                                    selectedCustomTopic = null
                                    onSelectCategory(category)
                                },
                                label = {
                                    Text(strings.displayCategoryName(category, state.orgSettings.topicOverrides))
                                },
                                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                            )
                        }
                        state.orgSettings.customTopics.forEach { custom ->
                            val lbl = if (state.language == AppLanguage.BN) custom.titleBn else custom.titleEn
                            FilterChip(
                                selected = selectedCustomTopic?.id == custom.id,
                                onClick = {
                                    selectedCustomTopic = if (selectedCustomTopic?.id == custom.id) null else custom
                                },
                                label = { Text(lbl) },
                                modifier = Modifier.testTag("custom_topic_chip_${custom.id}")
                            )
                        }
                        if (state.isDirector) {
                            OutlinedButton(
                                onClick = { showTopicsEditorDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("edit_topics_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = strings.editTopicsButton, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.editTopicsButton, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    if (selectedCustomTopic == null &&
                        (state.selectedCategory == ContentCategory.SONG || state.selectedCategory == ContentCategory.ALL)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SongSubCategory.entries.forEach { sub ->
                                FilterChip(
                                    selected = state.selectedSubCategory == sub,
                                    onClick = { onSelectSubCategory(sub) },
                                    label = {
                                        Text(strings.displaySubCategoryName(sub, state.orgSettings.topicOverrides))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (filteredMedia.isEmpty()) {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = strings.noResultsFound,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                items(filteredMedia, key = { it.id }) { item ->
                    MediaFeedCard(
                        item = item,
                        language = state.language,
                        isOnline = state.effectiveOnline,
                        isDirector = state.isDirector,
                        topicOverrides = state.orgSettings.topicOverrides,
                        onOpenLyric = { lyricId -> onOpenLyricDetail(lyricId) },
                        onOpenOfflineLyrics = { onOpenLyricsDirectory(true) },
                        onEnterFullscreen = { onOpenFullscreenVideo(item) },
                        onEditMedia = { editingMedia = item },
                        onDeleteMedia = { deletingMedia = item }
                    )
                }
            }

            // Quick-access Official YouTube & Facebook QR Cards on Home
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.connectOnlineTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    OfficialSocialQrSection(
                        language = state.language,
                        youtubeTitle = if (state.language == AppLanguage.BN) {
                            state.orgSettings.youtubeTitleBn
                        } else {
                            state.orgSettings.youtubeTitleEn
                        },
                        youtubeUrl = state.orgSettings.youtubeChannelUrl,
                        facebookTitle = if (state.language == AppLanguage.BN) {
                            state.orgSettings.facebookTitleBn
                        } else {
                            state.orgSettings.facebookTitleEn
                        },
                        facebookUrl = state.orgSettings.facebookPageUrl,
                        customLinks = state.orgSettings.customLinks,
                        compact = true
                    )
                }
            }
        }

        if (state.canAddContentAndLyrics) {
            FloatingActionButton(
                onClick = { showAddMediaDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 94.dp)
                    .testTag("add_content_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.addContent)
            }
        }
    }

    if (showAddMediaDialog) {
        AddMediaDialog(
            topicOverrides = state.orgSettings.topicOverrides,
            customTopics = state.orgSettings.customTopics,
            language = state.language,
            onDismiss = { showAddMediaDialog = false },
            onSave = { tBn, tEn, cat, sub, topLbl, yt, artist, comp, mode, lyr ->
                onAddMediaAndLyric(tBn, tEn, cat, sub, topLbl, yt, artist, comp, mode, lyr)
                showAddMediaDialog = false
            }
        )
    }

    editingMedia?.let { media ->
        EditMediaDialog(
            media = media,
            topicOverrides = state.orgSettings.topicOverrides,
            customTopics = state.orgSettings.customTopics,
            language = state.language,
            onDismiss = { editingMedia = null },
            onSave = { tBn, tEn, cat, sub, topLbl, yt, artist ->
                onUpdateMediaItem(media.id, tBn, tEn, cat, sub, topLbl, yt, artist)
                editingMedia = null
            },
            onDelete = {
                editingMedia = null
                deletingMedia = media
            }
        )
    }

    deletingMedia?.let { media ->
        val title = if (state.language == AppLanguage.BN) media.titleBn else media.titleEn
        AlertDialog(
            onDismissRequest = { deletingMedia = null },
            title = { Text(strings.deleteMediaButton) },
            text = { Text(title) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    onClick = {
                        onDeleteMediaItem(media.id)
                        deletingMedia = null
                    }
                ) { Text(strings.deleteMediaButton) }
            },
            dismissButton = {
                TextButton(onClick = { deletingMedia = null }) { Text(strings.cancelButton) }
            }
        )
    }

    if (showEditLocationDialog && state.isDirector) {
        EditHomeLocationDialog(
            initialLocationBn = state.orgSettings.locationBn,
            initialLocationEn = state.orgSettings.locationEn,
            onDismiss = { showEditLocationDialog = false },
            onSave = { bn, en ->
                onUpdateHomeLocation(bn, en)
                showEditLocationDialog = false
            }
        )
    }

    if (showTopicsEditorDialog && state.isDirector) {
        TopicsEditorDialog(
            initialOverrides = state.orgSettings.topicOverrides,
            initialCustomTopics = state.orgSettings.customTopics,
            language = state.language,
            onDismiss = { showTopicsEditorDialog = false },
            onSave = { overrides, custom ->
                onUpdateTopicsSettings(overrides, custom)
                showTopicsEditorDialog = false
            }
        )
    }

    if (showChangeLogoDialog) {
        ChangeImageUrlOrPickerDialog(
            title = strings.changeLogo,
            subtitle = strings.pasteLogoUrlOrPick,
            currentUrl = state.orgSettings.logoUrl,
            onDismiss = { showChangeLogoDialog = false },
            onSave = { newUrl ->
                onUpdateOrgLogo(newUrl)
                showChangeLogoDialog = false
            }
        )
    }

    if (showChangeCoverDialog) {
        ChangeImageUrlOrPickerDialog(
            title = strings.changeCoverPhoto,
            subtitle = strings.pasteCoverUrlOrPick,
            currentUrl = state.orgSettings.coverPhotoUrl,
            onDismiss = { showChangeCoverDialog = false },
            onSave = { newUrl ->
                onUpdateOrgCoverPhoto(newUrl)
                showChangeCoverDialog = false
            }
        )
    }
}

@Composable
private fun MediaFeedCard(
    item: MediaContent,
    language: AppLanguage,
    isOnline: Boolean,
    isDirector: Boolean,
    topicOverrides: Map<String, String>,
    onOpenLyric: (String) -> Unit,
    onOpenOfflineLyrics: () -> Unit,
    onEnterFullscreen: () -> Unit,
    onEditMedia: () -> Unit,
    onDeleteMedia: () -> Unit
) {
    val strings = LocalStrings.current
    val makerConfig = LocalMakerUiConfig.current
    val cardPadding = when (makerConfig.density) {
        MakerUiDensity.COMPACT -> 10.dp
        MakerUiDensity.BALANCED -> 14.dp
        MakerUiDensity.SPACIOUS -> 18.dp
    }
    val title = if (language == AppLanguage.BN) item.titleBn else item.titleEn

    GlassCard {
        Column(modifier = Modifier.padding(cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    val baseCat = strings.displayCategoryName(item.category, topicOverrides)
                    val catText = when {
                        item.topicLabel.isNotBlank() -> "$baseCat • ${item.topicLabel}"
                        item.category == ContentCategory.SONG && item.subCategory != SongSubCategory.ALL ->
                            "$baseCat • ${strings.displaySubCategoryName(item.subCategory, topicOverrides)}"
                        else -> baseCat
                    }
                    Text(
                        text = catText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.artistName.isNotBlank()) {
                        Text(
                            text = item.artistName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isDirector) {
                        IconButton(
                            onClick = onEditMedia,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("edit_media_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = strings.editMediaButton,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDeleteMedia,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("delete_media_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = strings.deleteMediaButton,
                                tint = StatusDanger,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(10.dp))

            YouTubeEmbeddedCardPlayer(
                youtubeUrl = item.youtubeUrl,
                title = title,
                isOnline = isOnline,
                onOpenOfflineLyrics = onOpenOfflineLyrics,
                onEnterFullscreen = onEnterFullscreen
            )

            if (item.category == ContentCategory.SONG && item.lyricId != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onOpenLyric(item.lyricId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_lyrics_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.lyricsButton)
                }
            }
        }
    }
}

@Composable
fun LyricsDirectoryScreen(
    allLyrics: List<LyricItem>,
    offlineLyrics: List<LyricItem>,
    searchQuery: String,
    topicOverrides: Map<String, String>,
    language: AppLanguage,
    canAddLyric: Boolean,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onSelectLyric: (String) -> Unit,
    onOpenAddLyric: () -> Unit
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    var showOfflineOnly by remember { mutableStateOf(false) }
    val baseList = if (showOfflineOnly) offlineLyrics else allLyrics
    val q = searchQuery.trim().lowercase()
    val displayList = remember(baseList, q) {
        if (q.isBlank()) baseList else baseList.filter { lyric ->
            lyric.titleBn.lowercase().contains(q) ||
                lyric.titleEn.lowercase().contains(q) ||
                lyric.lyricist.lowercase().contains(q) ||
                lyric.composer.lowercase().contains(q) ||
                lyric.singer.lowercase().contains(q) ||
                lyric.topicLabel.lowercase().contains(q) ||
                lyric.lyricsText.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = strings.lyricsLibraryTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = strings.lyricsLibrarySubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canAddLyric) {
                Button(onClick = onOpenAddLyric, modifier = Modifier.testTag("add_lyric_button")) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addLyric)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchLyricsHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = glass.glassSurfaceStrong,
                unfocusedContainerColor = glass.glassSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = glass.glassBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lyrics_search_input")
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showOfflineOnly,
                onClick = { showOfflineOnly = false },
                label = { Text("${strings.allLyricsTab} (${allLyrics.size})") }
            )
            FilterChip(
                selected = showOfflineOnly,
                onClick = { showOfflineOnly = true },
                label = { Text("${strings.offlineLyricsTab} (${offlineLyrics.size})") }
            )
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (displayList.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = strings.noResultsFound,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(displayList, key = { it.id }) { lyric ->
                    GlassCard(onClick = { onSelectLyric(lyric.id) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.BN) lyric.titleBn else lyric.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    val topicLabel = lyric.topicLabel.ifBlank {
                                        strings.displaySubCategoryName(lyric.subCategory, topicOverrides)
                                    }
                                    Text(
                                        text = topicLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (lyric.isOfflineSaved) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = strings.savedOffline,
                                    tint = StatusSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LyricReaderScreen(
    lyric: LyricItem,
    language: AppLanguage,
    isDirector: Boolean,
    topicOverrides: Map<String, String>,
    onBack: () -> Unit,
    onToggleOffline: () -> Unit,
    onEditLyric: () -> Unit
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, bottom = 108.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (language == AppLanguage.BN) lyric.titleBn else lyric.titleEn,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            if (isDirector) {
                OutlinedButton(
                    onClick = onEditLyric,
                    modifier = Modifier.testTag("edit_lyric_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = strings.editLyricButton, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.editLyricButton)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        GlassCard(strong = true) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = lyric.topicLabel.ifBlank {
                                strings.displaySubCategoryName(lyric.subCategory, topicOverrides)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Button(
                        onClick = onToggleOffline,
                        modifier = Modifier.testTag("download_offline_lyric_button")
                    ) {
                        Icon(
                            imageVector = if (lyric.isOfflineSaved) Icons.Filled.CloudDone else Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (lyric.isOfflineSaved) strings.savedOffline else strings.downloadOffline)
                    }
                }

                Spacer(Modifier.height(10.dp))
                if (lyric.lyricist.isNotBlank()) {
                    Text(
                        text = "${strings.lyricistLabel}: ${lyric.lyricist}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (lyric.composer.isNotBlank()) {
                    Text(
                        text = "${strings.composerLabel}: ${lyric.composer}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (lyric.singer.isNotBlank()) {
                    val perfLabel = if (lyric.performanceMode == PerformanceMode.GROUP) {
                        strings.groupPerformanceLabel
                    } else {
                        strings.soloArtistLabel
                    }
                    Text(
                        text = "$perfLabel: ${lyric.singer}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = lyric.lyricsText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMediaDialog(
    topicOverrides: Map<String, String>,
    customTopics: List<CustomTopicItem>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        ContentCategory,
        SongSubCategory,
        String,
        String,
        String,
        String,
        PerformanceMode,
        String
    ) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ContentCategory.SONG) }
    var subCategory by remember { mutableStateOf(SongSubCategory.HAMD) }
    var topicLabel by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf("") }
    var performanceMode by remember { mutableStateOf(PerformanceMode.SOLO) }
    var lyricsText by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank()
    val urlMissing = showErrors && youtubeUrl.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addMediaTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.titleBnLabel) },
                    isError = titleMissing,
                    supportingText = if (titleMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.titleEnLabel) }, singleLine = true)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(ContentCategory.SONG, ContentCategory.DRAMA, ContentCategory.RECITATION).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(strings.displayCategoryName(cat, topicOverrides)) }
                        )
                    }
                }
                if (category == ContentCategory.SONG) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SongSubCategory.entries.filter { it != SongSubCategory.ALL }.forEach { sub ->
                            FilterChip(
                                selected = subCategory == sub,
                                onClick = { subCategory = sub },
                                label = { Text(strings.displaySubCategoryName(sub, topicOverrides)) }
                            )
                        }
                    }
                }
                if (customTopics.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        customTopics.forEach { top ->
                            val lbl = if (language == AppLanguage.BN) top.titleBn else top.titleEn
                            FilterChip(
                                selected = topicLabel == lbl,
                                onClick = { topicLabel = if (topicLabel == lbl) "" else lbl },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it },
                    label = { Text(strings.youtubeUrlLabel) },
                    isError = urlMissing,
                    supportingText = if (urlMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                if (category == ContentCategory.SONG) {
                    OutlinedTextField(value = composer, onValueChange = { composer = it }, label = { Text(strings.composerLabel) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = performanceMode == PerformanceMode.SOLO,
                            onClick = { performanceMode = PerformanceMode.SOLO },
                            label = { Text(strings.soloArtistLabel) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = performanceMode == PerformanceMode.GROUP,
                            onClick = { performanceMode = PerformanceMode.GROUP },
                            label = { Text(strings.groupPerformanceLabel) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text(strings.artistLabel) }, singleLine = true)
                if (category == ContentCategory.SONG) {
                    OutlinedTextField(
                        value = lyricsText,
                        onValueChange = { lyricsText = it },
                        label = { Text(strings.lyricsTextLabel) },
                        minLines = 4
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleBn.isBlank() || youtubeUrl.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(titleBn, titleEn, category, subCategory, topicLabel, youtubeUrl, artist, composer, performanceMode, lyricsText)
                    }
                }
            ) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddLyricDialog(
    topicOverrides: Map<String, String>,
    customTopics: List<CustomTopicItem>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, SongSubCategory, String, String, String, String, PerformanceMode, String, String?) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var subCategory by remember { mutableStateOf(SongSubCategory.HAMD) }
    var topicLabel by remember { mutableStateOf("") }
    var lyricist by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf("") }
    var singer by remember { mutableStateOf("") }
    var performanceMode by remember { mutableStateOf(PerformanceMode.SOLO) }
    var lyricsText by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank()
    val lyricsMissing = showErrors && lyricsText.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addLyric) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.titleBnLabel) },
                    isError = titleMissing,
                    supportingText = if (titleMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.titleEnLabel) }, singleLine = true)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SongSubCategory.entries.filter { it != SongSubCategory.ALL }.forEach { sub ->
                        FilterChip(
                            selected = subCategory == sub,
                            onClick = { subCategory = sub },
                            label = { Text(strings.displaySubCategoryName(sub, topicOverrides)) }
                        )
                    }
                }
                if (customTopics.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        customTopics.forEach { top ->
                            val lbl = if (language == AppLanguage.BN) top.titleBn else top.titleEn
                            FilterChip(
                                selected = topicLabel == lbl,
                                onClick = { topicLabel = if (topicLabel == lbl) "" else lbl },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = lyricist, onValueChange = { lyricist = it }, label = { Text(strings.lyricistLabel) }, singleLine = true)
                OutlinedTextField(value = composer, onValueChange = { composer = it }, label = { Text(strings.composerLabel) }, singleLine = true)
                Text(strings.performanceModeLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = performanceMode == PerformanceMode.SOLO,
                        onClick = { performanceMode = PerformanceMode.SOLO },
                        label = { Text(strings.soloArtistLabel) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = performanceMode == PerformanceMode.GROUP,
                        onClick = { performanceMode = PerformanceMode.GROUP },
                        label = { Text(strings.groupPerformanceLabel) },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = singer,
                    onValueChange = { singer = it },
                    label = {
                        Text(if (performanceMode == PerformanceMode.SOLO) strings.soloArtistLabel else strings.groupPerformanceLabel)
                    },
                    singleLine = true
                )
                OutlinedTextField(
                    value = lyricsText,
                    onValueChange = { lyricsText = it },
                    label = { Text(strings.lyricsTextLabel) },
                    isError = lyricsMissing,
                    supportingText = if (lyricsMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    minLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleBn.isBlank() || lyricsText.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(titleBn, titleEn, subCategory, topicLabel, lyricist, composer, singer, performanceMode, lyricsText, null)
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
private fun ChangeImageUrlOrPickerDialog(
    title: String,
    subtitle: String,
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val strings = LocalStrings.current
    var urlInput by remember { mutableStateOf(currentUrl) }
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) urlInput = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.selectPhoto)
                }
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Image URL / URI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(urlInput) }) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

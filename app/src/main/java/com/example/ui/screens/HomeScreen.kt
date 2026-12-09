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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.example.data.model.LyricItem
import com.example.data.model.MediaContent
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
import com.example.ui.theme.StatusSuccess

@Composable
fun HomeScreen(
    state: UdvabonUiState,
    activeUser: UserAccount,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ContentCategory) -> Unit,
    onSelectSubCategory: (SongSubCategory) -> Unit,
    onOpenLyricsDirectory: (Boolean) -> Unit,
    onOpenLyricDetail: (String?) -> Unit,
    onToggleOfflineLyric: (LyricItem) -> Unit,
    onAddMediaAndLyric: (
        titleBn: String,
        titleEn: String,
        category: ContentCategory,
        subCategory: SongSubCategory,
        youtubeUrl: String,
        artistName: String,
        lyricsText: String
    ) -> Unit,
    onAddLyricOnly: (
        titleBn: String,
        titleEn: String,
        subCategory: SongSubCategory,
        lyricist: String,
        singer: String,
        lyricsText: String,
        youtubeUrl: String?
    ) -> Unit,
    onUpdateOrgLogo: (String) -> Unit,
    onUpdateOrgCoverPhoto: (String) -> Unit,
    onRetryConnection: () -> Unit
) {
    val strings = LocalStrings.current
    var showAddMediaDialog by remember { mutableStateOf(false) }
    var showAddLyricDialog by remember { mutableStateOf(false) }
    var showChangeLogoDialog by remember { mutableStateOf(false) }
    var showChangeCoverDialog by remember { mutableStateOf(false) }

    if (state.openedLyricId != null) {
        BackHandler { onOpenLyricDetail(null) }
        val lyric = state.lyrics.firstOrNull { it.id == state.openedLyricId }
            ?: state.offlineSavedLyrics.firstOrNull { it.id == state.openedLyricId }
        if (lyric != null) {
            LyricReaderScreen(
                lyric = lyric,
                language = state.language,
                onBack = { onOpenLyricDetail(null) },
                onToggleOffline = { onToggleOfflineLyric(lyric) }
            )
            return
        }
    }

    if (state.isLyricsDirectoryOpen) {
        BackHandler { onOpenLyricsDirectory(false) }
        LyricsDirectoryScreen(
            allLyrics = state.lyrics,
            offlineLyrics = state.offlineSavedLyrics,
            language = state.language,
            canAddLyric = activeUser.role.canAddContentAndLyrics,
            onBack = { onOpenLyricsDirectory(false) },
            onSelectLyric = { onOpenLyricDetail(it) },
            onOpenAddLyric = { showAddLyricDialog = true }
        )
        if (showAddLyricDialog) {
            AddLyricDialog(
                onDismiss = { showAddLyricDialog = false },
                onSave = { tBn, tEn, sub, lyr, sgr, text, yt ->
                    onAddLyricOnly(tBn, tEn, sub, lyr, sgr, text, yt)
                    showAddLyricDialog = false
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
        state.selectedSubCategory
    ) {
        state.mediaItems.filter { item ->
            val categoryMatch = state.selectedCategory == ContentCategory.ALL || item.category == state.selectedCategory
            val subMatch = item.category != ContentCategory.SONG ||
                state.selectedSubCategory == SongSubCategory.ALL ||
                item.subCategory == state.selectedSubCategory
            val linkedLyric = state.lyrics.firstOrNull { it.id == item.lyricId }?.lyricsText.orEmpty()
            val queryMatch = q.isBlank() ||
                item.titleBn.lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q) ||
                item.artistName.lowercase().contains(q) ||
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
            // Cover Banner + Circular USSS Logo on the left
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
                                            Color.Black.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )

                        if (activeUser.role.isDirector) {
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
                                if (activeUser.role.isDirector) {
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
                                Text(
                                    text = if (state.language == AppLanguage.BN)
                                        state.orgSettings.locationBn else state.orgSettings.locationEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar + Small Lyrics Button right beside it
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val glass = LocalGlassTokens.current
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
                            .weight(1f)
                            .testTag("home_search_input")
                    )

                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenLyricsDirectory(true) }
                            .testTag("small_lyrics_button"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryMusic,
                                contentDescription = strings.lyricsButton,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = strings.lyricsButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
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

            // Category Chips (গান, নাটিকা, আবৃত্তি)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ContentCategory.entries.forEach { category ->
                            FilterChip(
                                selected = state.selectedCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text(strings.categoryName(category)) },
                                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                            )
                        }
                    }

                    if (state.selectedCategory == ContentCategory.SONG || state.selectedCategory == ContentCategory.ALL) {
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
                                    label = { Text(strings.subCategoryName(sub)) }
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
                        onOpenLyric = { lyricId -> onOpenLyricDetail(lyricId) },
                        onOpenOfflineLyrics = { onOpenLyricsDirectory(true) }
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

        if (activeUser.role.canAddContentAndLyrics) {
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
            onDismiss = { showAddMediaDialog = false },
            onSave = { tBn, tEn, cat, sub, yt, artist, lyr ->
                onAddMediaAndLyric(tBn, tEn, cat, sub, yt, artist, lyr)
                showAddMediaDialog = false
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
    onOpenLyric: (String) -> Unit,
    onOpenOfflineLyrics: () -> Unit
) {
    val strings = LocalStrings.current
    val title = if (language == AppLanguage.BN) item.titleBn else item.titleEn

    GlassCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    val catText = if (item.category == ContentCategory.SONG && item.subCategory != SongSubCategory.ALL) {
                        "${strings.categoryName(item.category)} • ${strings.subCategoryName(item.subCategory)}"
                    } else {
                        strings.categoryName(item.category)
                    }
                    Text(
                        text = catText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (item.artistName.isNotBlank()) {
                    Text(
                        text = item.artistName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                onOpenOfflineLyrics = onOpenOfflineLyrics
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
    language: AppLanguage,
    canAddLyric: Boolean,
    onBack: () -> Unit,
    onSelectLyric: (String) -> Unit,
    onOpenAddLyric: () -> Unit
) {
    val strings = LocalStrings.current
    var showOfflineOnly by remember { mutableStateOf(false) }
    val displayList = if (showOfflineOnly) offlineLyrics else allLyrics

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

        // Song Titles ONLY list (no video player)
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
                                Text(
                                    text = if (language == AppLanguage.BN) lyric.titleBn else lyric.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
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
    onBack: () -> Unit,
    onToggleOffline: () -> Unit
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
                            text = strings.subCategoryName(lyric.subCategory),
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
                if (lyric.singer.isNotBlank()) {
                    Text(
                        text = "${strings.singerLabel}: ${lyric.singer}",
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

@Composable
private fun AddMediaDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, ContentCategory, SongSubCategory, String, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ContentCategory.SONG) }
    var subCategory by remember { mutableStateOf(SongSubCategory.HAMD) }
    var youtubeUrl by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var lyricsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addMediaTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text(strings.titleBnLabel) }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.titleEnLabel) }, singleLine = true)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(ContentCategory.SONG, ContentCategory.DRAMA, ContentCategory.RECITATION).forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(strings.categoryName(cat)) })
                    }
                }
                if (category == ContentCategory.SONG) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SongSubCategory.entries.filter { it != SongSubCategory.ALL }.forEach { sub ->
                            FilterChip(selected = subCategory == sub, onClick = { subCategory = sub }, label = { Text(strings.subCategoryName(sub)) })
                        }
                    }
                }
                OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text(strings.youtubeUrlLabel) }, singleLine = true)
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
                enabled = titleBn.isNotBlank() && youtubeUrl.isNotBlank(),
                onClick = { onSave(titleBn, titleEn, category, subCategory, youtubeUrl, artist, lyricsText) }
            ) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
private fun AddLyricDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, SongSubCategory, String, String, String, String?) -> Unit
) {
    val strings = LocalStrings.current
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var subCategory by remember { mutableStateOf(SongSubCategory.HAMD) }
    var lyricist by remember { mutableStateOf("") }
    var singer by remember { mutableStateOf("") }
    var lyricsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addLyric) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text(strings.titleBnLabel) }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(strings.titleEnLabel) }, singleLine = true)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SongSubCategory.entries.filter { it != SongSubCategory.ALL }.forEach { sub ->
                        FilterChip(selected = subCategory == sub, onClick = { subCategory = sub }, label = { Text(strings.subCategoryName(sub)) })
                    }
                }
                OutlinedTextField(value = lyricist, onValueChange = { lyricist = it }, label = { Text(strings.lyricistLabel) }, singleLine = true)
                OutlinedTextField(value = singer, onValueChange = { singer = it }, label = { Text(strings.singerLabel) }, singleLine = true)
                OutlinedTextField(value = lyricsText, onValueChange = { lyricsText = it }, label = { Text(strings.lyricsTextLabel) }, minLines = 5)
            }
        },
        confirmButton = {
            Button(
                enabled = titleBn.isNotBlank() && lyricsText.isNotBlank(),
                onClick = { onSave(titleBn, titleEn, subCategory, lyricist, singer, lyricsText, null) }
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

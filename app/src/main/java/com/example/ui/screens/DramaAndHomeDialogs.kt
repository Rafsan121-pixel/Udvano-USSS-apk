package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TheaterComedy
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.ContentCategory
import com.example.data.model.CustomTopicItem
import com.example.data.model.DramaItem
import com.example.data.model.LyricItem
import com.example.data.model.MediaContent
import com.example.data.model.PerformanceMode
import com.example.data.model.SongSubCategory
import com.example.i18n.LocalStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.YouTubeEmbeddedCardPlayer
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.StatusDanger
import com.example.util.LocalSoundEffects
import java.util.UUID

@Composable
fun DramasDirectoryScreen(
    dramas: List<DramaItem>,
    searchQuery: String,
    language: AppLanguage,
    canAddDrama: Boolean,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onSelectDrama: (String) -> Unit,
    onOpenAddDrama: () -> Unit
) {
    val strings = LocalStrings.current
    val glass = LocalGlassTokens.current
    val q = searchQuery.trim().lowercase()
    val filtered = remember(dramas, q) {
        if (q.isBlank()) dramas else dramas.filter { d ->
            d.titleBn.lowercase().contains(q) ||
                d.titleEn.lowercase().contains(q) ||
                d.topic.lowercase().contains(q) ||
                d.characters.lowercase().contains(q) ||
                d.themeText.lowercase().contains(q)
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
                        text = strings.dramasLibraryTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = strings.dramasLibrarySubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canAddDrama) {
                Button(
                    onClick = onOpenAddDrama,
                    modifier = Modifier.testTag("add_drama_theme_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.dramaThemeButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchDramasHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                .testTag("dramas_search_input")
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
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
                items(filtered, key = { it.id }) { drama ->
                    val title = if (language == AppLanguage.BN) {
                        drama.titleBn.ifBlank { drama.titleEn }
                    } else {
                        drama.titleEn.ifBlank { drama.titleBn }
                    }
                    GlassCard(
                        onClick = { onSelectDrama(drama.id) },
                        modifier = Modifier.testTag("drama_card_${drama.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TheaterComedy,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                if (drama.topic.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = drama.topic,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            if (drama.characters.isNotBlank()) {
                                Text(
                                    text = "${strings.dramaCharactersLabel}: ${drama.characters}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
fun DramaReaderScreen(
    drama: DramaItem,
    language: AppLanguage,
    isOnline: Boolean,
    isDirector: Boolean,
    onBack: () -> Unit,
    onEditDrama: () -> Unit,
    onDeleteDrama: () -> Unit
) {
    val strings = LocalStrings.current
    var showConfirmDelete by remember { mutableStateOf(false) }
    val title = if (language == AppLanguage.BN) {
        drama.titleBn.ifBlank { drama.titleEn }
    } else {
        drama.titleEn.ifBlank { drama.titleBn }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, end = 14.dp, bottom = 108.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            if (isDirector) {
                IconButton(
                    onClick = onEditDrama,
                    modifier = Modifier.testTag("edit_drama_detail_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = strings.editDramaThemeButton,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { showConfirmDelete = true },
                    modifier = Modifier.testTag("delete_drama_detail_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = strings.deleteMediaButton,
                        tint = StatusDanger
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        GlassCard(strong = true) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (drama.topic.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${strings.dramaTopicLabel}: ${drama.topic}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                if (drama.characters.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.dramaCharactersLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = drama.characters,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.dramaThemeBodyLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = drama.themeText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (!drama.youtubeUrl.isNullOrBlank()) {
                    YouTubeEmbeddedCardPlayer(
                        youtubeUrl = drama.youtubeUrl,
                        title = title,
                        isOnline = isOnline,
                        onOpenOfflineLyrics = {}
                    )
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text(strings.deleteMediaButton) },
            text = { Text(title) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    onClick = {
                        showConfirmDelete = false
                        onDeleteDrama()
                    }
                ) { Text(strings.deleteMediaButton) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text(strings.cancelButton) }
            }
        )
    }
}

@Composable
fun AddOrEditDramaDialog(
    initialDrama: DramaItem? = null,
    onDismiss: () -> Unit,
    onSave: (titleBn: String, titleEn: String, topic: String, characters: String, themeText: String, youtubeUrl: String?) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf(initialDrama?.titleBn ?: "") }
    var titleEn by remember { mutableStateOf(initialDrama?.titleEn ?: "") }
    var topic by remember { mutableStateOf(initialDrama?.topic ?: "") }
    var characters by remember { mutableStateOf(initialDrama?.characters ?: "") }
    var themeText by remember { mutableStateOf(initialDrama?.themeText ?: "") }
    var youtubeUrl by remember { mutableStateOf(initialDrama?.youtubeUrl ?: "") }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank()
    val themeMissing = showErrors && themeText.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDrama == null) strings.addDramaThemeButton else strings.editDramaThemeButton) },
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
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(strings.dramaTopicLabel) }, singleLine = true)
                OutlinedTextField(value = characters, onValueChange = { characters = it }, label = { Text(strings.dramaCharactersLabel) }, minLines = 2)
                OutlinedTextField(
                    value = themeText,
                    onValueChange = { themeText = it },
                    label = { Text(strings.dramaThemeBodyLabel) },
                    isError = themeMissing,
                    supportingText = if (themeMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    minLines = 4
                )
                OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text("${strings.youtubeUrlLabel} (Optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleBn.isBlank() || themeText.isBlank()) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(titleBn, titleEn, topic, characters, themeText, youtubeUrl.takeIf { it.isNotBlank() })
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
fun EditHomeLocationDialog(
    initialLocationBn: String,
    initialLocationEn: String,
    onDismiss: () -> Unit,
    onSave: (locationBn: String, locationEn: String) -> Unit
) {
    val strings = LocalStrings.current
    var locationBn by remember { mutableStateOf(initialLocationBn) }
    var locationEn by remember { mutableStateOf(initialLocationEn) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editLocationTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = locationBn,
                    onValueChange = { locationBn = it },
                    label = { Text("${strings.address} (বাংলা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("home_location_bn_input")
                )
                OutlinedTextField(
                    value = locationEn,
                    onValueChange = { locationEn = it },
                    label = { Text("${strings.address} (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("home_location_en_input")
                )
                OutlinedButton(
                    onClick = { onSave("", "") },
                    modifier = Modifier.fillMaxWidth().testTag("remove_home_location_button")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.deleteLocationButton, color = StatusDanger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(locationBn, locationEn) },
                modifier = Modifier.testTag("save_home_location_button")
            ) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
fun TopicsEditorDialog(
    initialOverrides: Map<String, String>,
    initialCustomTopics: List<CustomTopicItem>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Map<String, String>, List<CustomTopicItem>) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    val overridesMap = remember {
        mutableStateMapOf<String, String>().apply { putAll(initialOverrides) }
    }
    var customTopics by remember { mutableStateOf(initialCustomTopics) }
    var newTopicBn by remember { mutableStateOf("") }
    var newTopicEn by remember { mutableStateOf("") }
    var newTopicScope by remember { mutableStateOf("SONG_SUB") }
    var showTopicError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.topicsManagerTitle) },
        text = {
            Column(
                modifier = Modifier
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentCategory.entries.filter { it != ContentCategory.ALL }.forEach { cat ->
                    val bnKey = "cat_${cat.name}_bn"
                    val enKey = "cat_${cat.name}_en"
                    OutlinedTextField(
                        value = overridesMap[bnKey] ?: strings.categoryName(cat),
                        onValueChange = { overridesMap[bnKey] = it },
                        label = { Text("${cat.name} (বাংলা)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = overridesMap[enKey] ?: strings.categoryName(cat),
                        onValueChange = { overridesMap[enKey] = it },
                        label = { Text("${cat.name} (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider()

                SongSubCategory.entries.filter { it != SongSubCategory.ALL }.forEach { sub ->
                    val bnKey = "sub_${sub.name}_bn"
                    val enKey = "sub_${sub.name}_en"
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = overridesMap[bnKey] ?: "",
                            onValueChange = { overridesMap[bnKey] = it },
                            placeholder = { Text(sub.name) },
                            label = { Text("${sub.name} (BN)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = overridesMap[enKey] ?: "",
                            onValueChange = { overridesMap[enKey] = it },
                            placeholder = { Text(sub.name) },
                            label = { Text("${sub.name} (EN)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider()

                customTopics.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (language == AppLanguage.BN) item.titleBn else item.titleEn} (${item.scope})",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { customTopics = customTopics.filterNot { it.id == item.id } }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.deleteMediaButton, tint = StatusDanger)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = newTopicScope == "SONG_SUB",
                        onClick = { newTopicScope = "SONG_SUB" },
                        label = { Text("Song Topic") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = newTopicScope == "MEDIA",
                        onClick = { newTopicScope = "MEDIA" },
                        label = { Text("Main Topic") },
                        modifier = Modifier.weight(1f)
                    )
                }
                val newTopicMissing = showTopicError && newTopicBn.isBlank() && newTopicEn.isBlank()
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTopicBn,
                        onValueChange = { newTopicBn = it; showTopicError = false },
                        label = { Text(strings.titleBnLabel) },
                        isError = newTopicMissing,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newTopicEn,
                        onValueChange = { newTopicEn = it; showTopicError = false },
                        label = { Text(strings.titleEnLabel) },
                        isError = newTopicMissing,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (newTopicBn.isBlank() && newTopicEn.isBlank()) {
                            showTopicError = true
                            soundEffects.playError()
                            return@OutlinedButton
                        }
                        val bn = newTopicBn.trim().ifBlank { newTopicEn.trim() }
                        val en = newTopicEn.trim().ifBlank { bn }
                        customTopics = customTopics + CustomTopicItem(
                            id = "top_${UUID.randomUUID().toString().take(8)}",
                            scope = newTopicScope,
                            titleBn = bn,
                            titleEn = en
                        )
                        newTopicBn = ""
                        newTopicEn = ""
                        showTopicError = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.addCustomTopicButton)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(overridesMap.toMap(), customTopics) }) { Text(strings.saveButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditMediaDialog(
    media: MediaContent,
    topicOverrides: Map<String, String>,
    customTopics: List<CustomTopicItem>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (titleBn: String, titleEn: String, category: ContentCategory, subCategory: SongSubCategory, topicLabel: String, youtubeUrl: String, artistName: String) -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf(media.titleBn) }
    var titleEn by remember { mutableStateOf(media.titleEn) }
    var category by remember { mutableStateOf(media.category) }
    var subCategory by remember { mutableStateOf(media.subCategory) }
    var topicLabel by remember { mutableStateOf(media.topicLabel) }
    var youtubeUrl by remember { mutableStateOf(media.youtubeUrl) }
    var artist by remember { mutableStateOf(media.artistName) }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank()
    val urlMissing = showErrors && youtubeUrl.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editMediaButton) },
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
                OutlinedTextField(value = topicLabel, onValueChange = { topicLabel = it }, label = { Text("Custom Topic (Optional)") }, singleLine = true)
                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it },
                    label = { Text(strings.youtubeUrlLabel) },
                    isError = urlMissing,
                    supportingText = if (urlMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true
                )
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text(strings.artistLabel) }, singleLine = true)

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_delete_media_button")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.deleteMediaButton, color = StatusDanger)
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
                        onSave(titleBn, titleEn, category, subCategory, topicLabel, youtubeUrl, artist)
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
fun EditLyricDialog(
    lyric: LyricItem,
    topicOverrides: Map<String, String>,
    customTopics: List<CustomTopicItem>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf(lyric.titleBn) }
    var titleEn by remember { mutableStateOf(lyric.titleEn) }
    var subCategory by remember { mutableStateOf(lyric.subCategory) }
    var topicLabel by remember { mutableStateOf(lyric.topicLabel) }
    var lyricist by remember { mutableStateOf(lyric.lyricist) }
    var composer by remember { mutableStateOf(lyric.composer) }
    var singer by remember { mutableStateOf(lyric.singer) }
    var performanceMode by remember { mutableStateOf(lyric.performanceMode) }
    var lyricsText by remember { mutableStateOf(lyric.lyricsText) }
    var youtubeUrl by remember { mutableStateOf(lyric.youtubeUrl ?: "") }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank()
    val lyricsMissing = showErrors && lyricsText.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editLyricButton) },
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
                OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text("${strings.youtubeUrlLabel} (Optional)") }, singleLine = true)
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
                        onSave(
                            titleBn,
                            titleEn,
                            subCategory,
                            topicLabel,
                            lyricist,
                            composer,
                            singer,
                            performanceMode,
                            lyricsText,
                            youtubeUrl.takeIf { it.isNotBlank() }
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

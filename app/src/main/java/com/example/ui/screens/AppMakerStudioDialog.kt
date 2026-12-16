package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import com.example.data.model.FIXED_DIRECTOR_EMAIL
import com.example.data.model.MakerCornerStyle
import com.example.data.model.MakerGlassContrast
import com.example.data.model.MakerUiConfig
import com.example.data.model.MakerUiDensity
import com.example.i18n.LocalStrings
import com.example.ui.UdvabonUiState
import com.example.util.AppSoundEffect
import com.example.util.NoticeNotifier
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppMakerStudioDialog(
    state: UdvabonUiState,
    onSelectTheme: (AppThemeOption) -> Unit,
    onUpdateMakerConfig: (MakerUiConfig) -> Unit,
    onResetMakerConfig: () -> Unit,
    onTriggerSoundPreview: (AppSoundEffect) -> Unit,
    onTriggerLocalTestNotification: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val config = state.makerUiConfig
    val isBn = state.language == AppLanguage.BN

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = strings.appMakerStudioTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = state.authenticatedEmail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(strings.makerTabCustomize, maxLines = 1) },
                        modifier = Modifier.testTag("maker_tab_customize")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(strings.makerTabDiagnostics, maxLines = 1) },
                        modifier = Modifier.testTag("maker_tab_diagnostics")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(strings.makerTabConfig, maxLines = 1) },
                        modifier = Modifier.testTag("maker_tab_config")
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = strings.makerDirectorLockNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    when (selectedTab) {
                        0 -> {
                            Text(
                                text = strings.themeSelectorTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppThemeOption.entries.forEach { opt ->
                                    FilterChip(
                                        selected = state.themeOption == opt,
                                        onClick = { onSelectTheme(opt) },
                                        label = { Text(strings.themeName(opt)) }
                                    )
                                }
                            }

                            HorizontalDivider()

                            Text(
                                text = if (isBn) "কার্ড ও লেআউট ডেনসিটি" else "Card & Layout Density",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MakerUiDensity.entries.forEach { d ->
                                    FilterChip(
                                        selected = config.density == d,
                                        onClick = { onUpdateMakerConfig(config.copy(density = d)) },
                                        label = { Text(d.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text(
                                text = if (isBn) "গ্লাস কার্ড কর্নার স্টাইল" else "Glass Card Corner Style",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MakerCornerStyle.entries.forEach { c ->
                                    FilterChip(
                                        selected = config.cornerStyle == c,
                                        onClick = { onUpdateMakerConfig(config.copy(cornerStyle = c)) },
                                        label = { Text(c.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text(
                                text = if (isBn) "গ্লাস কনট্রাস্ট লেভেল" else "Glass Surface Contrast",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MakerGlassContrast.entries.forEach { g ->
                                    FilterChip(
                                        selected = config.glassContrast == g,
                                        onClick = { onUpdateMakerConfig(config.copy(glassContrast = g)) },
                                        label = { Text(g.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            val roundedScale = ((config.fontScale * 100f).roundToInt() / 100f)
                            Text(
                                text = if (isBn) "UI টেক্সট স্কেল: ${roundedScale}x" else "UI Font Scale: ${roundedScale}x",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Slider(
                                value = config.fontScale,
                                onValueChange = { next ->
                                    onUpdateMakerConfig(config.copy(fontScale = next.coerceIn(0.85f, 1.20f)))
                                },
                                valueRange = 0.85f..1.20f,
                                steps = 6
                            )

                            OutlinedButton(
                                onClick = onResetMakerConfig,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("maker_reset_defaults_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.makerResetDefaults)
                            }
                        }

                        1 -> {
                            val audioMgr = remember(context) {
                                runCatching {
                                    context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                }.getOrNull()
                            }
                            val ringerModeStr = when (audioMgr?.ringerMode) {
                                AudioManager.RINGER_MODE_SILENT -> "Silent"
                                AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                                AudioManager.RINGER_MODE_NORMAL -> "Normal"
                                else -> "Unknown"
                            }
                            val osPermGranted = NoticeNotifier.hasNotificationPermission(context)

                            MakerDiagRow("Maker Email", state.authenticatedEmail)
                            MakerDiagRow("Fixed Director", "$FIXED_DIRECTOR_EMAIL (Locked)")
                            MakerDiagRow("Firebase UID", state.currentUserId)
                            MakerDiagRow("Network", if (state.effectiveOnline) "Online" else "Offline")
                            MakerDiagRow("Sound Toggle / Ringer", "${state.soundEffectsEnabled} / $ringerModeStr")
                            MakerDiagRow("Notifications / OS Perm", "${state.notificationsEnabled} / $osPermGranted")
                            MakerDiagRow("Unread Notices / Chats", "${state.unreadNoticeCount} / ${state.unreadChatCount}")
                            MakerDiagRow(
                                "Dataset Counts",
                                "Users ${state.users.size} • Media ${state.mediaItems.size} • Lyrics ${state.lyrics.size} • Dramas ${state.dramas.size}"
                            )

                            HorizontalDivider()
                            Text(
                                text = if (isBn) "নিরাপদ লোকাল সাউন্ড ও অ্যালার্ট টেস্ট" else "Safe Local Sound & Alert Checks",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(onClick = { onTriggerSoundPreview(AppSoundEffect.SUCCESS) }) {
                                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Success Chime")
                                }
                                OutlinedButton(onClick = { onTriggerSoundPreview(AppSoundEffect.ERROR) }) {
                                    Text("Error Tone")
                                }
                                OutlinedButton(onClick = { onTriggerSoundPreview(AppSoundEffect.CHAT_POP) }) {
                                    Text("Chat Pop")
                                }
                            }
                            OutlinedButton(
                                onClick = onTriggerLocalTestNotification,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBn) "লোকাল নোটিফিকেশন টেস্ট করুন" else "Trigger Preview Notification")
                            }
                        }

                        else -> {
                            val org = state.orgSettings
                            MakerDiagRow("Org (BN)", org.orgNameBn)
                            MakerDiagRow("Org (EN)", org.orgNameEn)
                            MakerDiagRow("Location (BN)", org.locationBn.ifBlank { "(Removed)" })
                            MakerDiagRow("Location (EN)", org.locationEn.ifBlank { "(Removed)" })
                            MakerDiagRow("Founded Year", org.foundedYear)
                            MakerDiagRow("Initial Setup Complete", org.initialSetupComplete.toString())
                            MakerDiagRow("Custom Posts / Links", "${org.customOfficialPosts.size} / ${org.customLinks.size}")
                            MakerDiagRow("Sabek Entries", org.sabekMembers.size.toString())
                            MakerDiagRow("Popup Active", (state.visiblePopup != null).toString())
                            MakerDiagRow(
                                "Apps Script Backup",
                                if (org.appsScriptWebAppUrl.isBlank()) "Not configured" else "Configured"
                            )

                            OutlinedButton(
                                onClick = {
                                    val summary = buildString {
                                        appendLine("Udvabon Maker Diagnostics")
                                        appendLine("Maker: ${state.authenticatedEmail}")
                                        appendLine("Director Lock: $FIXED_DIRECTOR_EMAIL")
                                        appendLine("Theme: ${state.themeOption.name}")
                                        appendLine("Density/Corner/Contrast: ${config.density}/${config.cornerStyle}/${config.glassContrast}")
                                        appendLine("FontScale: ${config.fontScale}")
                                        appendLine("Sound: ${state.soundEffectsEnabled}, Notifications: ${state.notificationsEnabled}")
                                        appendLine("Counts: Users=${state.users.size}, Media=${state.mediaItems.size}, Lyrics=${state.lyrics.size}, Notices=${state.notices.size}")
                                    }
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Udvabon Maker Diagnostics", summary))
                                    Toast.makeText(context, "Diagnostics copied", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBn) "ডায়াগনস্টিক রিপোর্ট কপি" else "Copy Diagnostics Summary")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.dismissAction)
            }
        }
    )
}

@Composable
private fun MakerDiagRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CustomLinkItem
import com.example.i18n.LocalStrings
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun OfficialSocialQrSection(
    language: AppLanguage,
    youtubeTitle: String,
    youtubeUrl: String,
    facebookTitle: String,
    facebookUrl: String,
    customLinks: List<CustomLinkItem> = emptyList(),
    compact: Boolean = false,
    isDirector: Boolean = false,
    onEditYoutube: (() -> Unit)? = null,
    onEditFacebook: (() -> Unit)? = null,
    onAddCustomLink: (() -> Unit)? = null,
    onEditCustomLink: ((CustomLinkItem) -> Unit)? = null,
    onDeleteCustomLink: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SocialQrCard(
            title = youtubeTitle.ifBlank { strings.udvabonTvYoutube },
            subtitle = youtubeUrl.removePrefix("https://").removePrefix("http://"),
            url = youtubeUrl,
            buttonLabel = "YouTube",
            accentColor = Color(0xFFDC2626),
            leadingIcon = Icons.Filled.PlayCircle,
            compact = compact,
            showEdit = isDirector && onEditYoutube != null,
            editLabel = strings.editLinkButton,
            editTag = "edit_youtube_link_button",
            onEdit = onEditYoutube,
            tag = "official_youtube_qr_card"
        )
        SocialQrCard(
            title = facebookTitle.ifBlank { strings.udvabonFacebook },
            subtitle = facebookUrl.removePrefix("https://").removePrefix("http://"),
            url = facebookUrl,
            buttonLabel = "Facebook",
            accentColor = Color(0xFF1877F2),
            leadingIcon = Icons.Filled.Public,
            compact = compact,
            showEdit = isDirector && onEditFacebook != null,
            editLabel = strings.editLinkButton,
            editTag = "edit_facebook_link_button",
            onEdit = onEditFacebook,
            tag = "official_facebook_qr_card"
        )

        customLinks.forEach { link ->
            val linkTitle = if (language == AppLanguage.BN) {
                link.titleBn.ifBlank { link.titleEn }
            } else {
                link.titleEn.ifBlank { link.titleBn }
            }
            SocialQrCard(
                title = linkTitle,
                subtitle = link.url.removePrefix("https://").removePrefix("http://"),
                url = link.url,
                buttonLabel = if (language == AppLanguage.BN) "খুলুন" else "Open",
                accentColor = MaterialTheme.colorScheme.primary,
                leadingIcon = Icons.Filled.Link,
                compact = compact,
                showEdit = isDirector && onEditCustomLink != null,
                editLabel = strings.editLinkButton,
                editTag = "edit_custom_link_${link.id}",
                onEdit = { onEditCustomLink?.invoke(link) },
                showDelete = isDirector && onDeleteCustomLink != null,
                deleteLabel = strings.deleteLinkButton,
                deleteTag = "delete_custom_link_${link.id}",
                onDelete = { onDeleteCustomLink?.invoke(link.id) },
                tag = "custom_link_qr_card_${link.id}"
            )
        }

        if (isDirector && onAddCustomLink != null) {
            OutlinedButton(
                onClick = onAddCustomLink,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_custom_link_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(strings.addNewLinkButton)
            }
        }
    }
}

@Composable
private fun SocialQrCard(
    title: String,
    subtitle: String,
    url: String,
    buttonLabel: String,
    accentColor: Color,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    compact: Boolean,
    showEdit: Boolean = false,
    editLabel: String = "Edit",
    editTag: String = "",
    onEdit: (() -> Unit)? = null,
    showDelete: Boolean = false,
    deleteLabel: String = "Delete",
    deleteTag: String = "",
    onDelete: (() -> Unit)? = null,
    tag: String
) {
    val context = LocalContext.current
    val qrBitmap = remember(url) { generateQrImageBitmap(url, 220) }

    GlassCard(
        cornerRadius = 18.dp,
        borderColor = accentColor.copy(alpha = 0.35f),
        onClick = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        },
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 68.dp else 84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = "$title QR",
                        modifier = Modifier.matchParentSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor,
                        modifier = Modifier.clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = buttonLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    if (showEdit && onEdit != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onEdit)
                                .testTag(editTag)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = editLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = editLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (showDelete && onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag(deleteTag)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = deleteLabel,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun generateQrImageBitmap(content: String, sizePx: Int = 220): ImageBitmap? {
    if (content.isBlank()) return null
    return runCatching {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }.asImageBitmap()
    }.getOrNull()
}

package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.SabekMember
import com.example.data.model.UserAccount
import com.example.i18n.LocalStrings
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.LocalSoundEffects

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserProfileDialog(
    user: UserAccount,
    currentUserIsDirector: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onUpdateMemberId: (userId: String, newMemberId: String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showEditIdDialog by remember { mutableStateOf(false) }

    val dialNumber = user.mobile.filter { ch -> ch.isDigit() || ch == '+' }
    val cleanFb = user.facebookLink.trim()
    val cleanEmail = user.gmail.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RoleRingAvatar(
                    name = user.fullName,
                    role = user.highestPriorityRole,
                    photoUri = user.photoUri,
                    size = 76.dp
                )
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (user.memberId.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DirectorGoldPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = user.memberId,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DirectorGoldPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (currentUserIsDirector) {
                        IconButton(
                            onClick = { showEditIdDialog = true },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("profile_edit_member_id_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = strings.editMemberIdButton,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                UserRoleBadgesRow(user = user, language = language)
                if (!user.role.isOfficial) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = strings.wingName(user.wing),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (dialNumber.isNotBlank() || cleanFb.isNotBlank() || cleanEmail.isNotBlank()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (dialNumber.isNotBlank()) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialNumber")))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                modifier = Modifier.testTag("profile_call_button")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.callActionLabel)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$dialNumber")))
                                    }
                                },
                                modifier = Modifier.testTag("profile_sms_button")
                            ) {
                                Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.messageActionLabel)
                            }
                        }
                        if (cleanFb.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val url = if (cleanFb.startsWith("http", ignoreCase = true)) {
                                        cleanFb
                                    } else {
                                        "https://facebook.com/$cleanFb"
                                    }
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                },
                                modifier = Modifier.testTag("profile_facebook_button")
                            ) {
                                Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.facebookActionLabel)
                            }
                        }
                        if (cleanEmail.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$cleanEmail")))
                                    }
                                },
                                modifier = Modifier.testTag("profile_gmail_button")
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.gmailActionLabel)
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                if (user.bloodGroup.isNotBlank()) {
                    ProfileDetailRow(strings.bloodGroupLabel, user.bloodGroup)
                }
                if (user.fatherName.isNotBlank()) {
                    ProfileDetailRow(strings.fatherName, user.fatherName)
                }
                if (user.motherName.isNotBlank()) {
                    ProfileDetailRow(strings.motherName, user.motherName)
                }
                if (user.mobile.isNotBlank()) {
                    ProfileDetailRow(strings.mobileNumber, user.mobile)
                }
                if (user.gmail.isNotBlank()) {
                    ProfileDetailRow(strings.gmail, user.gmail)
                }
                if (user.facebookLink.isNotBlank()) {
                    ProfileDetailRow(strings.facebookAccountOptional, user.facebookLink)
                }
                if (user.dateOfBirth.isNotBlank()) {
                    ProfileDetailRow(strings.dateOfBirthLabel, user.dateOfBirth)
                }
                if (user.educationalInstitution.isNotBlank()) {
                    ProfileDetailRow(strings.educationalInstitutionLabel, user.educationalInstitution)
                }
                if (user.displayPresentAddress.isNotBlank()) {
                    ProfileDetailRow(strings.presentAddressTitle, user.displayPresentAddress)
                }
                if (user.displayPermanentAddress.isNotBlank()) {
                    ProfileDetailRow(strings.permanentAddressTitle, user.displayPermanentAddress)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )

    if (showEditIdDialog && currentUserIsDirector) {
        val soundEffects = LocalSoundEffects.current
        var editedId by remember(user.id) { mutableStateOf(user.memberId) }
        var showErrors by remember { mutableStateOf(false) }
        val idMissing = showErrors && editedId.isBlank()
        AlertDialog(
            onDismissRequest = { showEditIdDialog = false },
            title = { Text("${strings.editMemberIdButton}: ${user.fullName}") },
            text = {
                OutlinedTextField(
                    value = editedId,
                    onValueChange = { editedId = it },
                    label = { Text(strings.memberIdLabel) },
                    isError = idMissing,
                    supportingText = if (idMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_member_id_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedId.isBlank()) {
                            showErrors = true
                            soundEffects.playError()
                        } else {
                            onUpdateMemberId(user.id, editedId)
                            showEditIdDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_member_id_button")
                ) { Text(strings.saveButton) }
            },
            dismissButton = {
                TextButton(onClick = { showEditIdDialog = false }) { Text(strings.cancelButton) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SabekProfileDialog(
    sabek: SabekMember,
    isDirector: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val dialNumber = sabek.mobile.filter { ch -> ch.isDigit() || ch == '+' }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = sabek.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (sabek.postTitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = sabek.postTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (sabek.tenure.isNotBlank()) {
                    ProfileDetailRow(strings.tenureLabel, sabek.tenure)
                }
                if (sabek.mobile.isNotBlank()) {
                    ProfileDetailRow(strings.mobileNumber, sabek.mobile)
                }
                if (sabek.note.isNotBlank()) {
                    Text(sabek.note, style = MaterialTheme.typography.bodyMedium)
                }
                if (dialNumber.isNotBlank()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialNumber")))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.callActionLabel)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$dialNumber")))
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.messageActionLabel)
                        }
                    }
                }
                if (isDirector) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.editLinkButton)
                        }
                        OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.deleteMediaButton, color = StatusDanger)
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
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

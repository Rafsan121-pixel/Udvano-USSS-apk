package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AboutContent
import com.example.i18n.LocalStrings
import com.example.util.LocalSoundEffects

@Composable
fun EditAboutBannerDialog(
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
        title = { Text(strings.editAboutBanner) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.pasteAboutBannerUrlOrPick, style = MaterialTheme.typography.bodySmall)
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

@Composable
fun EditAboutContentDialog(
    current: AboutContent,
    foundedYear: String,
    onDismiss: () -> Unit,
    onSave: (AboutContent) -> Unit
) {
    val strings = LocalStrings.current
    var year by remember { mutableStateOf(current.foundedYear.ifBlank { foundedYear }) }
    var genBn by remember { mutableStateOf(current.generalDescriptionBn) }
    var genEn by remember { mutableStateOf(current.generalDescriptionEn) }
    var histTitleBn by remember { mutableStateOf(current.historyTitleBn) }
    var histTitleEn by remember { mutableStateOf(current.historyTitleEn) }
    var histBodyBn by remember { mutableStateOf(current.historyBodyBn) }
    var histBodyEn by remember { mutableStateOf(current.historyBodyEn) }
    var missTitleBn by remember { mutableStateOf(current.missionTitleBn) }
    var missTitleEn by remember { mutableStateOf(current.missionTitleEn) }
    var missBodyBn by remember { mutableStateOf(current.missionBodyBn) }
    var missBodyEn by remember { mutableStateOf(current.missionBodyEn) }
    var objTitleBn by remember { mutableStateOf(current.objectivesTitleBn) }
    var objTitleEn by remember { mutableStateOf(current.objectivesTitleEn) }
    var objBodyBn by remember { mutableStateOf(current.objectivesBodyBn) }
    var objBodyEn by remember { mutableStateOf(current.objectivesBodyEn) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editAboutContent) },
        text = {
            Column(
                modifier = Modifier
                    .height(410.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text(strings.foundedYearLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genBn,
                    onValueChange = { genBn = it },
                    label = { Text(strings.generalDescriptionBnLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genEn,
                    onValueChange = { genEn = it },
                    label = { Text(strings.generalDescriptionEnLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = histTitleBn,
                    onValueChange = { histTitleBn = it },
                    label = { Text("${strings.aboutHistoryTitle} (বাংলা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = histBodyBn,
                    onValueChange = { histBodyBn = it },
                    label = { Text("${strings.aboutHistoryTitle} বিবরণ (বাংলা)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = histTitleEn,
                    onValueChange = { histTitleEn = it },
                    label = { Text("History Heading (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = histBodyEn,
                    onValueChange = { histBodyEn = it },
                    label = { Text("History Body (English)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = missTitleBn,
                    onValueChange = { missTitleBn = it },
                    label = { Text("${strings.aboutMissionTitle} (বাংলা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = missBodyBn,
                    onValueChange = { missBodyBn = it },
                    label = { Text("${strings.aboutMissionTitle} বিবরণ (বাংলা)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = missTitleEn,
                    onValueChange = { missTitleEn = it },
                    label = { Text("Mission Heading (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = missBodyEn,
                    onValueChange = { missBodyEn = it },
                    label = { Text("Mission Body (English)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objTitleBn,
                    onValueChange = { objTitleBn = it },
                    label = { Text("${strings.aboutWingsTitle} (বাংলা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objBodyBn,
                    onValueChange = { objBodyBn = it },
                    label = { Text("${strings.aboutWingsTitle} বিবরণ (বাংলা)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objTitleEn,
                    onValueChange = { objTitleEn = it },
                    label = { Text("Objectives Heading (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objBodyEn,
                    onValueChange = { objBodyEn = it },
                    label = { Text("Objectives Body (English)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AboutContent(
                            foundedYear = year.trim().ifBlank { foundedYear },
                            generalDescriptionBn = genBn.trim(),
                            generalDescriptionEn = genEn.trim(),
                            historyTitleBn = histTitleBn.trim(),
                            historyTitleEn = histTitleEn.trim(),
                            historyBodyBn = histBodyBn.trim(),
                            historyBodyEn = histBodyEn.trim(),
                            missionTitleBn = missTitleBn.trim(),
                            missionTitleEn = missTitleEn.trim(),
                            missionBodyBn = missBodyBn.trim(),
                            missionBodyEn = missBodyEn.trim(),
                            objectivesTitleBn = objTitleBn.trim(),
                            objectivesTitleEn = objTitleEn.trim(),
                            objectivesBodyBn = objBodyBn.trim(),
                            objectivesBodyEn = objBodyEn.trim()
                        )
                    )
                }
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
fun EditChannelLinkDialog(
    dialogTitle: String,
    initialTitleBn: String,
    initialTitleEn: String,
    initialUrl: String,
    onDismiss: () -> Unit,
    onSave: (titleBn: String, titleEn: String, url: String) -> Unit
) {
    val strings = LocalStrings.current
    val soundEffects = LocalSoundEffects.current
    var titleBn by remember { mutableStateOf(initialTitleBn) }
    var titleEn by remember { mutableStateOf(initialTitleEn) }
    var url by remember { mutableStateOf(initialUrl) }
    var showErrors by remember { mutableStateOf(false) }

    val titleMissing = showErrors && titleBn.isBlank() && titleEn.isBlank()
    val urlMissing = showErrors && url.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.titleBnLabel) },
                    isError = titleMissing,
                    supportingText = if (titleMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text(strings.titleEnLabel) },
                    isError = titleMissing,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(strings.linkUrlLabel) },
                    isError = urlMissing,
                    supportingText = if (urlMissing) { { Text(strings.requiredFieldErrorHint) } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (url.isBlank() || (titleBn.isBlank() && titleEn.isBlank())) {
                        showErrors = true
                        soundEffects.playError()
                    } else {
                        onSave(titleBn, titleEn, url)
                    }
                }
            ) {
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

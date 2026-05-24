package com.vclass.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vclass.app.data.model.Assignment
import com.vclass.app.viewmodel.VClassViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailSheet(
    viewModel: VClassViewModel = viewModel(),
    onDismiss: () -> Unit
) {
    val assignment by viewModel.selectedAssignment.collectAsState()
    val submissionStatus by viewModel.selectedSubmissionStatus.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (assignment == null) return

    val a = assignment!!
    val isSubmitted = submissionStatus?.lastattempt?.submission?.status == "submitted"
    val isGraded = submissionStatus?.lastattempt?.graded == true
    val canEdit = submissionStatus?.lastattempt?.canedit == true

    val canSubmit = submissionStatus?.lastattempt?.cansubmit == true
        || !isSubmitted
        || (isSubmitted && canEdit && !isGraded)

    val selectionCounter by viewModel.selectionCounter.collectAsState()
    LaunchedEffect(selectionCounter) {
        viewModel.fetchAndSyncSubmissionStatus(a.id)
    }

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                )
                cursor.moveToFirst()
                selectedFileName = cursor.getString(nameIndex) ?: "file"
            } ?: run { selectedFileName = "file_${System.currentTimeMillis()}" }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = a.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            val (statusLabel, statusColor) = when {
                isGraded -> "Graded" to MaterialTheme.colorScheme.tertiary
                isSubmitted -> "Submitted" to MaterialTheme.colorScheme.primary
                else -> "Not Submitted" to MaterialTheme.colorScheme.error
            }
            AssistChip(
                onClick = {},
                label = { Text(statusLabel) },
                colors = AssistChipDefaults.assistChipColors(labelColor = statusColor)
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            if (!a.intro.isNullOrBlank()) {
                Text(
                    "Description:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    a.intro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (canSubmit && !isGraded) {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSubmitted) "Re-submit:" else "Submit Assignment:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { filePickerLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (selectedFileName.isBlank()) "Choose File" else selectedFileName)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        selectedFileUri?.let { uri ->
                            coroutineScope.launch {
                                isSubmitting = true
                                try {
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val cacheFile = File(context.cacheDir, selectedFileName)
                                    inputStream?.use { input ->
                                        cacheFile.outputStream().use { output -> input.copyTo(output) }
                                    }
                                    val uploadResult = viewModel.repository.uploadFile(cacheFile)
                                    if (uploadResult.isSuccess) {
                                        uploadResult.getOrNull()?.let { uploaded ->
                                            val saveResult = viewModel.repository.submitAssignment(
                                                a.id, uploaded.itemid ?: 0
                                            )
                                            if (saveResult.isSuccess) {
                                                submitAndFinish(context, a, viewModel)
                                            } else {
                                                android.widget.Toast.makeText(context,
                                                    "Submit failed: ${saveResult.exceptionOrNull()?.message}",
                                                    android.widget.Toast.LENGTH_LONG).show()
                                                isSubmitting = false
                                            }
                                        } ?: run {
                                            android.widget.Toast.makeText(context,
                                                "Upload returned empty", android.widget.Toast.LENGTH_LONG).show()
                                            isSubmitting = false
                                        }
                                    } else {
                                        android.widget.Toast.makeText(context,
                                            "Upload failed: ${uploadResult.exceptionOrNull()?.message}",
                                            android.widget.Toast.LENGTH_LONG).show()
                                        isSubmitting = false
                                    }
                                    cacheFile.delete()
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context,
                                        "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                                    isSubmitting = false
                                }
                            }
                        } ?: run {
                            coroutineScope.launch {
                                isSubmitting = true
                                submitAndFinish(context, a, viewModel)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSubmitted) "Re-submitting..." else "Submitting...")
                    } else {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSubmitted) "Re-submit" else "Submit")
                    }
                }

                if (isSubmitted && canEdit) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                isSubmitting = true
                                submitAndFinish(context, a, viewModel)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Re-submit (no new file)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private suspend fun submitAndFinish(
    context: android.content.Context,
    a: Assignment,
    viewModel: VClassViewModel
) {
    val gradingResult = viewModel.repository.submitForGrading(a.id)
    if (gradingResult.isSuccess) {
        android.widget.Toast.makeText(context,
            "Assignment submitted successfully!", android.widget.Toast.LENGTH_SHORT).show()
        viewModel.selectAssignment(a)
    } else {
        android.widget.Toast.makeText(context,
            "Submit failed: ${gradingResult.exceptionOrNull()?.message}",
            android.widget.Toast.LENGTH_LONG).show()
    }
}

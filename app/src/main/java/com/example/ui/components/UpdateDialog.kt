package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.core.ApkDownloadState
import com.example.core.GitHubReleaseInfo
import java.io.File
import java.util.Locale

@Composable
fun GitHubUpdateDialog(
    release: GitHubReleaseInfo,
    downloadState: ApkDownloadState,
    onUpdateClick: () -> Unit,
    onLaterClick: () -> Unit,
    onCancelDownload: () -> Unit,
    onGrantPermissionAndInstall: (File, Long) -> Unit,
    onInstallVerifiedApk: (File) -> Unit
) {
    val isForce = release.isForceUpdate
    val canDismiss = !isForce && downloadState !is ApkDownloadState.Verifying

    AlertDialog(
        onDismissRequest = {
            if (canDismiss) {
                if (downloadState is ApkDownloadState.Downloading) onCancelDownload()
                onLaterClick()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = canDismiss,
            dismissOnClickOutside = canDismiss
        ),
        icon = {
            val icon = when (downloadState) {
                is ApkDownloadState.Failed -> Icons.Outlined.ErrorOutline
                is ApkDownloadState.Verifying,
                is ApkDownloadState.ReadyToInstall -> Icons.Outlined.VerifiedUser
                is ApkDownloadState.PermissionRequired -> Icons.Outlined.Security
                else -> Icons.Outlined.SystemUpdate
            }
            val tint = if (downloadState is ApkDownloadState.Failed) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isForce) "Required Update Available" else "Update Available",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = release.tagName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (release.apkSizeBytes > 0L) {
                        Text(
                            text = formatMegabytes(release.apkSizeBytes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isForce) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = "Required",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = release.cleanNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (downloadState) {
                    is ApkDownloadState.Idle -> Unit

                    is ApkDownloadState.Downloading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (downloadState.progress in 0f..1f) {
                                LinearProgressIndicator(
                                    progress = { downloadState.progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                            val pctText = if (downloadState.progress in 0f..1f) {
                                "${(downloadState.progress * 100).toInt()}%"
                            } else {
                                "Downloading…"
                            }
                            val sizeText = if (downloadState.totalBytes > 0L) {
                                "${formatMegabytes(downloadState.bytesRead)} / ${formatMegabytes(downloadState.totalBytes)}"
                            } else {
                                formatMegabytes(downloadState.bytesRead)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = pctText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = sizeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is ApkDownloadState.Verifying -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = "Verifying package, signing certificate & version…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is ApkDownloadState.PermissionRequired -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "To install this verified update, please allow \"Install unknown apps\" for Noor-e-Huda in system settings. Installation will continue automatically once allowed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    is ApkDownloadState.ReadyToInstall -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Update verified successfully (Build ${downloadState.versionCode}). Tap Install Now to continue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    is ApkDownloadState.Failed -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = downloadState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        dismissButton = {
            when {
                downloadState is ApkDownloadState.Downloading && !isForce -> {
                    TextButton(
                        onClick = {
                            onCancelDownload()
                            onLaterClick()
                        },
                        modifier = Modifier.testTag("update_dialog_cancel_button")
                    ) {
                        Text("Cancel")
                    }
                }
                canDismiss && downloadState !is ApkDownloadState.Downloading -> {
                    TextButton(
                        onClick = onLaterClick,
                        modifier = Modifier.testTag("update_dialog_later_button")
                    ) {
                        Text("Later")
                    }
                }
            }
        },
        confirmButton = {
            when (downloadState) {
                is ApkDownloadState.Idle -> {
                    Button(
                        onClick = onUpdateClick,
                        modifier = Modifier.testTag("update_dialog_update_button")
                    ) {
                        Text("Update")
                    }
                }
                is ApkDownloadState.Downloading,
                is ApkDownloadState.Verifying -> {
                    Button(onClick = {}, enabled = false) {
                        Text(if (downloadState is ApkDownloadState.Verifying) "Verifying…" else "Downloading…")
                    }
                }
                is ApkDownloadState.PermissionRequired -> {
                    Button(
                        onClick = {
                            onGrantPermissionAndInstall(downloadState.apkFile, downloadState.versionCode)
                        },
                        modifier = Modifier.testTag("update_dialog_allow_install_button")
                    ) {
                        Text("Allow & Install")
                    }
                }
                is ApkDownloadState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallVerifiedApk(downloadState.apkFile) },
                        modifier = Modifier.testTag("update_dialog_install_button")
                    ) {
                        Text("Install Now")
                    }
                }
                is ApkDownloadState.Failed -> {
                    Button(
                        onClick = onUpdateClick,
                        modifier = Modifier.testTag("update_dialog_retry_button")
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    )
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

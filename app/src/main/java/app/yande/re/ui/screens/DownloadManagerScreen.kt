package app.yande.re.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.yande.re.model.DownloadRecord
import app.yande.re.ui.theme.AppRadius
import app.yande.re.ui.theme.AppSpacing
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadManagerSheet(
    downloads: List<DownloadRecord>,
    onDismiss: () -> Unit,
    onCancel: (DownloadRecord) -> Unit,
    onRemove: (DownloadRecord) -> Unit,
    onRetry: (DownloadRecord) -> Unit,
    onOpen: (DownloadRecord) -> Unit,
    onClearFinished: () -> Unit
) {
    // Strictly a sheet, never a route: it mounts over the current tab and
    // every exit path (drag down, scrim tap, back, close button) funnels
    // through onDismiss, which clears the bottom-nav selected state.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        shape = RoundedCornerShape(
            topStart = AppRadius.ExtraLarge,
            topEnd = AppRadius.ExtraLarge
        ),
        dragHandle = { BottomSheetDefaults.DragHandle(modifier = Modifier.padding(vertical = AppSpacing.Small)) }
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.Large, vertical = AppSpacing.Small),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Download Manager", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (downloads.isNotEmpty()) {
                    TextButton(onClick = onClearFinished) { Text("Clear finished") }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close downloads")
                }
            }
            if (downloads.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Small),
                        modifier = Modifier.padding(AppSpacing.ExtraLarge)
                    ) {
                        Icon(
                            Icons.Filled.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text("No downloads yet", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Downloads you start from a post will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(AppSpacing.ExtraLarge))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Small),
                    modifier = Modifier.padding(bottom = AppSpacing.ExtraLarge)
                ) {
                    items(downloads, key = { it.downloadId }) { record ->
                        DownloadRow(record, onCancel, onRemove, onRetry, onOpen)
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    record: DownloadRecord,
    onCancel: (DownloadRecord) -> Unit,
    onRemove: (DownloadRecord) -> Unit,
    onRetry: (DownloadRecord) -> Unit,
    onOpen: (DownloadRecord) -> Unit
) {
    // Tonal card on the sheet's containerLow surface: grouped, borderless.
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.large) {
        Row(modifier = Modifier.fillMaxWidth().padding(AppSpacing.Medium), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Medium), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = record.thumbnailUrl,
                contentDescription = record.title,
                modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(record.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(record.fileName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(statusLabel(record), style = MaterialTheme.typography.labelMedium, color = statusColor(record))
                if (record.status in setOf("queued", "downloading", "paused")) {
                    val progress = if (record.sizeBytes > 0) record.downloadedBytes.toFloat() / record.sizeBytes.toFloat() else null
                    if (progress != null) LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    else LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (record.reason.isNotBlank() && record.status in setOf("failed", "paused", "cancelled")) {
                    Text(record.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (record.status) {
                    "completed" -> {
                        IconButton(onClick = { onOpen(record) }) { Icon(Icons.Filled.OpenInNew, contentDescription = "Open") }
                        IconButton(onClick = { onRemove(record) }) { Icon(Icons.Filled.Delete, contentDescription = "Remove") }
                    }
                    "failed", "cancelled" -> {
                        IconButton(onClick = { onRetry(record) }) { Icon(Icons.Filled.Refresh, contentDescription = "Retry") }
                        IconButton(onClick = { onRemove(record) }) { Icon(Icons.Filled.Delete, contentDescription = "Remove") }
                    }
                    else -> {
                        IconButton(onClick = { onCancel(record) }) { Icon(Icons.Filled.Cancel, contentDescription = "Cancel") }
                    }
                }
            }
        }
    }
}

@Composable
private fun statusColor(record: DownloadRecord) = when (record.status) {
    "completed" -> MaterialTheme.colorScheme.primary
    "failed" -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun statusLabel(record: DownloadRecord): String {
    val size = formatBytes(record.downloadedBytes, record.sizeBytes)
    return when (record.status) {
        "queued" -> "Queued"
        "downloading" -> if (size.isNotBlank()) "Downloading $size" else "Downloading"
        "paused" -> if (size.isNotBlank()) "Paused $size" else "Paused"
        "completed" -> if (record.sizeBytes > 0) "Completed ${formatSingle(record.sizeBytes)}" else "Completed"
        "failed" -> "Failed"
        "cancelled" -> "Cancelled"
        else -> record.status.replaceFirstChar { it.uppercase() }
    }
}

private fun formatBytes(downloaded: Long, total: Long): String {
    if (total > 0) return "${formatSingle(downloaded)} / ${formatSingle(total)}"
    if (downloaded > 0) return formatSingle(downloaded)
    return ""
}

private fun formatSingle(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024
    val gb = mb * 1024
    return when {
        bytes >= gb -> String.format("%.1f GB", bytes / gb)
        bytes >= mb -> String.format("%.1f MB", bytes / mb)
        bytes >= kb -> String.format("%.1f KB", bytes / kb)
        else -> "$bytes B"
    }
}

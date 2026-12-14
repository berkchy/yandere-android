package app.yande.re.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.yande.re.data.local.UserSettings
import app.yande.re.ui.theme.AppRadius
import app.yande.re.ui.theme.AppSpacing

/**
 * Shared Settings sheet, hosted above the tab scaffold so the gear in
 * either tab's top bar opens the exact same sheet (grouped tonal cards
 * on the deep surfaceContainerLow sheet surface).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDownloadFolderChange: (String) -> Unit,
    onWifiOnlyDownloadsChange: (Boolean) -> Unit,
    onFilenamePatternChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        shape = RoundedCornerShape(topStart = AppRadius.ExtraLarge, topEnd = AppRadius.ExtraLarge),
        dragHandle = { BottomSheetDefaults.DragHandle(modifier = Modifier.padding(vertical = AppSpacing.Small)) }
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.Large, vertical = AppSpacing.Small)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)
        ) {
            Text("Settings", style = MaterialTheme.typography.titleMedium)
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(horizontal = AppSpacing.Medium, vertical = AppSpacing.Small)) {
                    SettingRow("Dark mode", "Use dark theme", settings.darkMode, onToggleDarkMode)
                    SettingRow("Dynamic color", "Use Material You colors on Android 12+", settings.dynamicColor, onToggleDynamicColor)
                }
            }
            Text("Downloads", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(AppSpacing.Medium), verticalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                    OutlinedTextField(
                        value = settings.downloadFolder,
                        onValueChange = onDownloadFolderChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        label = { Text("Download subfolder") },
                        placeholder = { Text("Pictures/YandeM3") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )
                    SettingRow("Wi-Fi only downloads", "Allow downloads only on Wi-Fi", settings.wifiOnlyDownloads, onWifiOnlyDownloadsChange)
                    Text("Filename pattern", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Small)) {
                        FilterChip(selected = settings.filenamePattern == "post_id", onClick = { onFilenamePatternChange("post_id") }, label = { Text("Post ID") }, shape = MaterialTheme.shapes.medium)
                        FilterChip(selected = settings.filenamePattern == "yande_id_md5", onClick = { onFilenamePatternChange("yande_id_md5") }, label = { Text("yande_<id>_<hash>") }, shape = MaterialTheme.shapes.medium)
                    }
                }
            }
            Spacer(Modifier.height(AppSpacing.Medium))
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.Small), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

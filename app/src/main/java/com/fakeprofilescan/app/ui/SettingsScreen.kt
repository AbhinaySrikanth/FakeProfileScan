package com.fakeprofilescan.app.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fakeprofilescan.app.AppViewModel
import com.fakeprofilescan.app.BuildConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val s = vm.settings.state()
    val hasHistory = vm.history.state().isNotEmpty()
    val ctx = LocalContext.current
    var url by remember(s.apiUrl) { mutableStateOf(s.apiUrl) }
    var justSaved by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val urlOk = url.isBlank() || url.startsWith("https://") || (BuildConfig.DEBUG && url.startsWith("http://"))

    ScreenColumn(title = "Settings") {
        Section("Privacy") {
            ToggleRow("Keep username with saved results", "Off by default. When off, history shows only date and risk level.", s.storeHandle) { vm.updateSettings(s.copy(storeHandle = it)) }
            Text("Keep history for", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "7 days", 30 to "30 days", 90 to "90 days", 0 to "Until I delete").forEach { (d, l) ->
                    AppChip(l, s.retentionDays == d, { vm.updateSettings(s.copy(retentionDays = d)) })
                }
            }
            Notice(AppIcons.Lock, "Form details are sent to the server only to compute the score and are not stored by it. For the bio, only its length is sent, never the text.")
            Column {
                ActionRow("Export history", AppIcons.Export, {
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_TEXT, vm.exportJson()), null))
                }, enabled = hasHistory, trailing = null)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ActionRow("Delete all history", AppIcons.Trash, { confirmClear = true }, destructive = true, enabled = hasHistory, trailing = null)
            }
            if (!hasHistory) Text("Nothing to export or delete yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Section("Server", AppIcons.Server) {
            OutlinedTextField(
                url, { url = it; justSaved = false }, label = { Text("Server address") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                isError = !urlOk, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                trailingIcon = if (urlOk) null else {
                    { Icon(AppIcons.Alert, contentDescription = null) }
                },
                supportingText = {
                    Text(
                        if (!urlOk) "Must start with https://"
                        else "HTTPS address of your Fake Profile Scan API." + if (BuildConfig.DEBUG) " HTTP works in debug builds only." else "",
                    )
                },
            )
            AppButton(
                "Save address", { vm.updateSettings(s.copy(apiUrl = url.trim())); justSaved = true },
                style = AppButtonStyle.Secondary, enabled = urlOk && url.trim() != s.apiUrl,
            )
            AnimatedVisibility(justSaved) {
                Row(
                    Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("Saved", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Section("About") {
            Text("Fake Profile Scan ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyLarge)
            Text("You type in what you see on a profile. Fake Profile Scan does not read Instagram, prove that an account is fake or report anyone. " +
                "Not affiliated with Instagram or Meta.", style = MaterialTheme.typography.bodyMedium)
            Text("College team project, 2024. Code by Abhinay Srikanth K.", style = MaterialTheme.typography.bodyMedium)
        }
    }

    if (confirmClear) AppDialog(
        "Delete all history?", "This permanently removes every saved assessment and note from this device.", "Delete",
        onConfirm = { confirmClear = false; vm.clearHistory() }, onDismiss = { confirmClear = false },
    )
}

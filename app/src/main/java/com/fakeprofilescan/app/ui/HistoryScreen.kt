package com.fakeprofilescan.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fakeprofilescan.app.AppViewModel
import com.fakeprofilescan.app.data.Band

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(vm: AppViewModel, onOpen: (String) -> Unit) {
    val all = vm.history.state()
    var filter by rememberSaveable { mutableStateOf<Band?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var decision by rememberSaveable { mutableStateOf<String?>(null) }
    val shown = all.filter { (filter == null || it.band == filter) && (decision == null || it.decision == decision) && (query.isBlank() || it.handle?.contains(query.trim(), true) == true || it.note.contains(query.trim(), true)) }
    val listState = rememberLazyListState()
    val cs = MaterialTheme.colorScheme

    Column(Modifier.fillMaxSize().background(cs.background).navigationBarsPadding().imePadding()) {
        AppTopBar("History")
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().edgeFade(listState, cs.background),
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        ) {
            if (all.isNotEmpty()) item(key = "filters") {
                Column(Modifier.padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    OutlinedTextField(
                        query, { query = it }, label = { Text("Search") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Handle or notes") },
                        leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
                    )
                    Text("Level", modifier = Modifier.padding(top = 8.dp), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppChip("All", filter == null, { filter = null }, contentDescription = "All levels")
                        Band.entries.forEach { b ->
                            AppChip(b.shortTitle(), filter == b, { filter = if (filter == b) null else b }, contentDescription = b.title())
                        }
                    }
                    Text("Decision", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DECISIONS.forEach { d -> AppChip(d, decision == d, { decision = if (decision == d) null else d }) }
                    }
                }
            }
            if (all.isEmpty()) item(key = "empty") {
                Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(AppIcons.History, contentDescription = null, modifier = Modifier.size(40.dp))
                    Text("No saved assessments", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text(
                        "Results you save appear here. They stay on this device and are removed automatically after your retention period (see Settings).",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else if (shown.isEmpty()) item(key = "nomatch") {
                Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(AppIcons.Search, contentDescription = null, modifier = Modifier.size(40.dp))
                    Text("Nothing matches", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text("Try a different search or filter.", style = MaterialTheme.typography.bodyLarge)
                    AppButton("Clear filters", { query = ""; filter = null; decision = null }, style = AppButtonStyle.Text, icon = AppIcons.Close)
                }
            }
            items(shown, key = { it.id }) { a ->
                Column(Modifier.animateItemPlacement(tween(Motion.Standard, easing = Motion.EaseOut))) {
                    AssessmentRow(a, { onOpen(a.id) }, showNote = true)
                    HorizontalDivider(color = cs.outlineVariant)
                }
            }
        }
    }
}

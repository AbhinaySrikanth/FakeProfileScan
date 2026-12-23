package com.fakeprofilescan.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fakeprofilescan.app.AppViewModel
import com.fakeprofilescan.app.data.Band
import com.fakeprofilescan.app.ui.theme.Space

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: AppViewModel, onStart: () -> Unit, onOpen: (String) -> Unit) {
    val history = vm.history.state()
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    ScreenColumn(title = "Fake Profile Scan", leading = AppIcons.Wordmark) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.m)) {
            Text(
                "Check a profile before you trust it",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.semantics { heading() },
            )
            val start: @Composable () -> Unit = {
                AppButton("Start assessment", onStart, Modifier.fillMaxWidth(), icon = AppIcons.Assess)
            }
            if (largeFont) start()
            Text(
                "Type in what you see on a public profile. You get a risk assessment and the signals behind it.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!largeFont) start()
        }

        if (history.isNotEmpty()) Section("Recent") {
            Text(
                "${history.size} saved · ${history.count { it.decision.isEmpty() }} without a decision",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Space.l),
                verticalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                Band.entries.forEach { band ->
                    val count = history.count { it.band == band }
                    Row(
                        Modifier.clearAndSetSemantics { contentDescription = "${band.title()}: $count" },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BandMark(band, size = 20.dp)
                        Text("$count ${band.shortTitle()}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Column {
                // Between rows only: the next section draws its own line.
                history.take(3).forEachIndexed { i, a ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AssessmentRow(a, { onOpen(a.id) })
                }
            }
        }

        Section("What this is, and is not") {
            val small = MaterialTheme.typography.bodyMedium
            BulletText("An estimate from visible signals such as follower counts and username patterns.", style = small)
            BulletText("Not proof that an account is fake, and not a judgement about the person behind it.", style = small)
            BulletText("It never contacts the platform and never reports anyone on your behalf.", style = small)
        }
    }
}

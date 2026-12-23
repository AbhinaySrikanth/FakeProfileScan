package com.fakeprofilescan.app.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.fakeprofilescan.app.AppViewModel
import com.fakeprofilescan.app.data.Assessment
import com.fakeprofilescan.app.data.Band
import com.fakeprofilescan.app.data.Signal
import com.fakeprofilescan.app.ui.theme.MonoStyle
import com.fakeprofilescan.app.ui.theme.Space
import com.fakeprofilescan.app.ui.theme.bandColors
import kotlin.math.abs

private const val PLATFORM_HELP = "https://help.instagram.com/"

/** Last value seen, so deleting does not flash a blank page during the exit. */
private class Held(var a: Assessment? = null, var saved: Boolean = false)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(vm: AppViewModel, id: String, onNew: () -> Unit, onGone: () -> Unit, onBack: () -> Unit) {
    val history = vm.history.state()
    val current = vm.current.state()
    val live = history.firstOrNull { it.id == id } ?: current?.takeIf { it.id == id }
    val held = remember { Held() }
    if (live != null) {
        held.a = live
        held.saved = history.any { it.id == id }
    }
    // Result removed (deleted, or expired by retention): leave rather than show a blank page.
    LaunchedEffect(live == null) { if (live == null) onGone() }
    val a = held.a ?: return
    val saved = held.saved
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    // Bars grow once per visit to a result.
    var played by rememberSaveable(id) { mutableStateOf(false) }
    val animate = remember { !played }
    LaunchedEffect(Unit) { played = true }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val line = MaterialTheme.colorScheme.outlineVariant

    ScreenColumn(title = "Assessment", onBack = onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
            Text(a.handle?.let { "@$it" } ?: "Profile assessed", style = MonoStyle, color = muted)
            BandMark(a.band, size = 44.dp)
            Text(a.band.title(), style = MaterialTheme.typography.headlineMedium, color = bandColors(a.band).content,
                modifier = Modifier.semantics { heading() })
            Text(summary(a.band), style = MaterialTheme.typography.bodyLarge)
            a.escalation?.let { Notice(AppIcons.Flag, it, tone = NoticeTone.Attention) }
            vm.previousFor(a)?.let { p ->
                val d = a.score - p.score
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Icon(AppIcons.History, contentDescription = null, modifier = Modifier.size(20.dp), tint = muted)
                    Text("Previously ${p.band.title().lowercase()} (${formatDate(p.assessedAt)}): " +
                        if (abs(d) < 0.05) "little change." else if (d > 0) "model score is up ${"%.2f".format(d)}." else "model score is down ${"%.2f".format(-d)}.",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (a.lowConfidence) Notice(
                AppIcons.Info,
                "Lower confidence: " + if (a.unusualInputs.isNotEmpty()) "${a.unusualInputs.joinToString()} fall outside what the model was trained on." else "the signals point in mixed directions.",
            )
        }

        AnimatedContent(
            targetState = saved,
            transitionSpec = { fadeThroughIn() togetherWith fadeThroughOut() using SizeTransform(clip = false) },
            label = "save",
        ) { isSaved ->
            if (isSaved) Row(
                Modifier.fillMaxWidth().heightIn(min = Space.rowMin).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(Space.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Saved, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Text("Saved to history", style = MaterialTheme.typography.labelLarge)
            }
            else AppButton("Save to history", { vm.save(a) }, Modifier.fillMaxWidth(), icon = AppIcons.Save)
        }

        Section("What you can do") {
            summaryActions(a.band).forEach { BulletText(it) }
        }

        Section("What moved the score") {
            val max = a.signals.maxOfOrNull { abs(it.weight) } ?: 0.0
            Column {
                a.signals.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(color = line)
                    val fraction = if (max > 0) (abs(s.weight) / max).toFloat() else 0f
                    val strength = when {
                        fraction >= 1f -> "largest influence of the ${a.signals.size}"
                        fraction >= 0.5f -> "large influence"
                        else -> "smaller influence"
                    }
                    SignalRow(s, i, fraction, strength, animate)
                }
            }
            Text(
                "Bars to the right raised risk, bars to the left lowered it. A longer bar means a bigger push on the score, not more certainty." +
                    if (a.flags.isNotEmpty()) " Behaviour you reported is not in these bars." else "",
                style = MaterialTheme.typography.bodySmall, color = muted,
            )
            val alone = if (a.modelBand != a.band) " (model alone: ${a.modelBand.title().lowercase()})" else ""
            Text("Model score ${"%.2f".format(a.score)} on a 0 to 1 scale$alone. Not the chance the account is fake, and not proof either way.",
                style = MaterialTheme.typography.bodySmall, color = muted)
            Text("All 11 signals provided; the ${a.signals.size} that moved the score most are shown above.",
                style = MaterialTheme.typography.bodySmall, color = muted)
        }

        if (a.flags.isNotEmpty()) Section("Behaviour you reported") {
            a.flags.forEach { BulletText(it) }
        }

        Section("What this does not mean") {
            Text("This is not proof that the account is fake or that its owner intends harm. Real people can look unusual, " +
                "and careful bad actors can look ordinary. Treat it as one input to your own judgement.", style = MaterialTheme.typography.bodyLarge)
        }

        Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
            HorizontalDivider(color = line)
            OutlinedTextField(
                value = a.note, onValueChange = { vm.updateNote(a.id, it.take(500)) },
                label = { Text("Your notes") },
                supportingText = { Text(if (saved) "Stored on this device only." else "Save this result to keep your note.") },
                minLines = 3, modifier = Modifier.fillMaxWidth(),
            )
            if (!saved && a.note.isNotBlank()) {
                AppButton("Save to history", { vm.save(a) }, Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary, icon = AppIcons.Save)
            }
        }

        AnimatedVisibility(
            visible = saved,
            enter = fadeIn(tween(Motion.Standard, easing = Motion.EaseOut)) +
                expandVertically(tween(Motion.Standard, easing = Motion.EaseOut)),
        ) {
            Section("What did you decide?") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    DECISIONS.forEach { d -> AppChip(d, a.decision == d, { vm.setDecision(a.id, if (a.decision == d) "" else d) }) }
                }
            }
        }

        Column {
            ActionRow("Share summary", AppIcons.Share, {
                ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, report(a)), null))
            })
            HorizontalDivider(color = line)
            ActionRow("Open the platform's safety and reporting help", AppIcons.OpenExternal, {
                try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLATFORM_HELP))) } catch (_: ActivityNotFoundException) {}
            })
            HorizontalDivider(color = line)
            ActionRow("Assess another profile", AppIcons.Plus, onNew)
        }

        if (saved) ActionRow("Delete this assessment", AppIcons.Trash, { confirmDelete = true }, destructive = true, trailing = null)

        Column {
            Text("Model version ${a.modelVersion}", style = MonoStyle, color = muted)
            Text("Assessed ${formatDate(a.assessedAt)}", style = MonoStyle, color = muted)
        }
    }

    if (confirmDelete) AppDialog(
        "Delete assessment?", "This removes it and your notes from this device.", "Delete",
        onConfirm = { confirmDelete = false; vm.delete(a.id) },
        onDismiss = { confirmDelete = false },
    )
}

/** One signal: direction in words, and a bar from the centre line (right raised risk, left lowered it). */
@Composable
private fun SignalRow(s: Signal, index: Int, fraction: Float, strength: String, animate: Boolean) {
    var grown by remember { mutableStateOf(!animate) }
    LaunchedEffect(Unit) { grown = true }
    val grow by animateFloatAsState(
        if (grown) 1f else 0f,
        tween(Motion.Settle, delayMillis = Motion.Quick + index * Motion.Stagger, easing = Motion.EaseOut), label = "bar",
    )
    val tint = if (s.raises) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
    val centre = MaterialTheme.colorScheme.outline

    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { stateDescription = strength }.padding(vertical = Space.s)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Icon(if (s.raises) AppIcons.Raised else AppIcons.Lowered, contentDescription = null, modifier = Modifier.size(20.dp), tint = tint)
            Column {
                Text(s.name, style = MaterialTheme.typography.bodyLarge)
                Text(if (s.raises) "Raised risk" else "Lowered risk", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Canvas(Modifier.fillMaxWidth().padding(top = Space.s).height(10.dp)) {
            val mid = size.width / 2
            val length = maxOf(2.dp.toPx(), mid * fraction * grow)
            drawRoundRect(
                tint, topLeft = Offset(if (s.raises) mid else mid - length, (size.height - 6.dp.toPx()) / 2),
                size = Size(length, 6.dp.toPx()), cornerRadius = CornerRadius(3.dp.toPx()),
            )
            drawLine(centre, Offset(mid, 0f), Offset(mid, size.height), strokeWidth = 1.dp.toPx())
        }
    }
}

private fun summary(b: Band) = when (b) {
    Band.LOW -> "Few of the signals we check stood out. A well made scam profile can still score low."
    Band.REVIEW -> "Some signals are commonly seen on low-authenticity accounts. A closer manual look is sensible."
    Band.ELEVATED -> "Several signals commonly associated with spam or impersonation are present. A real new account can look like this."
}

private fun summaryActions(b: Band) = when (b) {
    Band.LOW -> listOf("Still avoid sharing money or personal details with someone you only know online.")
    Band.REVIEW -> listOf("Check whether the account's posts, comments and tagged photos look consistent over time.",
        "Search for the person elsewhere to see if the details match.")
    Band.ELEVATED -> listOf("Do not send money, codes or personal information.",
        "Check for copied photos and look-alike usernames of someone you know.",
        "If it is abusive or impersonating someone, use the platform's own report tool.")
}

private fun report(a: Assessment) = buildString {
    appendLine("Fake Profile Scan assessment: ${a.band.title()}")
    a.handle?.let { appendLine("Profile: @$it") }
    appendLine("Model score: ${"%.2f".format(a.score)}${if (a.lowConfidence) " (lower confidence)" else ""}")
    a.escalation?.let { appendLine(it) }
    a.flags.forEach { appendLine("Reported: $it") }
    a.signals.forEach { appendLine("- ${it.name}: ${if (it.raises) "raises" else "lowers"} risk") }
    appendLine("Not proof of fraud or identity. Model ${a.modelVersion}, ${a.assessedAt}.")
}

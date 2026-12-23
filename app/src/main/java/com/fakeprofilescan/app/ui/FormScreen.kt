package com.fakeprofilescan.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fakeprofilescan.app.AppViewModel
import com.fakeprofilescan.app.SubmitState
import com.fakeprofilescan.app.data.FormState
import com.fakeprofilescan.app.ui.theme.Space

private val FIELD_ORDER = listOf("username", "fullName", "bio", "posts", "followers", "following")

@Composable
fun FormScreen(vm: AppViewModel, onBack: () -> Unit) {
    val f = vm.form.state()
    val show = vm.showErrors.state()
    val server = vm.serverErrors.state()
    val submit = vm.submit.state()
    val current = vm.current.state()
    val startId = remember { vm.current.value?.id }
    // The ViewModel goes Idle before the result event is handled; without this the button flashes back during the transition.
    val busy = submit is SubmitState.Loading || (current != null && current.id != startId)
    val phase = if (busy) SubmitState.Loading else submit
    val errors = if (show) f.errors() + server else server
    val invalid = FIELD_ORDER.count { it in errors }
    val focus = remember { FIELD_ORDER.associateWith { FocusRequester() } }
    val scroll = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    fun edit(change: (FormState) -> FormState) { vm.dismissError(); vm.edit(change) }
    fun focusFirst(keys: Set<String>) {
        val key = FIELD_ORDER.firstOrNull { it in keys } ?: return
        focusManager.clearFocus() // an already focused field would not scroll into view again
        focus.getValue(key).requestFocus()
    }
    val submitNow = { vm.submit(); focusFirst(vm.form.value.errors().keys) }
    val leave = {
        if (vm.submit.value is SubmitState.Loading) vm.cancel()
        onBack()
    }

    BackHandler(enabled = busy) { leave() }
    LaunchedEffect(server) { focusFirst(server.keys) }
    LaunchedEffect(submit) {
        if (submit is SubmitState.Failed && server.isEmpty() && largeFont) {
            withFrameNanos { } // let the Notice be measured first
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    @Composable
    fun field(
        key: String,
        label: String,
        value: String,
        help: String? = null,
        numeric: Boolean = false,
        lines: Int = 1,
        prefix: String? = null,
        autoCorrect: Boolean = true,
        imeAction: ImeAction = ImeAction.Next,
        onChange: (String) -> Unit,
    ) {
        val error = errors[key]
        val support = error ?: help
        OutlinedTextField(
            value = value,
            onValueChange = { onChange(if (numeric) it.filter { c -> c.isDigit() || c in ".,KkMmBb" }.take(12) else it) },
            label = { Text(label) },
            prefix = prefix?.let { { Text(it) } },
            isError = error != null,
            supportingText = support?.let { { Text(it) } },
            trailingIcon = if (error != null) { { Icon(AppIcons.Alert, contentDescription = null) } } else null,
            enabled = !busy,
            singleLine = lines == 1,
            minLines = lines,
            modifier = Modifier.fillMaxWidth().focusRequester(focus.getValue(key)),
            keyboardOptions = KeyboardOptions(
                autoCorrect = autoCorrect,
                keyboardType = if (numeric) KeyboardType.Ascii else KeyboardType.Text,
                imeAction = imeAction,
            ),
        )
    }

    ScreenColumn(
        title = "New assessment",
        onBack = leave,
        scrollState = scroll,
        bottomBar = { SubmitBar(phase, invalid, showError = !largeFont, onSubmit = submitNow, onCancel = vm::cancel) },
    ) {
        Text(
            "Everything here is visible on the public profile. Nothing is posted anywhere.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Section("Profile", AppIcons.Person) {
            field("username", "Username", f.username, "No spaces. Example: anna_travels", prefix = "@", autoCorrect = false) { v ->
                edit { it.copy(username = v) }
            }
            field("fullName", "Display name", f.fullName, "Optional. As shown under the photo.") { v -> edit { it.copy(fullName = v) } }
            field("bio", "Bio", f.bio, "Optional. ${f.bio.length}/150. Only its length is used; the text is not sent.", lines = 3) { v ->
                edit { it.copy(bio = v.take(150)) }
            }
            ToggleRow("Has a profile picture", "Any photo other than the default avatar", f.hasPicture, !busy) { v -> edit { it.copy(hasPicture = v) } }
            ToggleRow("Link in bio", "An external website is listed", f.hasLink, !busy) { v -> edit { it.copy(hasLink = v) } }
            ToggleRow("Private account", "Posts are hidden from non-followers", f.isPrivate, !busy) { v -> edit { it.copy(isPrivate = v) } }
        }

        Section("Activity and audience", AppIcons.People) {
            Text(
                "Enter 0 if none. Numbers as shown on the profile: 850, 12,400, 1.2K or 3M.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            field("posts", "Posts", f.posts, numeric = true) { v -> edit { it.copy(posts = v) } }
            field("followers", "Followers", f.followers, numeric = true) { v -> edit { it.copy(followers = v) } }
            field("following", "Following", f.following, "Accounts this profile follows.", numeric = true, imeAction = ImeAction.Done) { v ->
                edit { it.copy(following = v) }
            }
        }

        Section("Behaviour you noticed (optional)", AppIcons.Flag) {
            Text("Tick anything this profile did. Your answers can raise the assessment, never lower it.", style = MaterialTheme.typography.bodyMedium)
            Column {
                FormState.FLAG_CATALOG.forEach { (id, label) ->
                    CheckRow(label, id in f.flags, !busy) { on -> edit { it.copy(flags = if (on) it.flags + id else it.flags - id) } }
                }
            }
        }

        if (largeFont && phase is SubmitState.Failed) FailedNotice(phase.message)
    }
}

@Composable
private fun FailedNotice(message: String) {
    Notice(AppIcons.Alert, message, title = "Assessment not completed", tone = NoticeTone.Error)
}

/** Fixed under the scroll, so always visible above the keyboard. */
@Composable
private fun SubmitBar(phase: SubmitState, invalid: Int, showError: Boolean, onSubmit: () -> Unit, onCancel: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            if (invalid > 0 && phase !is SubmitState.Loading) {
                Text(
                    if (invalid == 1) "1 field needs attention" else "$invalid fields need attention",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error,
                )
            }
            AnimatedContent(
                targetState = phase,
                transitionSpec = { (fadeThroughIn() togetherWith fadeThroughOut()) using SizeTransform(clip = false) },
                label = "submit",
            ) { p ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    when (p) {
                        SubmitState.Idle -> AppButton("Assess profile", onSubmit, Modifier.fillMaxWidth(), icon = AppIcons.Assess)
                        SubmitState.Loading -> {
                            Text("Assessing…", style = MaterialTheme.typography.titleSmall)
                            LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp))
                            AppButton("Cancel", onCancel, Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
                        }
                        is SubmitState.Failed -> {
                            if (showError) FailedNotice(p.message)
                            // At large fonts the Notice is up in the scroll, outside this live region.
                            else Text(
                                "Assessment not completed",
                                Modifier.semantics { contentDescription = "Assessment not completed. ${p.message}" },
                                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error,
                            )
                            AppButton(if (p.retryable) "Try again" else "Assess profile", onSubmit, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

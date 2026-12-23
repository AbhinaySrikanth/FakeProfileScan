package com.fakeprofilescan.app.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.onFocusedBoundsChanged
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fakeprofilescan.app.data.Assessment
import com.fakeprofilescan.app.data.Band
import com.fakeprofilescan.app.ui.theme.Space
import com.fakeprofilescan.app.ui.theme.bandColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun <T> StateFlow<T>.state(): T = collectAsStateWithLifecycle().value

val DECISIONS = listOf("Ignored", "Blocked", "Reported", "Followed", "Still unsure")

fun Band.title() = when (this) {
    Band.LOW -> "Low risk signals"
    Band.REVIEW -> "Worth a closer look"
    Band.ELEVATED -> "Elevated risk signals"
}

fun Band.shortTitle() = when (this) {
    Band.LOW -> "Low"
    Band.REVIEW -> "Closer look"
    Band.ELEVATED -> "Elevated"
}

fun Band.icon(): ImageVector = when (this) {
    Band.LOW -> AppIcons.BandLow
    Band.REVIEW -> AppIcons.BandReview
    Band.ELEVATED -> AppIcons.BandElevated
}

fun formatDate(iso: String): String = runCatching {
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault()).format(Instant.parse(iso))
}.getOrDefault(iso)

/** Only for text inside the fixed-height bottom navigation bar. Everything else scales fully. */
@Composable
fun CappedFontScale(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, minOf(d.fontScale, 1.3f)), content = content)
}

/** Our own bar, not TopAppBar: 52 dp at least, grows with the font, and pads for the status bar itself. */
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)? = null, leading: ImageVector? = null) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.background(cs.background).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                .padding(start = if (onBack == null) Space.screen else 4.dp, end = Space.screen),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) IconButton(onClick = onBack) { Icon(AppIcons.Back, contentDescription = "Back") }
            if (leading != null) {
                Icon(leading, contentDescription = null, tint = cs.tertiary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Space.s))
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = cs.onSurface, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
        }
    }
}

/**
 * Content dissolves at a scrolling edge instead of being sliced mid-line.
 * Put it BEFORE verticalScroll in the chain (on a LazyColumn: on its modifier).
 * A fade stops short of the [focused] area, so a field's label and error text are never dimmed.
 */
fun Modifier.edgeFade(state: ScrollableState, color: Color, height: Dp = 32.dp, focused: () -> Rect? = { null }): Modifier = drawWithContent {
    drawContent()
    val h = height.toPx()
    val f = focused()
    // An outlined field's floating label sits 8 dp above its focusable bounds. -1 allows for rounding.
    val top = if (f != null && f.top >= -1f) (f.top - 8.dp.toPx()).coerceIn(0f, h) else h
    val bottom = if (f != null && size.height - f.bottom >= -1f) (size.height - f.bottom).coerceIn(0f, h) else h
    // Solid for the outer third, so a half-scrolled line is gone before it reaches the edge.
    val clear = color.copy(alpha = 0f)
    val nearly = color.copy(alpha = 0.92f)
    if (state.canScrollBackward && top > 0f) {
        drawRect(Brush.verticalGradient(0f to color, 0.35f to nearly, 1f to clear, startY = 0f, endY = top), size = Size(size.width, top))
    }
    if (state.canScrollForward && bottom > 0f) {
        drawRect(
            Brush.verticalGradient(0f to clear, 0.65f to nearly, 1f to color, startY = size.height - bottom, endY = size.height),
            topLeft = Offset(0f, size.height - bottom), size = Size(size.width, bottom),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScreenColumn(
    title: String,
    onBack: (() -> Unit)? = null,
    leading: ImageVector? = null,
    scrollState: ScrollState = rememberScrollState(),
    spacing: Dp = Space.l,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
        AppTopBar(title, onBack, leading)
        var viewport by remember { mutableStateOf<LayoutCoordinates?>(null) }
        // Same coordinates object on every move, so it must always count as a change to redraw the fade.
        var focused by remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .onGloballyPositioned { viewport = it }
                .onFocusedBoundsChanged { focused = it }
                .edgeFade(scrollState, MaterialTheme.colorScheme.background) {
                    focused?.takeIf { it.isAttached }?.let { viewport?.localBoundingBoxOf(it, clipBounds = false) }
                }
                .verticalScroll(scrollState)
                .padding(start = Space.screen, end = Space.screen, top = Space.s, bottom = Space.l),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
        bottomBar()
    }
}

@Composable
fun SectionHeading(title: String, icon: ImageVector? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
    }
}

@Composable
fun Section(title: String, icon: ImageVector? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.s)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.padding(top = Space.xs)) { SectionHeading(title, icon) }
        content()
    }
}

@Composable
fun ToggleRow(label: String, help: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, enabled, Role.Switch, onValueChange = onChange)
            .heightIn(min = Space.rowMin).padding(vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(help, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
fun CheckRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, enabled, Role.Checkbox, onValueChange = onChange)
            .heightIn(min = Space.rowMin).padding(vertical = Space.m), // centres one line; wrapped labels stay by the box
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        Checkbox(checked, onCheckedChange = null, enabled = enabled)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

enum class AppButtonStyle { Primary, Secondary, Text }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: AppButtonStyle = AppButtonStyle.Primary,
    icon: ImageVector? = null,
) {
    val m = modifier.heightIn(min = Space.buttonMin)
    val shape = RoundedCornerShape(8.dp)
    val content: @Composable () -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(Space.s))
        }
        Text(text, textAlign = TextAlign.Center)
    }
    when (style) {
        AppButtonStyle.Primary -> Button(onClick, m, enabled, shape) { content() }
        AppButtonStyle.Secondary -> OutlinedButton(onClick, m, enabled, shape) { content() }
        AppButtonStyle.Text -> TextButton(onClick, m, enabled, shape) { content() }
    }
}

@Composable
fun ActionRow(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    destructive: Boolean = false,
    enabled: Boolean = true,
    trailing: ImageVector? = AppIcons.ChevronRight,
) {
    val cs = MaterialTheme.colorScheme
    val color = if (destructive) cs.error else cs.onSurface
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = Space.rowMin).padding(vertical = Space.s).alpha(if (enabled) 1f else 0.38f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(text, Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodyLarge)
        if (trailing != null) {
            Icon(trailing, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppChip(text: String, selected: Boolean, onClick: () -> Unit, contentDescription: String? = null) {
    val description = contentDescription
    var modifier = Modifier.animateContentSize(tween(Motion.Quick))
    if (description != null) modifier = modifier.semantics { this.contentDescription = description }
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        modifier = modifier,
        leadingIcon = if (selected) {
            { Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else null,
    )
}

@Composable
fun BandMark(band: Band, size: Dp = 32.dp) {
    val colors = bandColors(band)
    Box(Modifier.size(size).background(colors.container, RoundedCornerShape(size * 0.28f)), contentAlignment = Alignment.Center) {
        Icon(band.icon(), contentDescription = null, modifier = Modifier.size(size * 0.6f), tint = colors.content)
    }
}

@Composable
fun AssessmentRow(a: Assessment, onClick: () -> Unit, showNote: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(vertical = Space.s),
        horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        BandMark(a.band)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(a.handle?.let { "@$it" } ?: "Profile assessed", style = type.titleSmall)
            Text(a.band.title(), style = type.labelLarge, color = bandColors(a.band).content)
            Text(formatDate(a.assessedAt), style = type.bodyMedium, color = cs.onSurfaceVariant)
            if (a.decision.isNotEmpty()) Text("Decision: ${a.decision}", style = type.labelMedium)
            if (showNote && a.note.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(AppIcons.Note, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        a.note,
                        style = type.bodyMedium,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Icon(
            AppIcons.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant,
            modifier = Modifier.size(20.dp).align(Alignment.CenterVertically),
        )
    }
}

@Composable
fun BulletText(text: String, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        Text("•", Modifier.clearAndSetSemantics {}, style = style)
        Text(text, style = style)
    }
}

enum class NoticeTone { Neutral, Attention, Error }

@Composable
fun Notice(icon: ImageVector, text: String, title: String? = null, tone: NoticeTone = NoticeTone.Neutral) {
    val cs = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        NoticeTone.Neutral -> cs.surfaceContainer to cs.onSurface
        NoticeTone.Attention -> cs.tertiaryContainer to cs.onTertiaryContainer
        NoticeTone.Error -> cs.errorContainer to cs.onErrorContainer
    }
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = container, contentColor = content) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                if (title != null) {
                    Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                }
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = cs.surfaceContainer, contentColor = cs.onSurface) {
        Column(Modifier.padding(Space.m), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable
fun AppDialog(title: String, text: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(AppIcons.Trash, contentDescription = null) },
        title = { Text(title) },
        text = {
            val scroll = rememberScrollState()
            Text(text, Modifier.edgeFade(scroll, cs.surfaceContainerLowest).verticalScroll(scroll))
        },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = ButtonDefaults.textButtonColors(contentColor = cs.error)) {
                Text(confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        containerColor = cs.surfaceContainerLowest,
        iconContentColor = cs.error,
        titleContentColor = cs.onSurface,
        textContentColor = cs.onSurfaceVariant,
    )
}

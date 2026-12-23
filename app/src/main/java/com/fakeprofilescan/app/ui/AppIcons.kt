package com.fakeprofilescan.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private const val LENS = "M10.5 3 a7.5 7.5 0 1 0 0 15 a7.5 7.5 0 1 0 0 -15 z"
private const val FACE = "M16 16 L21 21 M10.5 6.8 a2.2 2.2 0 1 0 0 4.4 a2.2 2.2 0 1 0 0 -4.4 z M6.6 15.3 c0.8 -1.7 2.2 -2.6 3.9 -2.6 s3.1 0.9 3.9 2.6"
private const val CLOCK = "M12 3.5 a8.5 8.5 0 1 0 0 17 a8.5 8.5 0 1 0 0 -17 z"
private const val BOOK = "M12 6.5 C10 5 7 4.6 3.5 5 V18 c3.5 -0.4 6.5 0 8.5 1.5 c2 -1.5 5 -1.9 8.5 -1.5 V5 c-3.5 -0.4 -6.5 0 -8.5 1.5 z"
private const val RAILS = "M3.5 7 H12.5 M17.5 7 H20.5 M3.5 17 H6.5 M11.5 17 H20.5"
private const val KNOBS = "M15 4.5 a2.5 2.5 0 1 0 0 5 a2.5 2.5 0 1 0 0 -5 z M9 14.5 a2.5 2.5 0 1 0 0 5 a2.5 2.5 0 1 0 0 -5 z"
private const val RING = "M12 3 a9 9 0 1 0 0 18 a9 9 0 1 0 0 -18 z"
private const val BOOKMARK = "M7 3.5 H17 a1 1 0 0 1 1 1 V20.5 L12 16.5 L6 20.5 V4.5 a1 1 0 0 1 1 -1 z"

private fun appIcon(name: String, stroke: String = "", fill: String? = null, fillAlpha: Float = 1f, mirror: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror,
    ).apply {
        if (fill != null) addPath(pathData = addPathNodes(fill), fill = SolidColor(Color.Black), fillAlpha = fillAlpha)
        if (stroke.isNotEmpty()) addPath(
            pathData = addPathNodes(stroke), stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

object AppIcons {
    // bottom bar: outline, and filled variant when selected
    val Assess by lazy { appIcon("Assess", stroke = "$LENS $FACE") }
    val AssessSelected by lazy { appIcon("AssessSelected", stroke = "$LENS $FACE", fill = LENS, fillAlpha = 0.3f) }
    val History by lazy { appIcon("History", stroke = "$CLOCK M12 7.5 V12 L15.2 14") }
    val HistorySelected by lazy { appIcon("HistorySelected", stroke = "$CLOCK M12 7.5 V12 L15.2 14", fill = CLOCK, fillAlpha = 0.3f) }
    val Safety by lazy { appIcon("Safety", stroke = "$BOOK M12 6.5 V19.5") }
    val SafetySelected by lazy { appIcon("SafetySelected", stroke = "$BOOK M12 6.5 V19.5", fill = BOOK, fillAlpha = 0.3f) }
    val Settings by lazy { appIcon("Settings", stroke = "$RAILS $KNOBS") }
    val SettingsSelected by lazy { appIcon("SettingsSelected", stroke = "$RAILS $KNOBS", fill = KNOBS) }
    // band glyphs: open, half, filled
    val BandLow by lazy { appIcon("BandLow", stroke = RING) }
    val BandReview by lazy { appIcon("BandReview", stroke = RING, fill = "M12 3 a9 9 0 0 1 0 18 z") }
    val BandElevated by lazy { appIcon("BandElevated", fill = "M12 2.1 a9.9 9.9 0 1 0 0 19.8 a9.9 9.9 0 1 0 0 -19.8 z") }
    // arrows and chrome
    val Raised by lazy { appIcon("Raised", stroke = "M12 19 V5 M6 11 L12 5 L18 11") }
    val Lowered by lazy { appIcon("Lowered", stroke = "M12 5 V19 M6 13 L12 19 L18 13") }
    val Back by lazy { appIcon("Back", stroke = "M20 12 H4 M10 6 L4 12 L10 18", mirror = true) }
    val ChevronRight by lazy { appIcon("ChevronRight", stroke = "M9 5.5 L15.5 12 L9 18.5", mirror = true) }
    // actions
    val Search by lazy { appIcon("Search", stroke = "M10.5 4 a6.5 6.5 0 1 0 0 13 a6.5 6.5 0 1 0 0 -13 z M15.3 15.3 L20.5 20.5") }
    val Close by lazy { appIcon("Close", stroke = "M6 6 L18 18 M18 6 L6 18") }
    val Share by lazy { appIcon("Share", stroke = "M17.5 3 a2.5 2.5 0 1 0 0 5 a2.5 2.5 0 1 0 0 -5 z M6.5 9.5 a2.5 2.5 0 1 0 0 5 a2.5 2.5 0 1 0 0 -5 z M17.5 16 a2.5 2.5 0 1 0 0 5 a2.5 2.5 0 1 0 0 -5 z M8.7 10.7 L15.3 6.8 M8.7 13.3 L15.3 17.2") }
    val OpenExternal by lazy { appIcon("OpenExternal", stroke = "M14 4 H20 V10 M20 4 L11 13 M18 14 V19 a1 1 0 0 1 -1 1 H5 a1 1 0 0 1 -1 -1 V7 a1 1 0 0 1 1 -1 H10", mirror = true) }
    val Plus by lazy { appIcon("Plus", stroke = "M12 5 V19 M5 12 H19") }
    val Trash by lazy { appIcon("Trash", stroke = "M4 6.5 H20 M9 6.5 V5 a1 1 0 0 1 1 -1 H14 a1 1 0 0 1 1 1 V6.5 M6 6.5 L7 19 a1.5 1.5 0 0 0 1.5 1.4 H15.5 a1.5 1.5 0 0 0 1.5 -1.4 L18 6.5 M10 10.5 V16 M14 10.5 V16") }
    val Save by lazy { appIcon("Save", stroke = BOOKMARK) }
    val Saved by lazy { appIcon("Saved", stroke = BOOKMARK, fill = BOOKMARK) }
    val Check by lazy { appIcon("Check", stroke = "M5 12.5 L10 17.5 L19 7") }
    val Export by lazy { appIcon("Export", stroke = "M12 15 V4 M8 8 L12 4 L16 8 M4 14 V18.5 a1.5 1.5 0 0 0 1.5 1.5 H18.5 a1.5 1.5 0 0 0 1.5 -1.5 V14") }
    // states and sections
    val Alert by lazy { appIcon("Alert", stroke = "M12 4 L21 19.5 H3 z M12 10 V14 M12 16.8 V17") }
    val Info by lazy { appIcon("Info", stroke = "$CLOCK M12 11 V16.5 M12 7.5 V7.7") }
    val Question by lazy { appIcon("Question", stroke = "$CLOCK M9.6 9.6 a2.5 2.5 0 1 1 3.6 2.25 c-0.8 0.4 -1.2 0.9 -1.2 1.75 V14 M12 16.8 V17") }
    val Lock by lazy { appIcon("Lock", stroke = "M6 10.5 H18 a1 1 0 0 1 1 1 V19 a1 1 0 0 1 -1 1 H6 a1 1 0 0 1 -1 -1 V11.5 a1 1 0 0 1 1 -1 z M8 10.5 V8 a4 4 0 0 1 8 0 V10.5") }
    val Server by lazy { appIcon("Server", stroke = "M5 4 H19 a1 1 0 0 1 1 1 V9 a1 1 0 0 1 -1 1 H5 a1 1 0 0 1 -1 -1 V5 a1 1 0 0 1 1 -1 z M5 14 H19 a1 1 0 0 1 1 1 V19 a1 1 0 0 1 -1 1 H5 a1 1 0 0 1 -1 -1 V15 a1 1 0 0 1 1 -1 z M7.5 7 V7.1 M7.5 17 V17.1") }
    val Person by lazy { appIcon("Person", stroke = "M12 4 a4 4 0 1 0 0 8 a4 4 0 1 0 0 -8 z M4.5 20 c1.2 -3.6 4 -5.4 7.5 -5.4 s6.3 1.8 7.5 5.4") }
    val People by lazy { appIcon("People", stroke = "M9 5 a3.5 3.5 0 1 0 0 7 a3.5 3.5 0 1 0 0 -7 z M2.5 19.5 c0.9 -3.2 3.4 -4.8 6.5 -4.8 s5.6 1.6 6.5 4.8 M16 5.3 a3.5 3.5 0 0 1 0 6.4 M18.5 15.2 c1.6 0.8 2.6 2.3 3 4.3") }
    val Flag by lazy { appIcon("Flag", stroke = "M6 21 V4 M6 5 H17.5 L15 9 L17.5 13 H6") }
    val Note by lazy { appIcon("Note", stroke = "M4 20 L5 16 L15.5 5.5 a1.4 1.4 0 0 1 2 0 L18.5 6.5 a1.4 1.4 0 0 1 0 2 L8 19 z M14 7 L17 10") }
    // Home top bar
    val Wordmark by lazy { appIcon("Wordmark", stroke = "$LENS M16 16 L21 21 M7.5 8 H13.5 M7.5 10.5 H12 M7.5 13 H10.5") }
}

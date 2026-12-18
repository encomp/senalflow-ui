package com.senalflow.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The few icons the apps use, drawn from the boards' 24-unit SVGs. */
public enum class SfIcon { Back, Settings, Add, Tablet, Play, Pause, Check, Shows, More, Trip, Download, Sync, Star, BellOff, Info, Alert, ChevronRight, OpenIn, ChevronDown, Remove }

/** An icon in the current content color, or [tint]. Decorative when [contentDescription] is null. */
@Composable
public fun SfIconImage(icon: SfIcon, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(icon.vector, contentDescription, modifier, tint)
}

internal val SfIcon.vector: ImageVector
    get() = when (this) {
        SfIcon.Back -> back
        SfIcon.Settings -> settings
        SfIcon.Add -> add
        SfIcon.Tablet -> tablet
        SfIcon.Play -> play
        SfIcon.Pause -> pause
        SfIcon.Check -> check
        SfIcon.Shows -> shows
        SfIcon.More -> more
        SfIcon.Trip -> trip
        SfIcon.Download -> download
        SfIcon.Sync -> sync
        SfIcon.Star -> star
        SfIcon.BellOff -> bellOff
        SfIcon.Info -> info
        SfIcon.Alert -> alert
        SfIcon.ChevronRight -> chevronRight
        SfIcon.OpenIn -> openIn
        SfIcon.ChevronDown -> chevronDown
        SfIcon.Remove -> remove
    }

private fun icon(name: String, stroke: Float? = 2f, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).path(
        fill = if (stroke == null) SolidColor(Color.Black) else null,
        stroke = if (stroke != null) SolidColor(Color.Black) else null,
        strokeLineWidth = stroke ?: 0f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()

private val back = icon("Back") { moveTo(15f, 18f); lineTo(9f, 12f); lineTo(15f, 6f) }
private val chevronDown = icon("ChevronDown") { moveTo(6f, 9f); lineToRelative(6f, 6f); lineToRelative(6f, -6f) }
// A ring with a dash: take away.
private val remove = icon("Remove") { circle(12f, 12f, 9f); moveTo(8f, 12f); horizontalLineTo(16f) }
private val add = icon("Add") { moveTo(12f, 5f); verticalLineTo(19f); moveTo(5f, 12f); horizontalLineTo(19f) }
private val check = icon("Check", 2.2f) { moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7f) }
private val play = icon("Play", null) { moveTo(8f, 5f); verticalLineTo(19f); lineTo(19f, 12f); close() }
private val pause = icon("Pause", null) {
    moveTo(6f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6f); close()
    moveTo(14f, 5f); horizontalLineTo(18f); verticalLineTo(19f); horizontalLineTo(14f); close()
}
private val tablet = icon("Tablet", 1.8f) {
    moveTo(5f, 5f); horizontalLineTo(19f); arcTo(2f, 2f, 0f, false, true, 21f, 7f); verticalLineTo(17f)
    arcTo(2f, 2f, 0f, false, true, 19f, 19f); horizontalLineTo(5f); arcTo(2f, 2f, 0f, false, true, 3f, 17f)
    verticalLineTo(7f); arcTo(2f, 2f, 0f, false, true, 5f, 5f); close()
    moveTo(10f, 9f); lineTo(15f, 12f); lineTo(10f, 15f); close()
}

// Board nav: four rounded squares.
private val shows = icon("Shows", 1.8f) {
    for (x in listOf(3f, 13f)) for (y in listOf(3f, 13f)) {
        moveTo(x + 2f, y); horizontalLineTo(x + 6f); arcTo(2f, 2f, 0f, false, true, x + 8f, y + 2f); verticalLineTo(y + 6f)
        arcTo(2f, 2f, 0f, false, true, x + 6f, y + 8f); horizontalLineTo(x + 2f); arcTo(2f, 2f, 0f, false, true, x, y + 6f)
        verticalLineTo(y + 2f); arcTo(2f, 2f, 0f, false, true, x + 2f, y); close()
    }
}

// Board nav: a curved route between two dots, and an arrow dropping onto it.
private val trip = icon("Trip", 1.8f) {
    moveTo(4f, 19f); curveToRelative(4f, -1f, 4f, -7f, 8f, -7f); reflectiveCurveToRelative(4f, 6f, 8f, 5f)
    circle(4f, 19f, 1.6f)
    circle(20f, 17f, 1.6f)
    moveTo(12f, 3f); verticalLineToRelative(5f)
    moveTo(9.5f, 5.5f); lineTo(12f, 8f); lineToRelative(2.5f, -2.5f)
}

// Board hint: an arrow into a tray.
private val download = icon("Download") {
    moveTo(12f, 4f); verticalLineToRelative(11f)
    moveTo(7f, 10f); lineToRelative(5f, 5f); lineToRelative(5f, -5f)
    moveTo(5f, 20f); horizontalLineToRelative(14f)
}

// Three vertical dots.
private val more = icon("More", null) {
    circle(12f, 5f, 1.8f)
    circle(12f, 12f, 1.8f)
    circle(12f, 19f, 1.8f)
}

// A ring with eight teeth around a hub.
private val settings = icon("Settings", 1.8f) {
    circle(12f, 12f, 3f)
    circle(12f, 12f, 6.5f)
    repeat(8) { i ->
        val a = i * PI / 4
        moveTo(12f + 6.5f * cos(a).toFloat(), 12f + 6.5f * sin(a).toFloat())
        lineTo(12f + 9f * cos(a).toFloat(), 12f + 9f * sin(a).toFloat())
    }
}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, true, true, cx + r, cy)
    arcTo(r, r, 0f, true, true, cx - r, cy)
    close()
}

// Together board: two arrows chasing round a circle.
private val sync = icon("Sync") {
    moveTo(4f, 12f); arcToRelative(8f, 8f, 0f, false, true, 14f, -5.3f)
    moveTo(20f, 12f); arcToRelative(8f, 8f, 0f, false, true, -14f, 5.3f)
    moveTo(18f, 3f); verticalLineToRelative(4f); horizontalLineToRelative(-4f)
    moveTo(6f, 21f); verticalLineToRelative(-4f); horizontalLineToRelative(4f)
}

// Pro board: a five-point star. The filled one is for SfProStar only.
private val starPath: PathBuilder.() -> Unit = {
    moveTo(12f, 3f); lineToRelative(2.7f, 5.6f); lineToRelative(6.1f, 0.9f); lineToRelative(-4.4f, 4.3f); lineToRelative(1f, 6.1f)
    lineTo(12f, 17f); lineToRelative(-5.4f, 2.9f); lineToRelative(1f, -6.1f); lineToRelative(-4.4f, -4.3f); lineToRelative(6.1f, -0.9f); close()
}
private val star = icon("Star", block = starPath)
internal val starFilled: ImageVector = icon("StarFilled", null, starPath)

// TabletNotifications board: a bell with a slash through it. The bell is open where the slash crosses it.
private val bellOff = icon("BellOff") {
    moveTo(9f, 4.3f); arcTo(6f, 6f, 0f, false, true, 18f, 9f); curveToRelative(0f, 2.4f, 0.2f, 4f, 0.6f, 5.2f)
    moveTo(17f, 18f); horizontalLineTo(4f); curveToRelative(0f, 0f, 2.5f, -1.6f, 2.5f, -9f); arcToRelative(5f, 5f, 0f, false, true, 0.4f, -2f)
    moveTo(10.3f, 21f); arcToRelative(2f, 2f, 0f, false, false, 3.4f, 0f)
    moveTo(3f, 3f); lineTo(21f, 21f)
}

// PlayLink board: a circle with an "i" (stem and dot), as the boards' INFO svg.
private val info = icon("Info") {
    moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f)
    moveTo(12f, 11f); verticalLineToRelative(6f)
    moveTo(12f, 7.5f); verticalLineToRelative(0.5f)
}

// A circle with a "!" (a line from y 8 to 13 and a dot at y 16.5): trouble that is not an error.
private val alert = icon("Alert") {
    moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f)
    moveTo(12f, 8f); verticalLineTo(13f)
    moveTo(12f, 16.5f); verticalLineToRelative(0.5f)
}

private val chevronRight = icon("ChevronRight") { moveTo(9f, 6f); lineToRelative(6f, 6f); lineToRelative(-6f, 6f) }

// A square open at its top-right corner, with an arrow leaving through the gap.
private val openIn = icon("OpenIn") {
    moveTo(18f, 13f); verticalLineToRelative(6f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f); horizontalLineTo(5f)
    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(8f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(6f)
    moveTo(15f, 3f); horizontalLineToRelative(6f); verticalLineToRelative(6f)
    moveTo(10f, 14f); lineTo(21f, 3f)
}

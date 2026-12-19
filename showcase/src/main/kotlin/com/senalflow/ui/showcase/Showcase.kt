package com.senalflow.ui.showcase

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.key
import com.senalflow.ui.SfSplashStyle
import com.senalflow.ui.SfSplashMark
import com.senalflow.ui.SfSplashLength
import com.senalflow.ui.SfSplashHandoff
import com.senalflow.ui.SfSplash
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import com.senalflow.ui.SfButton
import com.senalflow.ui.SfButtonVariant
import com.senalflow.ui.SfCard
import com.senalflow.ui.SfAppIcon
import com.senalflow.ui.SfChip
import com.senalflow.ui.SfDialog
import com.senalflow.ui.SfIcon
import com.senalflow.ui.SfIconButton
import com.senalflow.ui.SfLinkIllustration
import com.senalflow.ui.SfSuccessBurst
import com.senalflow.ui.SfScanFrame
import com.senalflow.ui.SfCountdownRing
import com.senalflow.ui.SfLinkLine
import com.senalflow.ui.SfRouteLine
import com.senalflow.ui.SfLinkBadge
import com.senalflow.ui.SfProStar
import com.senalflow.ui.SfProStarState
import com.senalflow.ui.SfSnackbar
import com.senalflow.ui.sfExit
import com.senalflow.ui.sfFadeThrough
import com.senalflow.ui.sfRecommendedHold
import com.senalflow.ui.sfReducedMotion
import com.senalflow.ui.tokens.SfMotion
import androidx.compose.animation.AnimatedContent
import com.senalflow.ui.SfDownloadArrow
import com.senalflow.ui.SfPlayButton
import com.senalflow.ui.SfSyncDot
import com.senalflow.ui.SfSyncDotState
import com.senalflow.ui.SfSyncLine
import com.senalflow.ui.SfCardTone
import com.senalflow.ui.SfCrossfade
import com.senalflow.ui.SfCheckRow
import com.senalflow.ui.SfAppCheckRow
import com.senalflow.ui.SfRadioRow
import com.senalflow.ui.SfDivider
import com.senalflow.ui.SfExpandHeader
import com.senalflow.ui.SfStepRow
import com.senalflow.ui.SfStepState
import com.senalflow.ui.SfLevelBars
import com.senalflow.ui.SfMediaTile
import com.senalflow.ui.SfControlsPlaceholder
import com.senalflow.ui.SfScrollScreen
import com.senalflow.ui.SfSheet
import com.senalflow.ui.SfSkipButton
import com.senalflow.ui.SfSkipDirection
import com.senalflow.ui.SfTextTone
import com.senalflow.ui.SfListItem
import com.senalflow.ui.SfStatusDot
import com.senalflow.ui.SfTabletBadge
import com.senalflow.ui.SfBadgeKind
import com.senalflow.ui.SfTitleBand
import com.senalflow.ui.SfTitleTile
import com.senalflow.ui.SfEmptyTile
import com.senalflow.ui.SfNavBar
import com.senalflow.ui.SfNavItem
import com.senalflow.ui.SfIconImage
import com.senalflow.ui.SfText
import com.senalflow.ui.sfHighlight
import com.senalflow.ui.SfTextField
import com.senalflow.ui.SfTextStyle
import com.senalflow.ui.SfTheme
import com.senalflow.ui.tokens.SfCodeStyle
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing

/** Every component, light then dark, with the palette roles to check against the Palette board. */
@Composable
fun Showcase() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Panel(darkTheme = false, title = "Light")
        Panel(darkTheme = true, title = "Dark")
    }
}

@Composable
private fun Panel(darkTheme: Boolean, title: String) = SfTheme(darkTheme = darkTheme) {
    val colors = MaterialTheme.colorScheme
    var showDialog by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(SfSpacing.l),
        verticalArrangement = Arrangement.spacedBy(SfSpacing.m),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onBackground)
        palette(colors).forEach { (name, color) -> Swatch(name, color) }
        Text("SfButton", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfButton("Pair a tablet", {})
            SfButton("Play", {}, enabled = false)
        }
        Text("SfText", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfText("Tablets", style = SfTextStyle.Title)
        SfText("Playing The Sea Explorers")
        SfText("Online", style = SfTextStyle.Label)
        SfText("K7QPM-W3XRA", style = SfTextStyle.Mono)
        SfText("A very long show title that would wrap onto many lines at a large font size", maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("SfTextField", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfTextField("K7QPM", {}, "Code from your phone", Modifier.fillMaxWidth())
        SfTextField("K7QPM", {}, "Code from your phone", Modifier.fillMaxWidth(), error = "That code doesn't match.")
        SfTextField("K7QPM-W3XRA-5TBCE-H4N2Z-Q", {}, "Code from your phone", Modifier.fillMaxWidth(), mono = true)
        SfTextField("Moon", {}, "Tablet name", Modifier.fillMaxWidth(), onDone = {})
        Text("SfListItem and SfStatusDot", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfListItem("Ethan's tablet", supporting = "Playing The Sea Explorers", trailing = { SfStatusDot(true, contentDescription = "Online") }, onClick = {})
        SfListItem("Nate's tablet", supporting = "Seen 2 min ago", trailing = { SfStatusDot(false, contentDescription = "Offline") })
        SfListItem("Still dot (live = false)", supporting = "Online, one loop per screen", trailing = { SfStatusDot(true, contentDescription = "Online", live = false) })
        SfListItem("Mia's tablet", supporting = "Online", leading = SfIcon.Tablet, onClick = {})
        SfListItem("Warning tone", supporting = "Needs the internet", leading = SfIcon.Alert, leadingTone = SfCardTone.Warning, trailing = { SfIconImage(SfIcon.ChevronRight, null) }, onClick = {})
        SfListItem("Letter tile, 96 dp", supporting = "Works without Wi-Fi", leadingText = "N", minHeight = 96.dp, onClick = {}, onClickLabel = "Show the shows")
        SfListItem("Highlighted", supporting = "Tint, one bump, fade", leading = SfIcon.Tablet, highlight = true)
        Box(Modifier.fillMaxWidth().sfHighlight(true).padding(SfSpacing.m)) { SfText("sfHighlight: any row, tint, one bump, fade") }
        Text("SfButton variants and SfIconButton", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfButton("Pair a tablet", {}, icon = SfIcon.Add)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfButton("Cancel", {}, variant = SfButtonVariant.Tonal)
            SfButton("Remove", {}, variant = SfButtonVariant.Danger)
        }
        SfButton("Open Netflix", {}, Modifier.fillMaxWidth(), icon = SfIcon.OpenIn)
        Row(verticalAlignment = Alignment.CenterVertically) {
            SfButton("Tablets", {}, variant = SfButtonVariant.Text, icon = SfIcon.Back)
            SfIconButton(SfIcon.Settings, "Tablet settings", {})
        }
        Text("SfChip", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            SfChip("Hub on", online = true)
            SfChip("Hub off", online = false)
            SfChip("+1 more")
            SfChip("PRO", leading = SfIcon.Star)
        }
        Text("SfAppIcon", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s), verticalAlignment = Alignment.CenterVertically) {
            for (size in listOf(20, 24, 40, 56, 64)) SfAppIcon(null, "Netflix", size.dp)
        }
        Text("SfCard and SfLinkIllustration", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfCard(Modifier.fillMaxWidth()) {
            SfText("1 of 2 tablets linked", style = SfTextStyle.Title)
            SfText("Nate's tablet is out of range", style = SfTextStyle.Caption, tone = SfTextTone.Muted)
            SfLinkIllustration(listOf(true, false))
        }
        Text("SfPlayButton", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfPlayButton(playing = true, onClick = {}, contentDescription = "Pause", progress = 0.27f)
            SfPlayButton(playing = false, onClick = {}, contentDescription = "Play", modifier = Modifier.size(120.dp), progress = 0.27f)
        }
        Text("SfLevelBars and SfMediaTile", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfLevelBars(active = true)
            SfLevelBars(active = false)
            SfMediaTile(badge = "47 min")
            SfMediaTile(badge = null, saved = true)
        }
        Text("SfTabletBadge and SfTitleTile", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
            SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
            SfTabletBadge("M", SfBadgeKind.Unknown, "Mia: not checked yet")
            SfTabletBadge("S", SfBadgeKind.Downloaded, "Spare: downloaded")
            SfTabletBadge("L", SfBadgeKind.Check, "Leo: check the download")
            SfIconImage(SfIcon.Shows, null)
            SfIconImage(SfIcon.More, null)
        }
        var tilePicked by remember { mutableStateOf(false) }
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            for (i in 0..1) SfTitleTile("Moon Bakery", "Netflix", i, { tilePicked = !tilePicked }, Modifier.weight(1f), selected = tilePicked && i == 0) {
                SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
                SfTabletBadge("N", SfBadgeKind.Missing, "Nate: Netflix isn't on this tablet")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            for (i in 2..4) SfTitleTile("Title $i", "Disney+", i, {}, Modifier.weight(1f)) {
                SfTabletBadge("M", SfBadgeKind.Unknown, "Mia: not checked yet")
            }
        }
        Text("SfGridRows", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        GridRowsSample()
        Text("SfTitleBand", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfTitleBand(3) { SfText("Moon Bakery", style = SfTextStyle.Title) }
        Text("SfEmptyTile and SfNavBar", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfEmptyTile(Modifier.width(180.dp))
        var tab by remember { mutableStateOf(1) }
        val tabs = listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows))
        SfNavBar(tabs, tab, { tab = it }, rail = false)
        SfNavBar(tabs, tab, { tab = it }, rail = true, modifier = Modifier.height(160.dp))
        Text("SfNavItem badge, SfIcon.Trip and SfIcon.Download", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var trips by remember { mutableStateOf(3) }
        SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, trips)), tab, { tab = it }, rail = false)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s), verticalAlignment = Alignment.CenterVertically) {
            SfButton("Add one", { trips++ }, variant = SfButtonVariant.Tonal)
            SfButton("Remove one", { trips = (trips - 1).coerceAtLeast(0) }, variant = SfButtonVariant.Tonal)
            SfIconImage(SfIcon.Trip, null)
            SfIconImage(SfIcon.Download, null)
        }
        Text("SfSyncLine, a counting and still SfPlayButton, SfIcon.Sync", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        // Each tap moves on: waiting, lined up (the dots bump together), one dropped, one waiting for a tap.
        var syncStep by remember { mutableStateOf(0) }
        val syncDots = when (syncStep % 4) {
            0 -> listOf(SfSyncDot("e", "E", 0.18f, SfSyncDotState.Waiting), SfSyncDot("n", "N", 0.54f, SfSyncDotState.Waiting), SfSyncDot("m", "M", 0.86f, SfSyncDotState.Waiting))
            1 -> listOf("e" to "E", "n" to "N", "m" to "M").map { (k, l) -> SfSyncDot(k, l, 0.54f, SfSyncDotState.Together) }
            2 -> listOf(SfSyncDot("e", "E", 0.54f, SfSyncDotState.Together), SfSyncDot("n", "N", 0.54f, SfSyncDotState.Together), SfSyncDot("m", "M", 0.86f, SfSyncDotState.Dropped))
            else -> listOf(SfSyncDot("e", "E", 0.54f, SfSyncDotState.Together), SfSyncDot("n", "N", 0.54f, SfSyncDotState.Together), SfSyncDot("m", "M", 0.02f, SfSyncDotState.NeedsTap))
        }
        SfSyncLine(syncDots, listOf("Start", "Ethan 7:40", "End"), pulse = syncStep, stateDescription = "Step ${syncStep % 4 + 1} of 4")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfButton("Line up", { syncStep++ }, variant = SfButtonVariant.Tonal, icon = SfIcon.Sync)
            SfPlayButton(playing = false, onClick = { syncStep++ }, contentDescription = "Pause all", modifier = Modifier.size(120.dp), count = 3 - syncStep % 3, still = true)
        }
        Text("SfSkipButton", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.s)) {
            SfSkipButton(SfSkipDirection.Back, {}, "Back 10 seconds")
            SfSkipButton(SfSkipDirection.Forward, {}, "Forward 10 seconds")
            SfSkipButton(SfSkipDirection.Back, {}, "Back 10 seconds", enabled = false)
        }
        Text("SfCard warning tone", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfCard(Modifier.fillMaxWidth(), tone = SfCardTone.Warning) {
            SfText("Needs a parent on the tablet.", style = SfTextStyle.Label)
            SfText("Notification access was turned off, so play and pause won't work.", style = SfTextStyle.Caption)
        }
        Text("SfCrossfade", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var playingNow by remember { mutableStateOf(false) }
        SfCrossfade(playingNow) { SfButton(if (it) "Playing" else "Paused", { playingNow = !playingNow }, variant = SfButtonVariant.Tonal) }
        Text("SfCheckRow", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var picked by remember { mutableStateOf(true) }
        SfCard(Modifier.fillMaxWidth()) {
            SfCheckRow("Ethan's tablet", picked, { picked = it }, supporting = "Online", trailing = { SfChip("In the trip") })
            SfCheckRow("Nate's tablet", false, null, supporting = "Out of range")
        }
        Text("SfAppCheckRow", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var netflixDone by remember { mutableStateOf(false) }
        SfCard(Modifier.fillMaxWidth()) {
            SfAppCheckRow(
                "Netflix", "Profile icon, top right.\nPick the Kids profile.", netflixDone, { netflixDone = it },
                { SfButton("Open Netflix", {}, variant = SfButtonVariant.Tonal) },
                leading = { SfAppIcon(null, "Netflix", SfSizes.listItemImageTile) }, tag = "New",
                problem = if (netflixDone) null else "No Kids profile yet",
            )
        }
        Text("SfRadioRow", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var chosen by remember { mutableStateOf(0) }
        SfCard(Modifier.fillMaxWidth().selectableGroup()) {
            SfRadioRow("Ethan's tablet", chosen == 0, { chosen = 0 }, supporting = "Online")
            SfRadioRow("Nate's tablet", chosen == 1, { chosen = 1 }, supporting = "Online")
            SfRadioRow("Mia's tablet", false, null, supporting = "Out of range")
        }
        Text("SfExpandHeader, SfIcon.ChevronDown and SfIcon.Remove", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var open by remember { mutableStateOf(false) }
        SfCard(Modifier.fillMaxWidth()) {
            SfExpandHeader("Tablets", "3 of 4 online", open, { open = !open }, leading = { SfIconImage(SfIcon.Tablet, null) })
            if (open) Row(Modifier.padding(SfSpacing.m)) { SfIconImage(SfIcon.Remove, null) }
        }
        Text("SfDivider and SfExpandHeader contentPadding", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfCard(Modifier.fillMaxWidth()) {
            SfExpandHeader("Tablets", "3 of 4 online", false, {}, contentPadding = PaddingValues(0.dp))
            SfDivider()
            SfExpandHeader("Phones", "1 online", false, {})
        }
        Text("SfStepRow", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfCard(Modifier.fillMaxWidth()) {
            SfStepRow(1, "Notification access", "Lets the phone play and pause", SfStepState.Done, "Allowed")
            SfStepRow(2, "Display over other apps", "Lets the phone start a show here", SfStepState.Active, "Allowed")
            SfStepRow(3, "One more step", "Waiting for the step before", SfStepState.Waiting, "Allowed")
        }
        Text("SfControlsPlaceholder", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfControlsPlaceholder()
        Text("Motion: SfLinkLine, SfCountdownRing, SfScanFrame, SfSuccessBurst", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfLinkLine()
            SfCountdownRing(0.9f)
            SfScanFrame { Box(Modifier.size(64.dp).background(colors.onBackground)) }
            Box(Modifier.padding(SfSpacing.l)) { SfSuccessBurst() }
        }
        Text("SfRouteLine and SfDownloadArrow", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var routeReady by remember { mutableStateOf(false) }
        var routeProgress by remember { mutableStateOf(0.4f) }
        SfRouteLine(routeProgress, routeReady, Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfDownloadArrow(done = routeReady)
            SfButton("Next step", { routeProgress = if (routeProgress >= 0.8f) 0.2f else routeProgress + 0.2f }, variant = SfButtonVariant.Tonal)
            SfButton(if (routeReady) "Not ready" else "Ready", { routeReady = !routeReady }, variant = SfButtonVariant.Tonal)
        }
        Text("Motion picks: sfFadeThrough, sfExit, SfSnackbar, nav ring, SfLinkBadge", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var through by remember { mutableStateOf(false) }
        val reduced = sfReducedMotion()
        AnimatedContent(through, transitionSpec = { sfFadeThrough(reduced) }) { shows ->
            SfCard(Modifier.fillMaxWidth()) { SfText(if (shows) "Shows" else "Tablets", style = SfTextStyle.Title) }
        }
        SfButton("Switch tab", { through = !through }, variant = SfButtonVariant.Tonal)
        var deleting by remember { mutableStateOf(false) }
        var deleted by remember { mutableStateOf(false) }
        if (!deleted) SfCard(Modifier.fillMaxWidth().sfExit(deleting) { deleted = true }) { SfText("Moon Bakery") }
        SfButton("Delete Moon Bakery", { deleting = true }, enabled = !deleting, variant = SfButtonVariant.Tonal)
        if (deleted) {
            val undo = { deleting = false; deleted = false }
            SfSnackbar("Moon Bakery deleted", "Undo", undo, undo, SfMotion.UNDO_MILLIS.toLong().sfRecommendedHold())
        }
        var ready by remember { mutableStateOf(0) }
        val ringItem = SfNavItem("Trip", SfIcon.Trip, progress = ready / 3f, stateDescription = if (ready == 3) "all tablets ready" else "$ready of 3 tablets ready")
        SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), ringItem), tab, { tab = it }, rail = false)
        SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows), ringItem), tab, { tab = it }, rail = true, modifier = Modifier.height(260.dp))
        SfButton("One more tablet ready", { ready = (ready + 1) % 4 }, variant = SfButtonVariant.Tonal)
        var firstLink by remember { mutableStateOf(false) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfLinkBadge(firstLink)
            SfButton(if (firstLink) "Wait again" else "Link", { firstLink = !firstLink }, variant = SfButtonVariant.Tonal)
        }
        Text("SfProStar, SfIcon.Star, SfIcon.BellOff and SfIcon.Info", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var pro by remember { mutableStateOf(SfProStarState.Idle) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfProStar(pro, pro.name)
            SfButton("Next state", { pro = SfProStarState.entries[(pro.ordinal + 1) % SfProStarState.entries.size] }, variant = SfButtonVariant.Tonal)
            SfIconImage(SfIcon.Star, null)
            SfIconImage(SfIcon.BellOff, null)
            SfIconImage(SfIcon.Info, null)
        }
        Text("SfScrollScreen", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfScrollScreen(
            Modifier.height(260.dp),
            top = { SfCard(Modifier.fillMaxWidth()) { SfText("2 of 2 tablets linked", style = SfTextStyle.Title) } },
            bottom = { SfButton("Pair a tablet", {}, Modifier.fillMaxWidth()) },
        ) {
            repeat(4) { SfListItem("Tablet ${it + 1}", supporting = "Online") }
        }
        Text(
            "SfScrollScreen, readableWidth = false (cards in columns)",
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
        )
        SfScrollScreen(Modifier.height(200.dp), readableWidth = false) {
            Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
                repeat(2) { SfListItem("Tablet ${it + 1}", Modifier.weight(1f), supporting = "Online") }
            }
        }
        Text("SfSheet", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var showSheet by remember { mutableStateOf(false) }
        SfButton("Show the sheet", { showSheet = true }, variant = SfButtonVariant.Tonal)
        if (showSheet) {
            // A real screen draws the sheet over its whole content; here a box stands in for the screen.
            Box(Modifier.fillMaxWidth().height(380.dp).background(colors.surfaceContainerHighest)) {
                SfText("Tap outside the card to close", Modifier.padding(SfSpacing.m))
                SfSheet({ showSheet = false }) {
                    SfText("Add to this trip", style = SfTextStyle.Title)
                    SfCheckRow("Ethan's tablet", true, {}, supporting = "Netflix installed")
                    SfCheckRow("Nate's tablet", true, {}, supporting = "Netflix installed")
                    SfButton("Add 2 tablets", { showSheet = false }, Modifier.fillMaxWidth())
                }
            }
        }
        Text("SfSplash", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        var splash by remember { mutableStateOf<SfSplashLength?>(null) }
        Row(horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
            SfButton("Play the full splash", { splash = SfSplashLength.Full }, variant = SfButtonVariant.Tonal)
            SfButton("Play the short one", { splash = SfSplashLength.Short }, variant = SfButtonVariant.Tonal)
        }
        splash?.let { length ->
            // A real app wraps its content in SfSplashHost; here a box stands in for the screen.
            Box(Modifier.fillMaxWidth().height(380.dp).background(colors.surfaceContainerHighest)) {
                key(length) { SfSplash(sampleSplash(colors), length, onDone = { splash = null }) }
            }
        }
        Text("Focus handoff", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        FocusHandoffSample()
        Text("SfPlaybackCard", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        PlaybackCardSample()
        Text("SfDialog", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
        SfButton("Show the confirm dialog", { showDialog = true }, variant = SfButtonVariant.Tonal)
        if (showDialog) {
            SfDialog("Remove Ethan's tablet?", "It has to be paired again with a new code.", "Remove", { showDialog = false }, "Keep", { showDialog = false }, destructive = true)
        }
        var showContentDialog by remember { mutableStateOf(false) }
        SfButton("Show a one-button dialog with content", { showContentDialog = true }, variant = SfButtonVariant.Tonal)
        if (showContentDialog) {
            SfDialog("Can't play this yet", { showContentDialog = false }, "OK", { showContentDialog = false }) {
                SfText("This app's links can't be started from here yet.", tone = SfTextTone.Muted)
            }
        }
        var showMenuDialog by remember { mutableStateOf(false) }
        SfButton("Show a menu dialog", { showMenuDialog = true }, variant = SfButtonVariant.Tonal)
        if (showMenuDialog) {
            SfDialog("Grown-ups", { showMenuDialog = false }, confirmLabel = null, dismissLabel = "Cancel") {
                SfButton("Kids profiles", { showMenuDialog = false }, Modifier.fillMaxWidth())
                SfButton("Pair with a new phone", { showMenuDialog = false }, Modifier.fillMaxWidth(), variant = SfButtonVariant.Tonal)
            }
        }
    }
}

private fun palette(c: ColorScheme) = listOf(
    "Primary" to c.primary,
    "Primary container" to c.primaryContainer,
    "Play button" to c.tertiaryContainer,
    "Coral accent" to c.tertiary,
    "Background" to c.background,
    "Card" to c.surfaceContainer,
    "Text" to c.onBackground,
    "Muted text" to c.onSurfaceVariant,
    "Outline" to c.outline,
    "Error" to c.error,
)

@Composable
private fun Swatch(name: String, color: Color) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SfSpacing.m)) {
        Box(
            Modifier.size(44.dp, 28.dp).background(color, MaterialTheme.shapes.small)
                .border(1.dp, colors.onBackground.copy(alpha = 0.12f), MaterialTheme.shapes.small),
        )
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = colors.onBackground)
        Text(hex(color), style = SfCodeStyle, color = colors.onSurfaceVariant)
    }
}

private fun hex(color: Color) = "#" + (color.toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

/** A neutral sample mark: a peak from the dot, on a 108 grid. */
private fun sampleSplash(c: ColorScheme) = SfSplashStyle(
    background = c.primary,
    dot = c.tertiary,
    line = c.onPrimary,
    name = "sample",
    mark = SfSplashMark(
        gridSize = 108f,
        route = Path().apply { moveTo(30f, 72f); lineTo(54f, 34f); lineTo(78f, 72f) },
        dotHome = Offset(30f, 72f),
        dotRadius = 5.2f,
        stroke = 7.4f,
        nodCenter = Offset(54f, 54f),
    ),
    handoff = SfSplashHandoff.Iris,
)

package com.senalflow.ui.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

public object SfSizes {
    /** Smallest size of anything the user taps. */
    public val minTouchTarget: Dp = 48.dp

    /** Tablet row on the Main board. */
    public val listItemMinHeight: Dp = 76.dp

    public val statusDot: Dp = 10.dp

    /** Icons in buttons and rows. */
    public val icon: Dp = 24.dp

    /** The rounded square behind a row's leading icon. */
    public val iconTile: Dp = 44.dp

    /** An app icon in a row's leading slot, with no tile behind it. */
    public val listItemImageTile: Dp = 56.dp

    /** A field for typing a code (AgentSetup board). */
    public val codeField: Dp = 64.dp

    /** Outlined button and field borders. */
    public val border: Dp = 2.dp

    /** The hairline of a divider. */
    public val divider: Dp = 1.dp

    /** Remote board: the coral button, its ring and its icon. */
    public val playButton: Dp = 152.dp
    public val playRing: Dp = 208.dp
    public val playRingStroke: Dp = 4.dp
    public val playIcon: Dp = 64.dp

    /** Diameter of the ring's track, which the progress arc fills, inside a [playRing] box. */
    public val playRingTrack: Dp = 180.dp

    /** Compact height: the smallest the play ring shrinks to; below it the controls scroll instead. */
    public val playRingMin: Dp = 120.dp

    /** Remote board: the four equalizer bars (st-eq), each this wide and at most this tall, this far apart. */
    public val levelBarWidth: Dp = 5.dp
    public val levelBarHeight: Dp = 22.dp
    public val levelBarGap: Dp = 4.dp

    /** Remote board: the placeholder art tile, its corner, and the inset of its corner badge. */
    public val mediaTileWidth: Dp = 88.dp
    public val mediaTileHeight: Dp = 50.dp
    public val mediaTileCorner: Dp = 10.dp
    public val mediaTileInset: Dp = 5.dp

    /** AlreadySaved board A1: the saved tile's round check badge, its check, and how far it sits past the tile's corner. */
    public val mediaTileSavedBadge: Dp = 26.dp
    public val mediaTileSavedCheck: Dp = 14.dp
    public val mediaTileSavedOut: Dp = 6.dp

    /** Remote board: the 10-second skip buttons beside the play button, and their icon. */
    public val skipButton: Dp = 56.dp
    public val skipIcon: Dp = 34.dp

    /** RemoteStates offline frame: the play stand-in between two [skipButton] circles, and the gap between them. */
    public val placeholderPlay: Dp = 96.dp
    public val placeholderGap: Dp = 28.dp

    /** CardsSkips board: the playback card's play button, between two [minTouchTarget] skips [placeholderGap] apart. */
    public val cardPlay: Dp = 56.dp

    /** Link illustration: height with up to two tablets; three need [linkIllustrationTall]. */
    public val linkIllustration: Dp = 84.dp
    public val linkIllustrationTall: Dp = 124.dp
    /** Link illustration on short windows (height class Compact). */
    public val linkIllustrationCompact: Dp = 64.dp
    /** The compact link illustration is at most this wide, so its tablets stay near the phone. */
    public val linkIllustrationCompactMaxWidth: Dp = 210.dp

    /** Trip tab: a card header that opens and closes the card. */
    public val expandHeaderMinHeight: Dp = 64.dp

    /** StartTitle board: a "Play on" row and its check box. */
    public val checkRowMinHeight: Dp = 64.dp
    public val checkBox: Dp = 26.dp

    /** PlayLinkAttach board: a one-of row's ring and the dot inside it. */
    public val radio: Dp = 22.dp
    public val radioDot: Dp = 10.dp

    /** TabletAccess board: the numbered circle of a step, and the check inside it once done. */
    public val stepBadge: Dp = 36.dp
    public val stepCheck: Dp = 20.dp

    /** Tablet badge on a title tile (Main board). */
    public val tabletBadge: Dp = 24.dp

    /** The tablet badge's letter, in dp so it does not grow with the font scale. */
    public val tabletBadgeLetter: Dp = 11.dp

    /** Title tile: the Shows grid's minimum column width, the color band's height and the card's corner. */
    public val titleTileMin: Dp = 160.dp
    public val titleTileBand: Dp = 84.dp
    public val titleTileCorner: Dp = 18.dp

    /** The surface chip around an app icon on a title tile's art. */
    public val appIconChipPad: Dp = 3.dp

    /** Title tile's ring when selected (ShowsWide board). */
    public val titleTileRing: Dp = 3.dp

    /** Gap between the tablet badges on a title tile. */
    public val titleTileBadgeGap: Dp = 6.dp

    /** The empty tile (ShowsEmpty board): its height, and the dash length of its border. */
    public val emptyTileHeight: Dp = 148.dp
    public val emptyTileDash: Dp = 6.dp

    /** Navigation bar and rail: an item's minimum height, the pill behind the selected icon, and the rail's width. */
    public val navItemMinHeight: Dp = 64.dp
    public val navPillWidth: Dp = 56.dp
    public val navPillHeight: Dp = 30.dp
    public val navRailWidth: Dp = 96.dp

    /** Space above a nav item's pill, and between the rail's items. */
    public val navItemTopPad: Dp = 10.dp
    public val navRailGap: Dp = 12.dp

    /** Items entering rise this far (st-rise). */
    public val enterRise: Dp = 14.dp

    /** Things dropping in start this far above (st-drop). */
    public val dropOffset: Dp = 36.dp

    /** The bottom sheet (AddToTrip board): its top corners and its widest. */
    public val sheetCorner: Dp = 28.dp
    public val sheetMaxWidth: Dp = 640.dp

    /** A count on a nav item: its smallest size, and how far it sits out from the icon's top end corner. */
    public val navBadgeMin: Dp = 16.dp
    public val navBadgeOutX: Dp = 12.dp
    public val navBadgeOutY: Dp = 8.dp

    /** The success badge (AgentSetup board); its ring and confetti draw outside it. */
    public val successBadge: Dp = 88.dp

    /** The pairing countdown ring (Pair board). */
    public val countdownRing: Dp = 20.dp
    public val countdownStroke: Dp = 2.5.dp

    /** Widest a phone-style column grows on Medium and Expanded windows (Material's Medium breakpoint). */
    public val readableWidth: Dp = 600.dp

    /** Below this window height a pinned bottom area would leave too little room to scroll. */
    public val pinnedBottomMinHeight: Dp = 440.dp

    /** The sync line (Together board): its dots, their surface ring, the track, and the card's corner. */
    public val syncDot: Dp = 30.dp
    public val syncDotRing: Dp = 3.dp
    public val syncTrack: Dp = 4.dp
    public val syncCorner: Dp = 18.dp

    /** The sync line card's padding: top, sides and bottom. */
    public val syncPadTop: Dp = 22.dp
    public val syncPadSide: Dp = 26.dp
    public val syncPadBottom: Dp = 14.dp

    /** How far a dropped dot moves down off the sync line. */
    public val syncDrop: Dp = 20.dp

    /** A sync dot's letter, in dp so it does not grow with the font scale. */
    public val syncDotLetter: Dp = 13.dp

    /** The mark on a splash screen (SfSplash): its whole grid, centred. */
    public val splashMark: Dp = 200.dp

    /** How far a splash name's letters rise as they arrive. */
    public val splashLetterRise: Dp = 14.dp

    /** The fade at a cut edge of a scrolling column (sfVerticalScroll). */
    public val scrollFade: Dp = 24.dp

    /** The scrollbar thumb of sfVerticalScroll. */
    public val scrollThumbWidth: Dp = 4.dp
}

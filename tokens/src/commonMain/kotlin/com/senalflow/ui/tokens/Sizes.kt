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

    /** A field for typing a code (AgentSetup board). */
    public val codeField: Dp = 64.dp

    /** Outlined button and field borders. */
    public val border: Dp = 2.dp

    /** Remote board: the coral button, its ring and its icon. */
    public val playButton: Dp = 152.dp
    public val playRing: Dp = 208.dp
    public val playRingStroke: Dp = 4.dp
    public val playIcon: Dp = 64.dp

    /** Link illustration: height with up to two tablets; three need [linkIllustrationTall]. */
    public val linkIllustration: Dp = 84.dp
    public val linkIllustrationTall: Dp = 124.dp

    /** Widest a phone-style column grows on Medium and Expanded windows (Material's Medium breakpoint). */
    public val readableWidth: Dp = 600.dp

    /** Below this window height a pinned bottom area would leave too little room to scroll. */
    public val pinnedBottomMinHeight: Dp = 440.dp
}

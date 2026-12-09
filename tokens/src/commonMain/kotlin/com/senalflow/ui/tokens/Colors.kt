package com.senalflow.ui.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** A "needs attention" panel: its fill and the text and icons on it. Material's ColorScheme has no slot for it. */
public class SfWarningColors(public val container: Color, public val onContainer: Color)

/** A title tile's band color and the title text on it. */
public class SfTileColors(public val container: Color, public val onContainer: Color)

/**
 * The Coastal palette: teal leads, coral means play.
 *
 * Values marked "board" come from the Palette board; the rest are the Material teal tonal
 * values the board's dark column was taken from, so no role falls back to Material's purple.
 * `tertiary` is the coral accent; `tertiaryContainer` is the play button, the same coral in both.
 */
public object SfColors {
    private val play = Color(0xFFC24E36) // board, both themes
    private val white = Color(0xFFFFFFFF)

    /** RemoteStates board's needs-attention band (light). */
    public val warningLight: SfWarningColors = SfWarningColors(container = Color(0xFFFFF1DC), onContainer = Color(0xFF5C3A00))

    /** Not on a board: the light band's amber turned around, deep fill and pale text, as Material's dark tones do. */
    public val warningDark: SfWarningColors = SfWarningColors(container = Color(0xFF5C3A00), onContainer = Color(0xFFFFDDB3))

    /** Placeholder art for a show with no picture (the boards' media tile), teal to coral at 135 degrees; both themes. */
    public val placeholderArt: List<Color> = listOf(Color(0xFF00696B), Color(0xFF4FB3B4), Color(0xFFE0644A))

    /** Where the [placeholderArt] colors sit along the gradient. */
    public val placeholderArtStops: List<Float> = listOf(0f, 0.55f, 1f)

    /** A badge over art, such as a running time: white text on dark ink at 45 %; both themes. */
    public val artBadge: Color = Color(0x730E1F1F)
    public val onArtBadge: Color = white

    /** Title tile bands (Main board): six pairs, the same in both themes; a title picks one by index modulo six. */
    public val titleTiles: List<SfTileColors> = listOf(
        SfTileColors(Color(0xFF00696B), white),
        SfTileColors(play, white),
        SfTileColors(Color(0xFF004F50), white),
        SfTileColors(Color(0xFF9ED8D8), Color(0xFF0E1F1F)),
        SfTileColors(Color(0xFFF2B8A8), Color(0xFF0E1F1F)),
        SfTileColors(Color(0xFF2E5E5F), white),
    )

    public val light: ColorScheme = lightColorScheme(
        primary = Color(0xFF00696B), // board
        onPrimary = white,
        primaryContainer = Color(0xFFD2EFEE), // board
        onPrimaryContainer = Color(0xFF004F50),
        inversePrimary = Color(0xFF80D4D5),
        secondary = Color(0xFF4A6363),
        onSecondary = white,
        secondaryContainer = Color(0xFFCCE8E7),
        onSecondaryContainer = Color(0xFF324B4B),
        tertiary = Color(0xFFE0644A), // board: coral accent
        onTertiary = white,
        tertiaryContainer = play,
        onTertiaryContainer = white,
        background = Color(0xFFF4F7F6), // board
        onBackground = Color(0xFF0E1F1F), // board: text
        surface = Color(0xFFF4F7F6),
        onSurface = Color(0xFF0E1F1F),
        surfaceVariant = Color(0xFFDAE5E4),
        onSurfaceVariant = Color(0xFF4A5A59), // board: muted text
        surfaceTint = Color(0xFF00696B),
        inverseSurface = Color(0xFF2B3231),
        inverseOnSurface = Color(0xFFECF2F1),
        error = Color(0xFFB3261E), // board
        onError = white,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF8C1D18),
        outline = Color(0xFFBFC9C8), // board
        outlineVariant = Color(0xFFBFC9C8),
        scrim = Color(0xFF000000),
        surfaceBright = Color(0xFFF4F7F6),
        surfaceDim = Color(0xFFD5DBDA),
        // Small steps from the background toward the white card, so each level separates.
        surfaceContainerLowest = Color(0xFFFCFDFD),
        surfaceContainerLow = Color(0xFFF9FBFA),
        surfaceContainer = white, // board: card
        surfaceContainerHigh = Color(0xFFE3E9E8),
        surfaceContainerHighest = Color(0xFFDDE4E3),
    )

    public val dark: ColorScheme = darkColorScheme(
        primary = Color(0xFF80D4D5), // board
        onPrimary = Color(0xFF003737),
        primaryContainer = Color(0xFF004F50), // board
        onPrimaryContainer = Color(0xFF9CF1F0),
        inversePrimary = Color(0xFF00696B),
        secondary = Color(0xFFB0CCCB),
        onSecondary = Color(0xFF1B3534),
        secondaryContainer = Color(0xFF324B4B),
        onSecondaryContainer = Color(0xFFCCE8E7),
        tertiary = Color(0xFFFFB4A3), // board: coral accent
        onTertiary = Color(0xFF5D1708),
        tertiaryContainer = play,
        onTertiaryContainer = white,
        background = Color(0xFF0E1514), // board
        onBackground = Color(0xFFDDE4E3), // board: text
        surface = Color(0xFF0E1514),
        onSurface = Color(0xFFDDE4E3),
        surfaceVariant = Color(0xFF3F4948),
        onSurfaceVariant = Color(0xFFBEC9C8), // board: muted text
        surfaceTint = Color(0xFF80D4D5),
        inverseSurface = Color(0xFFDDE4E3),
        inverseOnSurface = Color(0xFF2B3231),
        error = Color(0xFFFFB4AB), // board
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF889392),
        outlineVariant = Color(0xFF3F4948),
        scrim = Color(0xFF000000),
        surfaceBright = Color(0xFF343A3A),
        surfaceDim = Color(0xFF0E1514),
        surfaceContainerLowest = Color(0xFF090F0F),
        surfaceContainerLow = Color(0xFF161D1D),
        surfaceContainer = Color(0xFF1A2121), // board: card
        surfaceContainerHigh = Color(0xFF252B2B),
        surfaceContainerHighest = Color(0xFF303636),
    )
}

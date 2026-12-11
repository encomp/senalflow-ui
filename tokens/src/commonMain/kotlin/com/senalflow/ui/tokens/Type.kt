package com.senalflow.ui.tokens

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.senalflow.ui.tokens.resources.Res
import com.senalflow.ui.tokens.resources.jetbrains_mono_medium
import com.senalflow.ui.tokens.resources.jetbrains_mono_semibold
import com.senalflow.ui.tokens.resources.manrope_bold
import com.senalflow.ui.tokens.resources.manrope_extrabold
import com.senalflow.ui.tokens.resources.manrope_medium
import com.senalflow.ui.tokens.resources.manrope_regular
import com.senalflow.ui.tokens.resources.manrope_semibold
import org.jetbrains.compose.resources.Font

/** Manrope for everything (Type board, option B). Composable because fonts are resources. */
public val SfTypography: Typography
    @Composable get() {
        val fonts = listOf(
            Font(Res.font.manrope_regular, FontWeight.Normal),
            Font(Res.font.manrope_medium, FontWeight.Medium),
            Font(Res.font.manrope_semibold, FontWeight.SemiBold),
            Font(Res.font.manrope_bold, FontWeight.Bold),
            Font(Res.font.manrope_extrabold, FontWeight.ExtraBold),
        )
        return remember(fonts) { typography(FontFamily(fonts)) }
    }

private fun typography(manrope: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = manrope, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = manrope, fontWeight = FontWeight.Bold),
        // Board: screen title, 40/46 bold.
        displaySmall = TextStyle(fontFamily = manrope, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 46.sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = manrope, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        // Board: tablet name, 22/28 semibold.
        titleLarge = TextStyle(fontFamily = manrope, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleMedium = base.titleMedium.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        // Board: body, 16/24 regular.
        bodyLarge = TextStyle(fontFamily = manrope, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = manrope),
        bodySmall = base.bodySmall.copy(fontFamily = manrope),
        // Board: button label, 16 semibold.
        labelLarge = TextStyle(fontFamily = manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
        labelMedium = base.labelMedium.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(fontFamily = manrope, fontWeight = FontWeight.SemiBold),
    )
}

/** JetBrains Mono, for the pairing code only (Type board: 16 semibold, 1 sp tracking). */
public val SfCodeStyle: TextStyle
    @Composable get() {
        val fonts = listOf(
            Font(Res.font.jetbrains_mono_medium, FontWeight.Medium),
            Font(Res.font.jetbrains_mono_semibold, FontWeight.SemiBold),
        )
        return remember(fonts) {
            TextStyle(fontFamily = FontFamily(fonts), fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = 1.sp)
        }
    }

/**
 * [SfCodeStyle] for a field typing the code. The board's 22 sp would clip the 25-character code in a Fire HD 8
 * portrait pane, so 18 sp with tighter tracking: the whole code is about 283 dp wide.
 */
public val SfCodeFieldStyle: TextStyle
    @Composable get() = SfCodeStyle.copy(fontSize = 18.sp, letterSpacing = 0.5.sp)

/** Text sizes outside the Material scale, for one component each (Main board). */
public object SfTextSizes {
    /** A title tile's name on its color band. */
    public val tileTitle: TextUnit = 17.sp

    /** A title tile's service line. */
    public val tileSupporting: TextUnit = 13.sp

    /** The 3-2-1 count on the play button. */
    public val playCount: TextUnit = 64.sp
}

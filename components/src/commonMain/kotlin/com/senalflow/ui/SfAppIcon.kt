package com.senalflow.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp

/**
 * A streaming app's launcher icon: [image] clipped to a rounded square, or, when the app is not installed ([image] null),
 * the first letter of [name] on a primary-container tile. [size] is the square's side. Decoration: the app's name always
 * sits beside it, so TalkBack skips it. The letter's size is [size] in dp, so it never grows with the font setting.
 */
@Composable
public fun SfAppIcon(image: ImageBitmap?, name: String, size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * CORNER)
    val box = modifier.size(size).clip(shape).clearAndSetSemantics {} // the letter is never read
    if (image != null) {
        Image(image, null, box, contentScale = ContentScale.Crop)
    } else {
        val colors = MaterialTheme.colorScheme
        val font = with(LocalDensity.current) { (size * LETTER).toSp() }
        Box(box.background(colors.primaryContainer), contentAlignment = Alignment.Center) {
            Text(
                firstChar(name),
                color = colors.primary, fontSize = font, lineHeight = font, fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

private const val CORNER = 0.28f
private const val LETTER = 0.5f

/** The first character, uppercased; both halves of a surrogate pair (an emoji), "?" for a blank name. */
private fun firstChar(name: String): String {
    val n = name.trim()
    return n.take(if (n.firstOrNull()?.isHighSurrogate() == true) 2 else 1).uppercase().ifEmpty { "?" }
}

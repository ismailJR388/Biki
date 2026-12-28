// the "Fluid motion" theme: glass surfaces, soft colour glows and a springy dock. it only changes how things look, every button and page stays where it is

package com.mochyy.mochymusic.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp

object FluidMotion {
    /** set from the Theme setting; a state, so whatever read it redraws when the theme is switched */
    var on: Boolean by mutableStateOf(false)

    val Base = Color(0xFF05040B)
    val Violet = Color(0xFF8B5CF6)
    val Blue = Color(0xFF3B82F6)
    val Pink = Color(0xFFEC4899)
    val Orange = Color(0xFFFF8A3D)

    /** the frosted colour of the dock and the mini player */
    val Chrome = Color(0xFF17142A)

    /** fills for cards and tiles, clear enough for the glows to come through */
    val Card = Color.White.copy(alpha = 0.085f)
    val CardHigh = Color.White.copy(alpha = 0.13f)
    val CardLow = Color.White.copy(alpha = 0.055f)

    /** the sheet on the Biki page, solid enough to keep its words readable */
    val Sheet = Color(0xF20E0C1A)

    /** light catching the top edge of a glass surface */
    val Rim = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.22f),
        0.45f to Color.White.copy(alpha = 0.05f),
        1f to Color.White.copy(alpha = 0.10f),
    )

    /** the sheen across the face of a glass bar */
    val Sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.12f),
        0.5f to Color.White.copy(alpha = 0.02f),
        1f to Color.White.copy(alpha = 0.06f),
    )

    val Capsule = RoundedCornerShape(percent = 50)

    val ChromeDrop = Shadow(radius = 24.dp, color = Color.Black.copy(alpha = 0.55f), spread = 1.dp)

    val Glow = Shadow(radius = 22.dp, color = Color(0xFF8B5CF6).copy(alpha = 0.45f), spread = 1.dp)
}

/** the near black page with violet, orange, blue and pink light on it; does nothing while the theme is off */
fun Modifier.fluidBackdrop(): Modifier {
    if (!FluidMotion.on) return this
    return drawWithCache {
        val w = size.width
        val h = size.height
        val reach = maxOf(w, 1f)
        fun light(color: Color, x: Float, y: Float, radius: Float): Brush =
            Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = Offset(x, y), radius = radius)
        val lights = listOf(
            light(FluidMotion.Violet.copy(alpha = 0.34f), w * 0.02f, h * 0.08f, reach * 0.95f),
            light(FluidMotion.Orange.copy(alpha = 0.18f), w * 1.02f, h * 0.24f, reach * 0.75f),
            light(FluidMotion.Blue.copy(alpha = 0.22f), w * 0.00f, h * 0.62f, reach * 0.85f),
            light(FluidMotion.Pink.copy(alpha = 0.20f), w * 1.00f, h * 0.88f, reach * 0.85f),
        )
        onDrawBehind {
            drawRect(FluidMotion.Base)
            lights.forEach { drawRect(brush = it) }
        }
    }
}

/** the lit edge of a glass card; does nothing while the theme is off */
fun Modifier.fluidRim(shape: Shape): Modifier =
    if (FluidMotion.on) border(1.dp, FluidMotion.Rim, shape) else this

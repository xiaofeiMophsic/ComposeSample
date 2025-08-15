package com.mophsic.composesample.ui.widgets

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies a custom drop shadow effect to the composable.
 * This modifier provides more control over shadow properties like offset and blur
 * compared to the standard `Modifier.shadow()`.
 *
 * Note: This modifier draws the shadow *behind* the content.
 *
 * @param shape The shape of the shadow, which should match the composable's shape.
 * @param color The color of the shadow.
 * @param blur The blur radius of the shadow. A larger value creates a softer, more diffused shadow.
 * @param offsetY The vertical offset of the shadow. Positive values move the shadow down.
 * @param offsetX The horizontal offset of the shadow. Positive values move the shadow to the right.
 *
 * @return A [Modifier] that applies the drop shadow effect.
 *
 * Example usage:
 * ```
 * Box(
 *     modifier = Modifier
 *         .size(100.dp)
 *         .dropShadow(
 *             shape = RoundedCornerShape(12.dp),
 *             color = Color.Black.copy(alpha = 0.4f),
 *             blur = 15.dp,
 *             offsetX = 8.dp,
 *             offsetY = 8.dp
 *         )
 *         .background(Color.White, RoundedCornerShape(12.dp))
 * )
 * ```
 */
fun Modifier.dropShadow(
    shape: Shape,
    color: Color = Color.Black,
    blur: Dp = 10.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp
): Modifier = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()

        // Apply blur effect
        if (blur.toPx() > 0) {
            frameworkPaint.maskFilter = android.graphics.BlurMaskFilter(
                blur.toPx(),
                android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }
        // Set shadow color
        frameworkPaint.color = color.toArgb()

        // Get the outline of the shape
        val outline = shape.createOutline(size, layoutDirection, this)

        // Draw the shadow by translating the canvas and drawing the outline
        canvas.save()
        canvas.translate(offsetX.toPx(), offsetY.toPx())
        canvas.drawOutline(outline, paint)
        canvas.restore()
    }
}

/**
 * Applies a custom inner shadow effect to the composable.
 * This creates a "depressed" or "inset" look.
 *
 * Note: This modifier draws the shadow *on top* of the content and uses a blend mode
 * to create the inner shadow effect. It should be placed *after* the background modifier
 * and *before* content modifiers like `padding` or `clip`. For best results, ensure the
 * composable has a solid background color that matches the parent's background.
 *
 * @param shape The shape of the composable. The shadow will be clipped to this shape.
 * @param color The color of the shadow.
 * @param blur The blur radius of the shadow.
 * @param offsetY The vertical offset of the shadow.
 * @param offsetX The horizontal offset of the shadow.
 * @param spread The spread of the shadow, making it larger or smaller.
 *
 * @return A [Modifier] that applies the inner shadow effect.
 *
 * Example usage:
 * ```
 * Box(
 *     modifier = Modifier
 *         .size(150.dp)
 *         .clip(RoundedCornerShape(20.dp)) // Clip is important for shape
 *         .innerShadow(
 *             shape = RoundedCornerShape(20.dp),
 *             color = Color.Black.copy(alpha = 0.5f),
 *             blur = 25.dp,
 *             offsetY = 8.dp,
 *             offsetX = 8.dp
 *         )
 *         .background(Color(0xFFE0E0E0)) // Match background for inset effect
 * )
 * ```
 */
fun Modifier.innerShadow(
    shape: Shape,
    color: Color = Color.Black,
    blur: Dp = 10.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp,
    spread: Dp = 0.dp
): Modifier = this.drawWithContent {
    // 1. Draw the original content
    drawContent()

    // 2. Draw the inner shadow
    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()

        // Apply blur effect
        if (blur.toPx() > 0) {
            frameworkPaint.maskFilter = android.graphics.BlurMaskFilter(
                blur.toPx(),
                android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }
        // Set shadow color
        frameworkPaint.color = color.toArgb()

        // Calculate spread effect
        val spreadPx = spread.toPx()
        val left = -spreadPx + offsetX.toPx()
        val top = -spreadPx + offsetY.toPx()
        val right = size.width + spreadPx + offsetX.toPx()
        val bottom = size.height + spreadPx + offsetY.toPx()

        // Use DstOut blend mode to create the "cut-out" effect
        canvas.saveLayer(size.toRect(), paint.apply { blendMode = BlendMode.DstOut })

        // Draw a rectangle that will act as the shadow source
        canvas.drawRect(
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            paint = paint
        )

        // Get the outline of the original shape
        val outline = shape.createOutline(size, layoutDirection, this)
        // Draw the shape outline to define the "cut-out" area
        canvas.drawOutline(outline, Paint().apply {
            this.color = Color.White // Color doesn't matter here, only alpha channel
            blendMode = BlendMode.Clear
        })

        // Restore the canvas to apply the blend mode
        canvas.restore()
    }
}

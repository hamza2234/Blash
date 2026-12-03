/*
 * Copyright (c) 2025 Vitor Pamplona
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
 * Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.vitorpamplona.amethyst.commons.account.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/** The Balash mark: an emerald shopping bag with a play cutout and an amber deal dot. */
@Composable
fun BalashLogo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.minDimension
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF00E0A8), Color(0xFF00795A))),
            size = Size(w, w),
            cornerRadius = CornerRadius(w * 0.28f),
        )

        val bodyLeft = w * 0.21f
        val bodyTop = w * 0.36f
        val bodyWidth = w * 0.58f
        val bodyHeight = w * 0.42f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(w * 0.08f),
        )

        val handle =
            Path().apply {
                moveTo(w * 0.35f, w * 0.38f)
                cubicTo(w * 0.35f, w * 0.16f, w * 0.65f, w * 0.16f, w * 0.65f, w * 0.38f)
            }
        drawPath(handle, Color.White, style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))

        val play =
            Path().apply {
                moveTo(w * 0.43f, w * 0.45f)
                lineTo(w * 0.43f, w * 0.69f)
                lineTo(w * 0.63f, w * 0.57f)
                close()
            }
        drawPath(play, Color(0xFF00795A))

        drawCircle(Color(0xFFFFB020), radius = w * 0.075f, center = Offset(w * 0.78f, w * 0.22f))
    }
}

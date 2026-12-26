/*
 * Copyright (C) 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.deskclock.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AttributeSet
import android.widget.TextClock

import com.android.deskclock.MoveScreensaverRunnable

import kotlin.math.ceil
import kotlin.math.min

/**
 * A single line clock that is centered within its bounds and never larger than them.
 *
 * TextView positions and auto-sizes text by its line height, which includes empty space above and
 * below the digits. This class uses the visible height of the digits instead, so the time is truly
 * centered and can grow until it touches the margins.
 */
class FittingTextClock @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : TextClock(context, attrs) {
    /** `true` to use the largest size that fits, `false` to use [getTextSize] if it fits. */
    var fillBounds = true
        set(value) {
            field = value
            invalidate()
        }

    private val mPaint = TextPaint()
    private val mDigitBounds = Rect()

    /** Keeps the text within the bounds while [MoveScreensaverRunnable] moves this view. */
    private val mMargin = MoveScreensaverRunnable.getMaxOffset(this)

    override fun onDraw(canvas: Canvas) {
        val text = text
        if (text.isEmpty()) {
            return
        }

        // Text scales linearly, so a single measurement at any size yields the size that fits.
        mPaint.set(paint)
        mPaint.color = currentTextColor
        mPaint.textSize = MEASURE_TEXT_SIZE
        mPaint.getTextBounds("0", 0, 1, mDigitBounds)
        val fittingScale = min(
                (width - 2 * mMargin) / Layout.getDesiredWidth(text, mPaint),
                (height - 2 * mMargin) / mDigitBounds.height())
        val fittingSize = MEASURE_TEXT_SIZE * fittingScale

        mPaint.textSize = if (fillBounds) fittingSize else min(fittingSize, textSize)
        mPaint.getTextBounds("0", 0, 1, mDigitBounds)
        val textWidth = Layout.getDesiredWidth(text, mPaint)
        // A Layout is needed to honor the spans that style the am/pm label.
        val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, mPaint, ceil(textWidth).toInt() + 1)
                .build()

        canvas.save()
        canvas.translate(scrollX + (width - textWidth) / 2,
                scrollY + height / 2f - mDigitBounds.exactCenterY() - layout.getLineBaseline(0))
        layout.draw(canvas)
        canvas.restore()
    }

    companion object {
        private const val MEASURE_TEXT_SIZE = 100f
    }
}

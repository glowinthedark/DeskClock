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

package com.android.deskclock

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.view.Window
import android.view.WindowManager.LayoutParams

import com.android.deskclock.widget.FittingTextClock

/**
 * User preferences of the desk clock; default values must match those in settings.xml and
 * screensaver_settings.xml.
 */
object DeskClockStyle {
    /** @return `true` iff the screen must stay on even when the device runs on battery */
    fun isAlwaysOn(context: Context): Boolean =
            DeskClockApplication.getDefaultSharedPreferences(context)
                    .getBoolean("desk_clock_always_on", true)

    /** Lets the `window` cover the whole screen, including the area around the camera. */
    fun drawBehindCutout(window: Window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val attributes = window.attributes
            attributes.layoutInDisplayCutoutMode =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    } else {
                        LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
            window.attributes = attributes
        }
    }

    /** Dims the `clockView`, which is drawn on black, to the brightness chosen by the user. */
    fun applyBrightness(clockView: View) {
        val percent = DeskClockApplication.getDefaultSharedPreferences(clockView.context)
                .getInt("desk_clock_brightness", 25)
        val paint = Paint()
        paint.alpha = 255 * percent / 100
        clockView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
    }

    /** Applies the time format, the font and its size in the current orientation to `clock`. */
    fun apply(clock: FittingTextClock) {
        val context = clock.context
        val prefs = DeskClockApplication.getDefaultSharedPreferences(context)

        val showAmPm = prefs.getBoolean("desk_clock_show_am_pm", false)
        clock.format12Hour = Utils.get12ModeFormat(
                amPmRatio = if (showAmPm) 0.4f else 0f, includeSeconds = false)

        val font = prefs.getString("desk_clock_font", "myriad_pro_bold_condensed.ttf")!!
        clock.typeface = if (font.endsWith(".ttf")) {
            Typeface.createFromAsset(context.assets, "fonts/$font")
        } else {
            Typeface.create(font, Typeface.NORMAL)
        }

        val size = if (Utils.isLandscape(context)) {
            prefs.getInt("desk_clock_font_size_land", 218)
        } else {
            prefs.getInt("desk_clock_font_size_port", 116)
        }
        clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, size.toFloat())
        clock.fillBounds = prefs.getBoolean("desk_clock_fill_screen", true)
    }
}

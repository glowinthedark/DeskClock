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

import android.animation.Animator
import android.view.View
import android.view.animation.DecelerateInterpolator

import com.android.deskclock.uidata.UiDataModel

import kotlin.math.abs

/**
 * This runnable slowly moves [mSaverView] around its original position, by a few pixels each
 * minute, to avoid burn-in while the clock still appears centered.
 */
class MoveScreensaverRunnable(
    /** The display that is moved.  */
    private val mSaverView: View
) : Runnable {
    private val mMaxOffset = getMaxOffset(mSaverView)

    /** The fade in animation, if any; used to gracefully stop the animation.  */
    private var mActiveAnimator: Animator? = null

    /** Start or restart the movement of the saver view. */
    fun start() {
        // Stop any existing animations or callbacks.
        stop()

        run()
        mActiveAnimator = AnimatorUtils.getAlphaAnimator(mSaverView, 0f, 1f).apply {
            duration = FADE_TIME
            interpolator = DecelerateInterpolator()
            start()
        }

        // Schedule callbacks every minute to adjust the position of mSaverView.
        UiDataModel.uiDataModel.addMinuteCallback(this, 0)
    }

    /** Stop the movement of the saver view. */
    fun stop() {
        UiDataModel.uiDataModel.removePeriodicCallback(this)

        // End any animation currently running.
        mActiveAnimator?.end()
        mActiveAnimator = null
    }

    override fun run() {
        Utils.enforceMainLooper()

        val minute = System.currentTimeMillis() / 60_000
        mSaverView.translationX = mMaxOffset * zigzag(minute, PERIOD_X)
        mSaverView.translationY = mMaxOffset * zigzag(minute, PERIOD_Y)
    }

    companion object {
        /** The duration of the fade in animation.  */
        private const val FADE_TIME = 3000L

        /** Minutes per back and forth movement; both are prime so that the path rarely repeats. */
        private const val PERIOD_X = 83
        private const val PERIOD_Y = 521

        private const val MAX_OFFSET_DP = 8

        /** @return the maximum distance in pixels between a view and its original position */
        fun getMaxOffset(view: View): Float = MAX_OFFSET_DP * view.resources.displayMetrics.density

        /** @return a value that moves linearly from 1 to -1 and back once per `period` */
        private fun zigzag(minute: Long, period: Int): Float =
                abs((minute % period) * 4f / period - 2) - 1
    }
}

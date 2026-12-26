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
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.provider.Settings.System.SCREEN_OFF_TIMEOUT

/**
 * Raises the system screen timeout to its maximum while the desk clock is shown.
 *
 * The original timeout is stored on disk before it is replaced, so that it can also be restored
 * after this process was killed.
 */
object ScreenTimeout {
    private const val KEY_ORIGINAL_TIMEOUT = "desk_clock_original_screen_timeout"

    /** About 24.8 days; the settings app offers at most 30 minutes. */
    private const val MAX_TIMEOUT = Int.MAX_VALUE

    /** @return `true` iff the user allowed this app to modify system settings */
    fun isAllowed(context: Context): Boolean = Settings.System.canWrite(context)

    /** @return an intent that lets the user allow this app to modify system settings */
    fun createPermissionIntent(context: Context): Intent =
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:" + context.packageName))

    fun raise(context: Context) {
        val timeout = getTimeout(context)
        if (timeout == MAX_TIMEOUT || !isAllowed(context)) {
            return
        }
        DeskClockApplication.getDefaultSharedPreferences(context).edit()
                .putInt(KEY_ORIGINAL_TIMEOUT, timeout)
                .commit()
        Settings.System.putInt(context.contentResolver, SCREEN_OFF_TIMEOUT, MAX_TIMEOUT)
    }

    /** Undoes [raise], unless the timeout was changed by someone else in the meantime. */
    fun restore(context: Context) {
        val prefs = DeskClockApplication.getDefaultSharedPreferences(context)
        if (!prefs.contains(KEY_ORIGINAL_TIMEOUT) || !isAllowed(context)) {
            return
        }
        if (getTimeout(context) == MAX_TIMEOUT) {
            Settings.System.putInt(context.contentResolver, SCREEN_OFF_TIMEOUT,
                    prefs.getInt(KEY_ORIGINAL_TIMEOUT, MAX_TIMEOUT))
        }
        prefs.edit().remove(KEY_ORIGINAL_TIMEOUT).apply()
    }

    private fun getTimeout(context: Context): Int =
            Settings.System.getInt(context.contentResolver, SCREEN_OFF_TIMEOUT, MAX_TIMEOUT)
}

/*
 * SPDX-FileCopyrightText: 2027 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.clipboard

import android.content.Context
import androidx.preference.PreferenceManager

/**
 * User-controlled, app-wide opt-in for detecting Android's system Copy action.
 *
 * The detector observes only the action label; clipboard contents are read by
 * ClipboardFloatingActivity through KDE Connect's existing handoff.
 */
object ClipboardAutoSend {
    const val PREFERENCE_KEY = "clipboard_auto_send_after_copy"

    fun isEnabled(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context)
            .getBoolean(PREFERENCE_KEY, false)
}

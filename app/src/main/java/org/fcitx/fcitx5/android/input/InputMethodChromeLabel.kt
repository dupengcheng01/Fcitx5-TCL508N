/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 Fcitx5 for Android Contributors
 */

package org.fcitx.fcitx5.android.input

import org.fcitx.fcitx5.android.core.InputMethodEntry

/**
 * The active input method name shown by the compact T9 chrome.
 *
 * The text used to be produced only by the T9 space bar. The compact layout hides that key row,
 * so the toolbar label needs the identical string; one formatter keeps the two surfaces from
 * disagreeing about which input method and T9 mode is active.
 */
object InputMethodChromeLabel {
    fun format(ime: InputMethodEntry, modeLabel: String?): String = buildString {
        append(ime.displayName)
        val suffix = modeLabel ?: ime.subMode.run {
            label.ifEmpty { name.ifEmpty { null } }
        }
        suffix?.let { append(" (").append(it).append(')') }
    }
}

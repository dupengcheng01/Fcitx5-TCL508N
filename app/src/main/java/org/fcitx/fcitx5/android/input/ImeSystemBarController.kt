/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 Fcitx5 for Android Contributors
 */

package org.fcitx.fcitx5.android.input

import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController

/**
 * Reclaims the system navigation area while the compact IME chrome is on screen.
 *
 * The request is scoped to the IME window: no global setting, no overlay, and nothing that
 * survives [restoreNavigationBar]. The device stays in charge of whether the bar may actually
 * go away, so a ROM that refuses it keeps its navigation area and only loses the extra space.
 */
class ImeSystemBarController {

    private var controlledWindow: Window? = null

    @Suppress("DEPRECATION")
    fun hideNavigationBar(window: Window) {
        controlledWindow = window
        val decorView = window.decorView
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.apply {
                // Transient bars stay reachable with an edge swipe, so hiding the navigation area
                // can never trap the user on a device without hardware navigation keys.
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsets.Type.navigationBars())
            }
        } else {
            decorView.systemUiVisibility = decorView.systemUiVisibility or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }

    @Suppress("DEPRECATION")
    fun restoreNavigationBar() {
        val window = controlledWindow ?: return
        controlledWindow = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.apply {
                show(WindowInsets.Type.navigationBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
            }
        } else {
            window.decorView.systemUiVisibility = window.decorView.systemUiVisibility and
                (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY).inv()
        }
    }
}

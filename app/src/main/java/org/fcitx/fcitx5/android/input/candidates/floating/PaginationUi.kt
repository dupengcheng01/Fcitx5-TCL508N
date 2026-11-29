/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2024 Fcitx5 for Android Contributors
 */

package org.fcitx.fcitx5.android.input.candidates.floating

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import androidx.annotation.DrawableRes
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.theme.Theme
import org.fcitx.fcitx5.android.utils.styledFloat
import splitties.dimensions.dp
import splitties.resources.drawable
import splitties.views.dsl.constraintlayout.before
import splitties.views.dsl.constraintlayout.centerVertically
import splitties.views.dsl.constraintlayout.constraintLayout
import splitties.views.dsl.constraintlayout.endOfParent
import splitties.views.dsl.constraintlayout.lParams
import splitties.views.dsl.core.Ui
import splitties.views.dsl.core.add
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.textView
import splitties.views.imageDrawable

class PaginationUi(override val ctx: Context, val theme: Theme) : Ui {

    private fun createIcon(@DrawableRes icon: Int) = imageView {
        imageTintList = ColorStateList.valueOf(theme.keyTextColor)
        imageDrawable = drawable(icon)
        scaleType = ImageView.ScaleType.CENTER_CROP
        isClickable = true
    }

    val prevIcon = createIcon(R.drawable.ic_baseline_arrow_prev_24)
    val nextIcon = createIcon(R.drawable.ic_baseline_arrow_next_24)
    private val pageNumber = textView {
        gravity = Gravity.CENTER
        textSize = 11f
        includeFontPadding = false
        setTextColor(theme.candidateCommentColor)
        minWidth = dp(20)
        isSingleLine = true
        isFocusable = false
        isFocusableInTouchMode = false
    }

    private val disabledAlpha = styledFloat(android.R.attr.disabledAlpha)

    override val root = constraintLayout {
        val w = dp(10)
        val h = dp(20)
        add(pageNumber, lParams(WRAP_CONTENT, h) {
            centerVertically()
            endOfParent()
        })
        add(nextIcon, lParams(w, h) {
            centerVertically()
            before(pageNumber)
        })
        add(prevIcon, lParams(w, h) {
            centerVertically()
            before(nextIcon)
        })
    }

    fun update(
        hasPrev: Boolean,
        hasNext: Boolean,
        currentPage: Int,
        showArrows: Boolean
    ) {
        prevIcon.visibility = if (showArrows) View.VISIBLE else View.GONE
        nextIcon.visibility = if (showArrows) View.VISIBLE else View.GONE
        prevIcon.alpha = if (hasPrev) 1f else disabledAlpha
        nextIcon.alpha = if (hasNext) 1f else disabledAlpha
        pageNumber.text = currentPage.coerceAtLeast(1).toString()
        pageNumber.contentDescription = "Page ${currentPage.coerceAtLeast(1)}"
    }
}

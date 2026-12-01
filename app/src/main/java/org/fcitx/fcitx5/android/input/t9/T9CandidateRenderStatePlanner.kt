/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 Fcitx5 for Android Contributors
 */

package org.fcitx.fcitx5.android.input.t9

import org.fcitx.fcitx5.android.core.FcitxEvent
import org.fcitx.fcitx5.android.core.FormattedText
import org.fcitx.fcitx5.android.input.candidates.floating.FloatingCandidatesOrientation

object T9CandidateRenderStatePlanner {
    data class Input(
        val inputPanel: FcitxEvent.InputPanelEvent.Data,
        val candidates: FcitxEvent.PagedCandidateEvent.Data,
        val orientation: FloatingCandidatesOrientation,
        val usesSmartEnglish: Boolean,
        val usesPendingPunctuation: Boolean,
        val chineseT9Active: Boolean,
        val suppressEmptyCandidates: Boolean,
        val hasActiveInput: Boolean,
        val presentationState: T9PresentationState?,
        val focus: T9CandidateFocus
    )

    fun plan(input: Input): T9CandidateRenderState {
        val panel = if (input.suppressEmptyCandidates) {
            FcitxEvent.InputPanelEvent.Data()
        } else {
            input.presentationState?.topReading?.let {
                FcitxEvent.InputPanelEvent.Data(
                    it,
                    input.inputPanel.auxUp,
                    input.inputPanel.auxDown
                )
            } ?: input.inputPanel
        }
        val readingOptions = if (input.suppressEmptyCandidates) {
            emptyList()
        } else {
            input.presentationState?.readingOptions ?: emptyList()
        }
        return T9CandidateRenderState(
            panel = panel,
            candidates = input.candidates,
            orientation = input.orientation,
            showShortcutLabels = shouldShowShortcutLabels(input),
            // Punctuation choices are visually equivalent controls, so the final symbol must
            // not inherit the word candidate tail compaction rule.
            shortcutStyle = if (input.usesPendingPunctuation) {
                T9ShortcutCandidateStyle.UNIFORM_COMPACT
            } else {
                T9ShortcutCandidateStyle.ADAPTIVE_TAIL
            },
            candidateStatus = input.presentationState?.candidateStatus,
            hideCandidateComment = input.chineseT9Active,
            reservePreeditRow = !input.suppressEmptyCandidates &&
                input.presentationState?.reserveTopReadingRow == true,
            readingOptions = readingOptions,
            pinyinUseT9 = input.chineseT9Active,
            focus = input.focus,
            // The candidate bar is chrome, not a cursor popup: it stays directly above the
            // toolbar so it never jumps with the editor cursor or covers the input line.
            preferAboveInputPanel = true,
            shouldShow = shouldShow(input)
        )
    }

    // TCL 508N uses the D-pad for candidate focus. Numeric keys are reserved for text input
    // and must never be advertised as candidate shortcuts.
    private fun shouldShowShortcutLabels(input: Input): Boolean = false

    private fun shouldShow(input: Input): Boolean =
        !input.suppressEmptyCandidates && input.hasActiveInput && evaluateVisibility(
            inputPanel = input.inputPanel,
            topReading = input.presentationState?.topReading,
            readingRowVisible = input.presentationState?.readingRowVisible == true,
            hasVisibleCandidates = input.candidates.candidates.isNotEmpty(),
            hasCandidateStatus = input.presentationState?.candidateStatus != null
        )

    private fun evaluateVisibility(
        inputPanel: FcitxEvent.InputPanelEvent.Data,
        topReading: FormattedText?,
        readingRowVisible: Boolean,
        hasVisibleCandidates: Boolean,
        hasCandidateStatus: Boolean
    ): Boolean =
        inputPanel.preedit.isNotEmpty() ||
            hasVisibleCandidates ||
            inputPanel.auxUp.isNotEmpty() ||
            inputPanel.auxDown.isNotEmpty() ||
            topReading?.isNotEmpty() == true ||
            readingRowVisible ||
            hasCandidateStatus
}

package com.javdc.tussapp.presentation.util

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.core.view.updatePadding

/**
 * Adjust the padding of the view to apply the specified insets.
 *
 * @param types The types of insets to apply.
 * @param ignoreLeft If true, ignore the left inset.
 * @param ignoreTop If true, ignore the top inset.
 * @param ignoreRight If true, ignore the right inset.
 * @param ignoreBottom If true, ignore the bottom inset.
 */
fun View.applySafeInsets(
    types: List<Int> = listOf(Type.systemBars(), Type.displayCutout(), Type.ime()),
    ignoreLeft: Boolean = false,
    ignoreTop: Boolean = false,
    ignoreRight: Boolean = false,
    ignoreBottom: Boolean = false,
) {
    val initialPaddingLeft = paddingLeft
    val initialPaddingTop = paddingTop
    val initialPaddingRight = paddingRight
    val initialPaddingBottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val insets = windowInsets.getInsets(types.bitwiseOr())
        view.updatePadding(
            left = initialPaddingLeft + (if (ignoreLeft) 0 else insets.left),
            top = initialPaddingTop + (if (ignoreTop) 0 else insets.top),
            right = initialPaddingRight + (if (ignoreRight) 0 else insets.right),
            bottom = initialPaddingBottom + (if (ignoreBottom) 0 else insets.bottom),
        )

        // Return the window insets without the consumed insets
        val allConsumed = !ignoreLeft && !ignoreTop && !ignoreRight && !ignoreBottom
        val builder = WindowInsetsCompat.Builder(windowInsets)
        types.forEach { type ->
            if (allConsumed) {
                builder.setInsets(type, Insets.NONE)
            } else {
                val originalTypeInsets = windowInsets.getInsets(type)
                builder.setInsets(
                    type,
                    Insets.of(
                        if (ignoreLeft) originalTypeInsets.left else 0,
                        if (ignoreTop) originalTypeInsets.top else 0,
                        if (ignoreRight) originalTypeInsets.right else 0,
                        if (ignoreBottom) originalTypeInsets.bottom else 0,
                    ),
                )
            }
        }
        builder.build()
    }
}

private fun List<Int>.bitwiseOr() = reduce { acc, value -> acc or value }

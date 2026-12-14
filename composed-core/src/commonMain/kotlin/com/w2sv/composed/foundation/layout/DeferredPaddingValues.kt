package com.w2sv.composed.foundation.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * [PaddingValues] that evaluates the corresponding provider on each padding calculation.
 * Start and end follow the layout direction, and omitted providers return `0.dp`.
 *
 * Pass this to [padding] to defer reads of animated or other snapshot state until layout.
 */
data class DeferredPaddingValues(
    private val start: (() -> Dp)? = null,
    private val top: (() -> Dp)? = null,
    private val end: (() -> Dp)? = null,
    private val bottom: (() -> Dp)? = null
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        (if (layoutDirection == LayoutDirection.Ltr) start else end)?.invoke() ?: 0.dp

    override fun calculateTopPadding(): Dp =
        top?.invoke() ?: 0.dp

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        (if (layoutDirection == LayoutDirection.Ltr) end else start)?.invoke() ?: 0.dp

    override fun calculateBottomPadding(): Dp =
        bottom?.invoke() ?: 0.dp
}

/**
 * Applies direction-aware [padding] using providers evaluated during layout. Omitted sides use `0.dp`.
 * Read snapshot state inside a provider so changes can update padding without recomposing the caller.
 */
fun Modifier.deferredPadding(
    start: (() -> Dp)? = null,
    top: (() -> Dp)? = null,
    end: (() -> Dp)? = null,
    bottom: (() -> Dp)? = null
): Modifier =
    padding(DeferredPaddingValues(start, top, end, bottom))

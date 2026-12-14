package com.w2sv.composed.ui.unit

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Returns the result of [value] when [condition] is true, or `0.dp` without evaluating [value] otherwise. */
inline fun dpIfOrZero(condition: Boolean, value: () -> Dp): Dp =
    if (condition) value() else 0.dp

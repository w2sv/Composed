package com.w2sv.composed.foundation.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class DeferredPaddingValuesTest {

    @Test
    fun `resolves horizontal padding by layout direction and keeps vertical padding`() {
        val padding: PaddingValues = DeferredPaddingValues(
            start = { 4.dp },
            top = { 8.dp },
            end = { 12.dp },
            bottom = { 16.dp }
        )

        assertEquals(4.dp, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(12.dp, padding.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(12.dp, padding.calculateLeftPadding(LayoutDirection.Rtl))
        assertEquals(4.dp, padding.calculateRightPadding(LayoutDirection.Rtl))
        assertEquals(8.dp, padding.calculateTopPadding())
        assertEquals(16.dp, padding.calculateBottomPadding())
    }

    @Test
    fun `omitted providers return zero`() {
        val padding = DeferredPaddingValues()

        assertEquals(0.dp, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateTopPadding())
        assertEquals(0.dp, padding.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(0.dp, padding.calculateBottomPadding())
    }

    @Test
    fun `providers are evaluated only when their current value is requested`() {
        var top = 4.dp
        var evaluations = 0
        val padding = DeferredPaddingValues(
            top = {
                evaluations++
                top
            }
        )

        assertEquals(0.dp, padding.calculateBottomPadding())
        assertEquals(0, evaluations)
        assertEquals(4.dp, padding.calculateTopPadding())
        assertEquals(1, evaluations)

        top = 8.dp

        assertEquals(8.dp, padding.calculateTopPadding())
        assertEquals(2, evaluations)
    }
}

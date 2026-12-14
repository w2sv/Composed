package com.w2sv.composed.ui.unit

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class DpKtTest {

    @Test
    fun `true condition returns the supplied dimension`() {
        assertEquals(12.dp, dpIfOrZero(true) { 12.dp })
    }

    @Test
    fun `false condition returns zero without evaluating the provider`() {
        assertEquals(0.dp, dpIfOrZero(false) { fail("Provider should not be evaluated") })
    }
}

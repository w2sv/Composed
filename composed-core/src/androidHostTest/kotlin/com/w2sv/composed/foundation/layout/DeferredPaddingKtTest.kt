package com.w2sv.composed.foundation.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeferredPaddingKtTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `provider state changes update applied padding without recomposition`() {
        val top = mutableStateOf(8.dp)
        var compositions = 0

        composeTestRule.setContent {
            SideEffect { compositions++ }
            Box(Modifier.deferredPadding(top = { top.value })) {
                Box(Modifier.size(16.dp).testTag("content"))
            }
        }

        val content = composeTestRule.onNodeWithTag("content")
        content.assertTopPositionInRootIsEqualTo(8.dp)
        val initialCompositions = composeTestRule.runOnIdle { compositions }

        composeTestRule.runOnIdle { top.value = 24.dp }

        content.assertTopPositionInRootIsEqualTo(24.dp)
        composeTestRule.runOnIdle { assertEquals(initialCompositions, compositions) }
    }
}

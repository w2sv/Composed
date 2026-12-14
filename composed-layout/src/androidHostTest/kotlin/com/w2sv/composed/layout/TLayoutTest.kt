package com.w2sv.composed.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TLayoutTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `default top slots center vertically and below follows central`() {
        composeTestRule.setContent {
            TLayout(Modifier.width(120.dp).testTag("layout")) {
                leading { SlotContent(20, 40, tag = "leading") }
                central(Modifier.testTag("central")) { SlotContent(50, 20) }
                trailing { SlotContent(25, 30, tag = "trailing") }
                below(Modifier.testTag("below")) { SlotContent(40, 16) }
            }
        }

        assertBounds("leading", left = 0, top = 0, width = 20, height = 40)
        assertBounds("central", left = 20, top = 10, width = 75, height = 20)
        assertBounds("trailing", left = 95, top = 5, width = 25, height = 30)
        assertBounds("below", left = 20, top = 30, width = 75, height = 16)
        composeTestRule.onNodeWithTag("layout").assertHeightIsEqualTo(46.dp)
    }

    @Test
    fun `absent optional slots leave no gaps`() {
        var showTrailing by mutableStateOf(true)
        composeTestRule.setContent {
            TLayout(Modifier.width(100.dp).testTag("layout")) {
                central(Modifier.testTag("central")) { SlotContent(40, 20) }
                if (showTrailing) {
                    trailing { SlotContent(20, 20, tag = "trailing") }
                }
            }
        }

        assertBounds("central", left = 0, top = 0, width = 80, height = 20)
        assertBounds("trailing", left = 80, top = 0, width = 20, height = 20)
        composeTestRule.onNodeWithTag("layout").assertHeightIsEqualTo(20.dp)

        composeTestRule.runOnIdle { showTrailing = false }

        assertBounds("central", left = 0, top = 0, width = 100, height = 20)
        composeTestRule.onNodeWithTag("trailing").assertDoesNotExist()
        composeTestRule.onNodeWithTag("layout").assertHeightIsEqualTo(20.dp)
    }

    @Test
    fun `below can use parent width and anchor its top to the top row`() {
        composeTestRule.setContent {
            TLayout(Modifier.width(120.dp)) {
                leading { SlotContent(20, 40, tag = "leading") }
                central(Modifier.testTag("central")) { SlotContent(40, 20) }
                trailing { SlotContent(25, 30, tag = "trailing") }
                below(
                    modifier = Modifier.testTag("below"),
                    anchors = { defaults.copy(start = parent.start, end = parent.end, top = topRowBottom) }
                ) {
                    SlotContent(40, 12)
                }
            }
        }

        assertBounds("central", left = 20, top = 10, width = 75, height = 20)
        assertBounds("below", left = 0, top = 40, width = 120, height = 12)
    }

    @Test
    fun `margins inset linked edges and contribute to the layout bounds`() {
        composeTestRule.setContent {
            TLayout(Modifier.width(120.dp).testTag("layout")) {
                central(Modifier.testTag("central"), margins = Margins(start = 8.dp, end = 12.dp)) {
                    SlotContent(40, 24)
                }
                below(
                    modifier = Modifier.testTag("below"),
                    margins = Margins(start = 4.dp, top = 6.dp, end = 10.dp, bottom = 8.dp)
                ) {
                    SlotContent(40, 12)
                }
            }
        }

        assertBounds("central", left = 8, top = 0, width = 100, height = 24)
        assertBounds("below", left = 12, top = 30, width = 86, height = 12)
        composeTestRule.onNodeWithTag("layout").assertHeightIsEqualTo(50.dp)
    }

    @Test
    fun `central content shrinks to the width left by the side slots`() {
        composeTestRule.setContent {
            TLayout(Modifier.width(100.dp)) {
                leading { SlotContent(44, 20, tag = "leading") }
                central { SlotContent(80, 20, tag = "central content") }
                trailing { SlotContent(40, 20, tag = "trailing") }
            }
        }

        assertBounds("leading", left = 0, top = 0, width = 44, height = 20)
        assertBounds("central content", left = 44, top = 0, width = 16, height = 20)
        assertBounds("trailing", left = 60, top = 0, width = 40, height = 20)
    }

    @Test
    fun `animated below content can switch from the top row to the central bottom`() {
        var expanded by mutableStateOf(false)
        composeTestRule.setContent {
            val isExpanded = expanded
            TLayout(Modifier.width(120.dp)) {
                leading { SlotContent(20, 40, tag = "leading") }
                central(Modifier.testTag("central")) { SlotContent(40, 20) }
                below(
                    modifier = Modifier.testTag("below"),
                    anchors = {
                        defaults.copy(
                            start = if (isExpanded) central.start else parent.start,
                            top = if (isExpanded) central.bottom else topRowBottom
                        )
                    }
                ) {
                    AnimatedContent(isExpanded) { showDetails ->
                        if (showDetails) {
                            SlotContent(40, 24, tag = "details")
                        } else {
                            SlotContent(40, 12, tag = "summary")
                        }
                    }
                }
            }
        }

        assertBounds("below", left = 0, top = 40, width = 120, height = 12)
        composeTestRule.onNodeWithTag("summary").assertExists()

        composeTestRule.runOnIdle { expanded = true }

        assertBounds("central", left = 20, top = 10, width = 100, height = 20)
        assertBounds("below", left = 20, top = 30, width = 100, height = 24)
        composeTestRule.onNodeWithTag("details").assertExists()
        composeTestRule.onNodeWithTag("summary").assertDoesNotExist()
    }

    @Test
    fun `RTL mirrors logical slots and margins`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                TLayout(Modifier.width(120.dp)) {
                    leading { SlotContent(20, 20, tag = "leading") }
                    central(Modifier.testTag("central"), margins = Margins(start = 8.dp, end = 4.dp)) {
                        SlotContent(40, 20)
                    }
                    trailing { SlotContent(25, 20, tag = "trailing") }
                    below(Modifier.testTag("below")) { SlotContent(40, 12) }
                }
            }
        }

        assertBounds("leading", left = 100, top = 0, width = 20, height = 20)
        assertBounds("central", left = 29, top = 0, width = 63, height = 20)
        assertBounds("trailing", left = 0, top = 0, width = 25, height = 20)
        assertBounds("below", left = 29, top = 20, width = 63, height = 12)
    }

    private fun assertBounds(
        tag: String,
        left: Int,
        top: Int,
        width: Int,
        height: Int
    ) {
        composeTestRule.onNodeWithTag(tag)
            .assertLeftPositionInRootIsEqualTo(left.dp)
            .assertTopPositionInRootIsEqualTo(top.dp)
            .assertWidthIsEqualTo(width.dp)
            .assertHeightIsEqualTo(height.dp)
    }

    @Composable
    private fun SlotContent(
        width: Int,
        height: Int,
        tag: String? = null
    ) {
        val modifier = Modifier.size(width.dp, height.dp)
        Spacer(if (tag == null) modifier else modifier.testTag(tag))
    }
}

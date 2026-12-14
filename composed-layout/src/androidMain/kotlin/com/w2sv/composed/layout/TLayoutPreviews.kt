package com.w2sv.composed.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "Default slots", showBackground = true, widthDp = 280)
@Composable
private fun DefaultTLayoutPreview() {
    TLayoutPreview()
}

@Preview(name = "Below extends to parent end", showBackground = true, widthDp = 280)
@Composable
private fun CustomTLayoutPreview() {
    TLayoutPreview(belowAnchors = { defaults.copy(end = parent.end) })
}

@Preview(name = "Without side slots", showBackground = true, widthDp = 280)
@Composable
private fun TLayoutWithoutSideSlotsPreview() {
    TLayoutPreview(showSideSlots = false)
}

@Composable
private fun TLayoutPreview(showSideSlots: Boolean = true, belowAnchors: TLayoutAnchorScope.() -> SlotAnchors = { defaults }) {
    TLayout(Modifier.fillMaxWidth()) {
        if (showSideSlots) {
            leading {
                Spacer(Modifier.size(24.dp).background(Color(0xFF6D82AD)))
            }
            trailing {
                Spacer(Modifier.size(44.dp, 32.dp).background(Color(0xFF6D82AD)))
            }
        }
        central(margins = Margins(start = 8.dp, end = 8.dp)) {
            BasicText("Title")
        }
        below(anchors = belowAnchors) {
            Spacer(Modifier.fillMaxWidth().height(16.dp).background(Color(0xFFBCE0D5)))
        }
    }
}

package com.w2sv.composed.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstrainScope
import androidx.constraintlayout.compose.ConstrainedLayoutReference
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintLayoutBaseScope.HorizontalAnchor
import androidx.constraintlayout.compose.ConstraintLayoutBaseScope.VerticalAnchor
import androidx.constraintlayout.compose.ConstraintLayoutScope
import androidx.constraintlayout.compose.Dimension

/**
 * Distances from a slot's outer edges to the corresponding anchors in [SlotAnchors].
 * Margins move or resize the slot itself, so they also affect slots anchored to its edges.
 * Start and end follow the layout direction. A margin applies only when its edge has an anchor.
 */
@Immutable
data class Margins(val start: Dp = 0.dp, val top: Dp = 0.dp, val end: Dp = 0.dp, val bottom: Dp = 0.dp)

@DslMarker
private annotation class TLayoutDsl

/** Slot edge constraints. Use `null` to leave an edge unlinked. */
@Stable
data class SlotAnchors(
    val start: VerticalAnchor? = null,
    val end: VerticalAnchor? = null,
    val top: HorizontalAnchor? = null,
    val bottom: HorizontalAnchor? = null
)

/**
 * References available when configuring a slot. The optional slot references are null when
 * their slots are absent. [topRowBottom] tracks the lowest bottom edge of the top row.
 * Use `defaults.copy(…)` to override individual edges in [defaults].
 */
@TLayoutDsl
class TLayoutAnchorScope internal constructor(
    val parent: ConstrainedLayoutReference,
    val leading: ConstrainedLayoutReference?,
    val central: ConstrainedLayoutReference,
    val trailing: ConstrainedLayoutReference?,
    val below: ConstrainedLayoutReference?,
    val topRowBottom: HorizontalAnchor,
    val defaults: SlotAnchors
)

/** Composable content placed in a slot's [BoxScope]. */
internal typealias BoxScopeComposable = @Composable BoxScope.() -> Unit

internal data class TLayoutSlot(
    val modifier: Modifier,
    val margins: Margins,
    val anchors: TLayoutAnchorScope.() -> SlotAnchors,
    val content: BoxScopeComposable
)

/**
 * Declares one required [central] slot and up to one of each optional slot.
 * Each slot applies its modifier to the [Box][androidx.compose.foundation.layout.Box] that hosts its content.
 */
@TLayoutDsl
class TLayoutScope internal constructor() {

    internal var leadingSlot: TLayoutSlot? = null
        private set

    internal var centralSlot: TLayoutSlot? = null
        private set

    internal var trailingSlot: TLayoutSlot? = null
        private set

    internal var belowSlot: TLayoutSlot? = null
        private set

    /** Places content at the logical start of the top row. */
    fun leading(
        modifier: Modifier = Modifier,
        margins: Margins = Margins(),
        anchors: TLayoutAnchorScope.() -> SlotAnchors = { defaults },
        content: BoxScopeComposable
    ) {
        check(leadingSlot == null) { "Leading slot already declared" }
        leadingSlot = TLayoutSlot(modifier, margins, anchors, content)
    }

    /** Places content between [leading] and [trailing], using the parent edges when they are absent. */
    fun central(
        modifier: Modifier = Modifier,
        margins: Margins = Margins(),
        anchors: TLayoutAnchorScope.() -> SlotAnchors = { defaults },
        content: BoxScopeComposable
    ) {
        check(centralSlot == null) { "Central slot already declared" }
        centralSlot = TLayoutSlot(modifier, margins, anchors, content)
    }

    /** Places content at the logical end of the top row. */
    fun trailing(
        modifier: Modifier = Modifier,
        margins: Margins = Margins(),
        anchors: TLayoutAnchorScope.() -> SlotAnchors = { defaults },
        content: BoxScopeComposable
    ) {
        check(trailingSlot == null) { "Trailing slot already declared" }
        trailingSlot = TLayoutSlot(modifier, margins, anchors, content)
    }

    /** Places content under [central] and aligns its start and end with the central slot by default. */
    fun below(
        modifier: Modifier = Modifier,
        margins: Margins = Margins(),
        anchors: TLayoutAnchorScope.() -> SlotAnchors = { defaults },
        content: BoxScopeComposable
    ) {
        check(belowSlot == null) { "Below slot already declared" }
        belowSlot = TLayoutSlot(modifier, margins, anchors, content)
    }
}

/**
 * Arranges leading, central and trailing content in a top row and optionally places content below
 * the central slot. Declare each slot at most once in [content], including the required central slot.
 *
 * By default the top slots center vertically between the parent's top and the top row's bottom barrier.
 * The below slot links to the central slot's bottom and the parent's bottom.
 * Each slot can override individual anchors and supply [Margins]. The central and below slots
 * fill the width between their start and end anchors when both are set.
 */
@Composable
fun TLayout(modifier: Modifier = Modifier, content: TLayoutScope.() -> Unit) {
    val slots = TLayoutScope().apply(content)

    val centralSlot = requireNotNull(slots.centralSlot) { "TLayout requires a central slot" }
    val leadingSlot = slots.leadingSlot
    val trailingSlot = slots.trailingSlot
    val belowSlot = slots.belowSlot

    ConstraintLayout(modifier = modifier) {
        val refs = createTLayoutRefs(slots)

        if (leadingSlot != null && refs.leading != null) {
            LayoutSlot(
                reference = refs.leading,
                slot = leadingSlot,
                anchorScope = {
                    refs.anchorScope(
                        parent = parent,
                        defaults = SlotAnchors(
                            start = parent.start,
                            top = parent.top,
                            bottom = refs.topRowBottom
                        )
                    )
                }
            )
        }

        LayoutSlot(
            reference = refs.central,
            slot = centralSlot,
            fillWidth = true,
            anchorScope = {
                refs.anchorScope(
                    parent = parent,
                    defaults = SlotAnchors(
                        start = refs.leading?.end ?: parent.start,
                        end = refs.trailing?.start ?: parent.end,
                        top = parent.top,
                        bottom = refs.topRowBottom
                    )
                )
            }
        )

        if (trailingSlot != null && refs.trailing != null) {
            LayoutSlot(
                reference = refs.trailing,
                slot = trailingSlot,
                anchorScope = {
                    refs.anchorScope(
                        parent = parent,
                        defaults = SlotAnchors(
                            start = refs.central.end,
                            end = parent.end,
                            top = parent.top,
                            bottom = refs.topRowBottom
                        )
                    )
                }
            )
        }

        if (belowSlot != null && refs.below != null) {
            LayoutSlot(
                reference = refs.below,
                slot = belowSlot,
                fillWidth = true,
                anchorScope = {
                    refs.anchorScope(
                        parent = parent,
                        defaults = SlotAnchors(
                            start = refs.central.start,
                            end = refs.central.end,
                            top = refs.central.bottom,
                            bottom = parent.bottom
                        )
                    )
                }
            )
        }
    }
}

private data class TLayoutRefs(
    val leading: ConstrainedLayoutReference?,
    val central: ConstrainedLayoutReference,
    val trailing: ConstrainedLayoutReference?,
    val below: ConstrainedLayoutReference?,
    val topRowBottom: HorizontalAnchor
) {
    fun anchorScope(parent: ConstrainedLayoutReference, defaults: SlotAnchors) =
        TLayoutAnchorScope(
            parent = parent,
            leading = leading,
            central = central,
            trailing = trailing,
            below = below,
            topRowBottom = topRowBottom,
            defaults = defaults
        )
}

private fun ConstraintLayoutScope.createTLayoutRefs(slots: TLayoutScope): TLayoutRefs {
    val (leading, central, trailing, below) = createRefs()

    val leadingRef = leading.takeIf { slots.leadingSlot != null }
    val trailingRef = trailing.takeIf { slots.trailingSlot != null }
    val belowRef = below.takeIf { slots.belowSlot != null }

    return TLayoutRefs(
        leading = leadingRef,
        central = central,
        trailing = trailingRef,
        below = belowRef,
        topRowBottom = createBottomBarrier(
            *listOfNotNull(leadingRef, central, trailingRef).toTypedArray()
        )
    )
}

@Composable
private fun ConstraintLayoutScope.LayoutSlot(
    reference: ConstrainedLayoutReference,
    slot: TLayoutSlot,
    fillWidth: Boolean = false,
    anchorScope: ConstrainScope.() -> TLayoutAnchorScope
) {
    Box(
        modifier = Modifier
            .constrainAs(reference) {
                val anchors = slot.anchors(anchorScope())

                linkTo(anchors, slot.margins)

                // Filling the available width requires both horizontal
                // positioning constraints to be present.
                if (fillWidth && anchors.start != null && anchors.end != null) {
                    width = Dimension.fillToConstraints
                }
            }
            .then(slot.modifier),
        content = slot.content
    )
}

private fun ConstrainScope.linkTo(anchors: SlotAnchors, margins: Margins) {
    anchors.start?.let { start.linkTo(it, margin = margins.start) }
    anchors.end?.let { end.linkTo(it, margin = margins.end) }
    anchors.top?.let { top.linkTo(it, margin = margins.top) }
    anchors.bottom?.let { bottom.linkTo(it, margin = margins.bottom) }
}

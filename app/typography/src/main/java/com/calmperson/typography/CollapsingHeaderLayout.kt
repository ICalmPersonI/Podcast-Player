package com.calmperson.typography

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity


/**
 * A layout with a collapsible header, a persistent body, and a scrollable footer.
 *
 * Header behavior is driven exclusively by nested scroll events from the footer:
 * - Upward scroll collapses the header before scrolling the footer content.
 * - Downward scroll expands the header when the footer can no longer scroll upward.
 *
 * The body is a non-scrollable element that moves upward naturally as the
 * header collapses.
 *
 * The layout itself does not handle scrolling. The footer must contain a
 * vertically scrollable component that supports nested scrolling.
 *
 * @param modifier Modifier applied to the layout.
 * @param headerHeightFraction Fraction of the available height occupied by
 * the expanded header, coerced to the [0f, 1f] range.
 * @param header Collapsible header content.
 * @param body Persistent, non-scrollable content below the header.
 * @param footer Vertically scrollable content that drives header collapsing.
 */
@Composable
fun CollapsingHeaderLayout(
    modifier: Modifier = Modifier,
    headerHeightFraction: Float = 0.4f,
    header: @Composable BoxScope.() -> Unit,
    body: @Composable BoxScope.() -> Unit,
    footer: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier) {
        val headerHeight = maxHeight * headerHeightFraction.coerceIn(0f, 1f)
        val headerHeightPx = with(density) { headerHeight.toPx() }

        var headerCollapseOffsetPx by remember {
            mutableFloatStateOf(0f)
        }

        val nestedScrollConnection = remember(headerHeightPx) {
            object : NestedScrollConnection {

                private fun consumeHeaderScroll(deltaY: Float): Float {
                    val previous = headerCollapseOffsetPx
                        .coerceIn(0f, headerHeightPx)

                    val updated = (previous - deltaY)
                        .coerceIn(0f, headerHeightPx)

                    headerCollapseOffsetPx = updated

                    return previous - updated
                }

                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    // Collapse header before scrolling the content.
                    if (available.y >= 0f) return Offset.Zero

                    return Offset(
                        x = 0f,
                        y = consumeHeaderScroll(available.y),
                    )
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    // Expand header after the content reaches its start.
                    if (available.y <= 0f) return Offset.Zero

                    return Offset(
                        x = 0f,
                        y = consumeHeaderScroll(available.y),
                    )
                }
            }
        }

        val collapseFraction = if (headerHeightPx > 0f) {
            (headerCollapseOffsetPx / headerHeightPx).coerceIn(0f, 1f)
        } else {
            0f
        }

        val headerVisibleFraction = 1f - collapseFraction

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight * headerVisibleFraction)
                    .graphicsLayer {
                        alpha = headerVisibleFraction
                        clip = true
                    },
                content = header,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                content = body,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .nestedScroll(nestedScrollConnection),
            ) {
                footer()
            }
        }
    }
}

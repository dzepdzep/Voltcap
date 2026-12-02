package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.device.accessories.Accessory
import com.shelf.launcher.device.accessories.AccessoryKind
import com.shelf.launcher.device.accessories.AccessoryTransport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 809 (D450, owner 2 Dec: "ensure the controller icon's interactive touch area meets the required minimum without unnecessarily
 * increasing its visible size or causing overlaps"). The status bar's controller chip beside the clock at RP Classic x1.3 (density
 * x1.15, font x1.3): its tap / focus node is at least 24 x 24 dp; the row it sits in is exactly as tall and as wide as with the
 * chip drawn alone (the bar doesn't grow, nothing moves); and the chip's tap box reaches past its own size by at most 4 dp a side.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h540dp-land-mdpi")
class StatusTouch809RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun controllerChipTapAreaIs24dpAndTakesNoRoom() {
        val pad = Accessory("p", "Retroid Pocket Controller", AccessoryKind.entries.first(), AccessoryTransport.entries.first(), null)
        compose.setContent {
            val d0 = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d0.density * 1.15f, 1.3f)) {
                Row(Modifier.testTag("bar"), verticalAlignment = Alignment.CenterVertically) {
                    Text("7:41 AM", fontSize = 13.sp, modifier = Modifier.testTag("clock"))
                    Spacer(Modifier.width(8.dp))
                    Row(Modifier.testTag("chipSlot")) { AccessoryChips(listOf(pad), maxChips = 2) {} }
                    Spacer(Modifier.width(8.dp))
                    Text("79%", fontSize = 13.sp)
                }
            }
        }
        compose.waitForIdle()
        val dens = 1.15f // mdpi x1.15: px per dp in this test
        val bar = compose.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        val slot = compose.onNodeWithTag("chipSlot").fetchSemanticsNode().boundsInRoot
        val clock = compose.onNodeWithTag("clock").fetchSemanticsNode().boundsInRoot
        val tap = compose.onNodeWithTag("chipSlot", useUnmergedTree = true).fetchSemanticsNode().children
            .flatMap { listOf(it) + it.children }.first { it.config.contains(SemanticsActions.OnClick) }.boundsInRoot
        // the tap / focus node: at least 24 dp each way
        assertTrue("tap ${tap.width / dens} x ${tap.height / dens} dp", tap.width >= 24f * dens - 0.5f && tap.height >= 24f * dens - 0.5f)
        // the bar's row: as tall as its tallest piece's own size (the chip's 24 dp box takes no room)
        assertTrue("bar ${bar.height / dens} dp tall, slot ${slot.height / dens} dp", slot.height < 24f * dens - 0.5f)
        assertEquals(maxOf(clock.height, slot.height), bar.height, 0.6f)
        // the tap box is centred on the chip and reaches past it by at most 4 dp a side
        assertTrue(tap.left >= slot.left - 4f * dens - 0.5f && tap.right <= slot.right + 4f * dens + 0.5f)
        assertTrue(tap.top >= slot.top - 4f * dens - 0.5f && tap.bottom <= slot.bottom + 4f * dens + 0.5f)
        assertEquals(slot.center.x, tap.center.x, 1f); assertEquals(slot.center.y, tap.center.y, 1f)
    }
}

package io.github.artcraftandroid.procraft.canvas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The memory the core is allowed: a quarter of the device, and no more than what is free now. */
class MemoryBudgetTest {
    private val mib = 1024L * 1024L
    private val gib = 1024L * mib

    @Test
    fun aPhoneWithRoomToSpareGivesAQuarterOfItsMemory() {
        val total = 3 * gib
        assertEquals(total / 4, texturesBudgetBytes(total, 2 * gib))
        assertEquals("nothing known of what is free", total / 4, texturesBudgetBytes(total, 0))
    }

    @Test
    fun aPhoneShortOfMemoryGivesNoMoreThanIsFreeLessWhatIsKeptForTheSystem() {
        val total = 3 * gib
        val avail = gib // 1 GB free: less the half GB kept for the system
        val wanted = avail - KEPT_FOR_SYSTEM_BYTES
        assertTrue(wanted < total / 4)
        assertEquals(wanted, texturesBudgetBytes(total, avail))
    }

    @Test
    fun aPhoneAllButOutOfMemoryGivesASixteenthAndNeverNothing() {
        val total = 3 * gib
        // (the budget 0 would keep every layer on the GPU: the same sixteenth at the least)
        assertEquals(total / 16, texturesBudgetBytes(total, 600 * mib))
        assertEquals(total / 16, texturesBudgetBytes(total, 1))
        assertEquals("not a number of bytes known", total / 4, texturesBudgetBytes(total, -5))
        assertTrue(texturesBudgetBytes(total, 200 * mib) > 0)
    }

    @Test
    fun noDeviceMemoryKnownGivesNoBudget() {
        assertEquals(0L, texturesBudgetBytes(0, 0))
        assertEquals(0L, layersBudgetBytes(0))
    }

    @Test
    fun layersTakeAQuarterOfTheDevice() {
        assertEquals(3 * gib / 4, layersBudgetBytes(3 * gib))
        // (what it comes to on the phones of the logs: 24 layers of a 3840×1620 canvas, not 52;
        // the engine keeps four layers' worth back for the canvas's own work)
        val layer = 3840L * 1620L * 4
        val keptBack = 4 * layer
        assertEquals(24L, (layersBudgetBytes(2_790_000_000L) - keptBack) / layer)
        assertEquals(52L, (2_790_000_000L / 2 - keptBack) / layer)
    }
}

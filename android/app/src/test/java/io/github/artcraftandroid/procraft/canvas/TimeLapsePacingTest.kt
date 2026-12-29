package io.github.artcraftandroid.procraft.canvas

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** When the time-lapse's waiting frames may become a video without taking the CPU from the brush. */
class TimeLapsePacingTest {
    @Test
    fun behindTheAppTheVideosAreMadeAtOnce() {
        assertTrue(mayPack(inFront = false, sinceAsked = 1_000, now = 1_001))
        assertTrue("nothing asked for yet", mayPack(inFront = false, sinceAsked = 0, now = 5))
    }

    @Test
    fun inFrontNothingIsMadeWhileThePaintingGoesOn() {
        assertFalse(mayPack(inFront = true, sinceAsked = 1_000, now = 1_000))
        assertFalse(mayPack(inFront = true, sinceAsked = 1_000, now = 1_000 + PACK_AFTER_PAUSE_MS - 1))
        assertFalse("a frame just asked for holds it back", mayPack(inFront = true, sinceAsked = 9_000, now = 9_500))
    }

    @Test
    fun inFrontTheVideosAreMadeOnceThePaintingPaused() {
        assertTrue(mayPack(inFront = true, sinceAsked = 1_000, now = 1_000 + PACK_AFTER_PAUSE_MS))
        assertTrue(mayPack(inFront = true, sinceAsked = 1_000, now = 1_000 + PACK_AFTER_PAUSE_MS + 30_000))
    }

    @Test
    fun thePauseIsTheOneGiven() {
        assertTrue(mayPack(inFront = true, sinceAsked = 100, now = 150, pause = 50))
        assertFalse(mayPack(inFront = true, sinceAsked = 100, now = 149, pause = 50))
    }
}

package io.github.artcraftandroid.procraft.canvas

/**
 * Whether the time-lapse's frames that wait as pictures may be made into a video now: at once while
 * the app is out of sight (nothing is drawn then, and the phone's CPU is free), or in front of the
 * person once the painting has paused for [pause].
 *
 * A log of a phone of 3 GB RAM held four such videos made while the person painted: 13.5 s,
 * 15.3 s, 17.8 s and 28.3 s of its CPU each, with the device already hot enough to slow itself down
 * for the whole session. Making them between pauses keeps the videos without taking the CPU from
 * the brush.
 */
internal const val PACK_AFTER_PAUSE_MS = 60_000L

/**
 * `inFront`: whether the app is in front; `sinceAsked` and `now`: when a frame was last asked for
 * and the time now (milliseconds of any one clock, as SystemClock.elapsedRealtime); `pause`: how
 * long the painting has to have paused.
 */
internal fun mayPack(inFront: Boolean, sinceAsked: Long, now: Long, pause: Long = PACK_AFTER_PAUSE_MS): Boolean =
    !inFront || now - sinceAsked >= pause

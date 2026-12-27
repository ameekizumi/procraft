package io.github.artcraftandroid.procraft.canvas

/**
 * What the core keeps free for the system whatever the app asks for, bytes: GPU memory is charged
 * to no process, so a device that runs short stops everything else first
 * (crates/core/src/device.rs, LEFT_FREE).
 */
internal const val KEPT_FOR_SYSTEM_BYTES = 512L * 1024 * 1024

/**
 * What the layers' textures may take on this device, bytes: a quarter of the device's memory (the
 * core's own budget for them), but no more than what the system has free now less what the core
 * keeps for it, and at least a sixteenth of the device's memory.
 *
 * A log of a phone of 3 GB RAM: the quarter was 680 MB, while the phone had 1.1 GB free when the
 * app started and about 250 MB to spare while an artwork was open; the app grew to 1033 MB
 * resident, and the system ended it in the background four times. With the budget following what
 * is free, the layers not worked on are parked (kept compressed off the GPU) before the system
 * runs short rather than after.
 *
 * [totalMem] and [availMem] are ActivityManager.MemoryInfo's (bytes); [availMem] 0 or less: not
 * known yet.
 */
internal fun texturesBudgetBytes(totalMem: Long, availMem: Long): Long {
    if (totalMem <= 0) return 0
    val quarter = totalMem / 4
    if (availMem <= 0) return quarter
    val spare = (availMem - KEPT_FOR_SYSTEM_BYTES).coerceAtLeast(totalMem / 16)
    return minOf(quarter, spare)
}

/**
 * Memory the layers' pixels may take on this device, bytes: it sets how many layers a canvas
 * holds (Custom Canvas's Maximum Layers, four layers' worth kept back for the canvas's own work).
 * A quarter of the device's memory: half of it gave a phone of 3 GB 52 layers of a 3840×1620
 * canvas — 1.3 GB of layers alone — where the app was ended for its memory holding 787 MB.
 */
internal fun layersBudgetBytes(totalMem: Long): Long {
    if (totalMem <= 0) return 0
    return totalMem / 4
}

/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.grit.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat

/**
 * Renders [content] off screen and writes it to [target] as a PNG.
 *
 * Getting a settled picture out of a `ComposeScene` is the only delicate part of this module:
 * 1. the first `render(0)` measures, lays out and draws the first frame;
 * 2. the scene is then pumped with an increasing virtual clock while it still reports
 *    invalidations, so `animate*AsState`, `AnimatedVisibility` and the consistency ring reach their
 *    end state before the picture is taken. A short real sleep between frames gives any coroutine a
 *    chance to finish, which virtual time alone cannot do;
 * 3. the last frame of that loop is encoded, so a mid-transition frame can never be captured.
 *
 * The PNG is written through a temporary file, so an existing screenshot is either replaced by a
 * valid PNG or left untouched.
 */
fun renderFrame(metrics: FrameMetrics, target: File, content: @Composable () -> Unit) {
    val scene =
        ImageComposeScene(
            width = metrics.widthPx,
            height = metrics.heightPx,
            density = Density(metrics.density),
            coroutineContext = Dispatchers.Unconfined,
            content = content,
        )

    try {
        var timeNanos = 0L
        var image = scene.render(timeNanos)
        var stableFrames = 0

        while (stableFrames < STABLE_FRAMES && timeNanos < MAX_VIRTUAL_NANOS) {
            Thread.sleep(FRAME_SLEEP_MILLIS)
            timeNanos += FRAME_STEP_NANOS
            // Release the previous frame first: an animated screen can need a hundred frames to
            // settle, and a 3840x2160 surface per frame adds up to gigabytes of native memory.
            image.close()
            image = scene.render(timeNanos)
            stableFrames = if (scene.hasInvalidations()) 0 else stableFrames + 1
        }

        val data =
            requireNotNull(image.encodeToData(EncodedImageFormat.PNG)) {
                "Could not encode ${target.name} as PNG"
            }
        val bytes = data.bytes
        image.close()
        require(bytes.size > PNG_MAGIC.size && bytes.startsWithPngHeader()) {
            "Encoded ${target.name} is not a PNG"
        }
        writeAtomically(target, bytes)
    } finally {
        scene.close()
    }
}

private val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)

private fun ByteArray.startsWithPngHeader(): Boolean =
    PNG_MAGIC.indices.all { this[it] == PNG_MAGIC[it] }

private fun writeAtomically(target: File, bytes: ByteArray) {
    target.parentFile?.mkdirs()
    val temp = File(target.parentFile, "${target.name}.tmp")
    try {
        temp.writeBytes(bytes)
        Files.move(
            temp.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    } finally {
        temp.delete()
    }
}

private const val FRAME_STEP_NANOS = 16_000_000L
private const val FRAME_SLEEP_MILLIS = 10L
private const val STABLE_FRAMES = 8
private const val MAX_VIRTUAL_NANOS = 2_500_000_000L

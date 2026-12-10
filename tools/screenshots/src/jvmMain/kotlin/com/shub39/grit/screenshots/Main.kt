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

import java.io.File

/**
 * Entry point of `./gradlew :tools:screenshots:run`.
 *
 * Parses the flags, then renders every frame listed in `frames.json` into the fastlane screenshot
 * directory. Nothing is uploaded and nothing is generated in CI: the PNGs are reviewed and
 * committed by hand.
 */
fun main(args: Array<String>) {
    System.setProperty("java.awt.headless", "true")

    val options = RenderOptions.parse(args)
    val repoRoot = findRepoRoot()
    val allFrames = parseFrames(options.config?.readText() ?: readResource(FRAMES_RESOURCE))

    val frames = allFrames.filter { options.only.isEmpty() || it.number() in options.only }
    require(frames.isNotEmpty()) { "No frame matched ${options.only}" }

    val outputDirectory = options.output ?: File(repoRoot, DEFAULT_OUTPUT_DIR)
    outputDirectory.mkdirs()

    val startedAt = System.currentTimeMillis()

    frames.forEach { frame ->
        val target = File(outputDirectory, frame.file)
        val frameStartedAt = System.currentTimeMillis()

        renderFrame(metrics = FrameMetrics.of(frame.layout), target = target) {
            FrameComposition(frame = frame)
        }

        println(
            "  ${frame.file}  ${frame.layout.name.lowercase()} ${frame.headline}  " +
                "(${System.currentTimeMillis() - frameStartedAt} ms)"
        )
    }

    println(
        "Rendered ${frames.size} frame(s) into ${outputDirectory.relativeTo(repoRoot)} " +
            "in ${System.currentTimeMillis() - startedAt} ms"
    )
}

/** Reads a resource of this module, the fixtures and the frame list live next to the code. */
fun readResource(path: String): String =
    checkNotNull(object {}.javaClass.getResourceAsStream(path)) { "Missing resource $path" }
        .use { it.readBytes().decodeToString() }

/**
 * The Gradle `run` task starts in the module directory, so the repository root is the closest
 * parent that contains `settings.gradle.kts`.
 */
private fun findRepoRoot(): File {
    var current: File? = File(System.getProperty("user.dir")).absoluteFile
    while (current != null) {
        if (File(current, "settings.gradle.kts").isFile) return current
        current = current.parentFile
    }
    error("Could not find the repository root from ${System.getProperty("user.dir")}")
}

/** Command line flags of the renderer. */
private class RenderOptions(val output: File?, val config: File?, val only: Set<Int>) {
    companion object {
        fun parse(args: Array<String>): RenderOptions {
            var output: File? = null
            var config: File? = null
            var only: Set<Int> = emptySet()

            var index = 0
            while (index < args.size) {
                when (val arg = args[index]) {
                    "--out" -> {
                        index++
                        output =
                            File(requireNotNull(args.getOrNull(index)) { "--out needs a path" })
                    }
                    "--config" -> {
                        index++
                        config =
                            File(requireNotNull(args.getOrNull(index)) { "--config needs a path" })
                    }
                    "--only" -> {
                        index++
                        only =
                            requireNotNull(args.getOrNull(index)) { "--only needs a frame list" }
                                .split(',')
                                .mapNotNull { it.trim().toIntOrNull() }
                                .toSet()
                    }
                    else -> error("Unknown argument '$arg'")
                }
                index++
            }

            return RenderOptions(output, config, only)
        }
    }
}

private const val FRAMES_RESOURCE = "/frames.json"
private const val DEFAULT_OUTPUT_DIR = "fastlane/metadata/android/en-US/images/phoneScreenshots"

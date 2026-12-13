package ru.smak.fractal05_405_2026.application.excursion

import java.awt.image.BufferedImage
import java.io.File

interface VideoEncoder {
    fun encode(
        frames: Sequence<BufferedImage>,
        fps: Int,
        outputPath: String,
        isCancelled: () -> Boolean = { false }
    )
}
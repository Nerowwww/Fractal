package ru.smak.fractal05_405_2026.application.interfaces

import java.io.OutputStream

interface VideoEncoder {
    fun encode(
        outputPath: String,
        width: Int,
        height: Int,
        fps: Int,
        frameCount: Int,
        frameAt: (Int) -> IntArray,
        isCancelled: () -> Boolean,
        progress: (Double) -> Unit
    )
}
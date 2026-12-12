package ru.smak.fractal05_405_2026.application.storage

import ru.smak.fractal05_405_2026.domain.model.ImageFormat
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.image.BufferedImage

// Кроссплатформенный буфер ARGB-пикселей заменяет BufferedImage
class FrameBuffer(
    val width: Int,
    val height: Int,
    val pixels: IntArray,
)

interface ImageExporter {
    fun export(
        frame: FrameBuffer,
        plane: Plane,
        filePath: String,
        format: ImageFormat,
    )
}
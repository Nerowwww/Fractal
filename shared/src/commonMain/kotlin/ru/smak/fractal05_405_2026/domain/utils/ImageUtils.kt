package ru.smak.fractal05_405_2026.domain.utils

import java.awt.image.BufferedImage

object ImageUtils {
    fun toBufferedImage(
        pixel: IntArray,
        width: Int,
        height: Int
    ): BufferedImage {
        require(pixel.size == width * height)

        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)

        image.setRGB(0,
            0,
            width,
            height,
            pixel,
            0,
            width)

        return image
    }
}
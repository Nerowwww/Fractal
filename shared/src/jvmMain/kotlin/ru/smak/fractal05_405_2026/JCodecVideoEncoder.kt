package ru.smak.fractal05_405_2026

import ru.smak.fractal05_405_2026.application.VideoEncoder
import java.awt.image.BufferedImage
import java.io.File

class JCodecVideoEncoder : VideoEncoder {
    override fun encode(
        frames: Sequence<BufferedImage>,
        fps: Int,
        outputFile: File
    ){

    }
}
package ru.smak.fractal05_405_2026.storage

import ru.smak.fractal05_405_2026.application.storage.FrameBuffer
import ru.smak.fractal05_405_2026.application.storage.ImageExporter
import ru.smak.fractal05_405_2026.domain.model.ImageFormat
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.math.BigDecimal
import java.math.MathContext
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class JvmImageExporter : ImageExporter {
    override fun export(
        frame: FrameBuffer,
        plane: Plane,
        filePath: String,
        format: ImageFormat,
    ) {
        val image = composeImage(frame, plane)
        writeImage(image, File(filePath), format)
    }

    private fun writeImage(image: BufferedImage, file: File, format: ImageFormat) {
        when (format) {
            ImageFormat.PNG -> check(ImageIO.write(image, "png", file)) { "Не найден PNG-кодировщик" }
            ImageFormat.JPG -> {
                val writer = ImageIO.getImageWritersByFormatName("jpg").next()
                val param = writer.defaultWriteParam.apply {
                    compressionMode = ImageWriteParam.MODE_EXPLICIT
                    compressionQuality = 0.95f
                }
                try {
                    ImageIO.createImageOutputStream(file).use { out ->
                        writer.output = out
                        writer.write(null, IIOImage(image, null, null), param)
                    }
                } finally {
                    writer.dispose()
                }
            }
        }
    }
    private fun composeImage(frame: FrameBuffer, plane: Plane): BufferedImage {
        val w = plane.width
        val h = plane.height

        val fractal = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        fractal.setRGB(0, 0, w, h, frame.pixels, 0, w)

        val fontSize = (min(w, h) / 40).coerceIn(12, 26)
        val font = Font(Font.SANS_SERIF, Font.PLAIN, fontSize)
        val ticks = 5

        val xs = List(ticks) { plane.xMin + (plane.xMax - plane.xMin) * it / (ticks - 1) }
        val ys = List(ticks) { plane.yMin + (plane.yMax - plane.yMin) * it / (ticks - 1) }
        val xLabels = xs.map(::fmt)
        val yLabels = ys.map(::fmt)

        val probe = BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics()
        val fm = probe.getFontMetrics(font)
        probe.dispose()

        val pad = fontSize / 2
        val tick = fontSize / 3
        val left = max(
            yLabels.maxOf { fm.stringWidth(it) } + pad + tick + 4,
            fm.stringWidth(xLabels.first()) / 2 + 4,
        )
        val right = max(pad, fm.stringWidth(xLabels.last()) / 2 + 4)
        val top = fm.height + pad * 2
        val bottom = tick + fm.height + pad * 2

        val result = BufferedImage(left + w + right, top + h + bottom, BufferedImage.TYPE_INT_RGB)
        val g = result.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g.font = font

        g.color = Color.WHITE
        g.fillRect(0, 0, result.width, result.height)
        g.drawImage(fractal, left, top, null)

        g.color = Color.BLACK
        g.drawRect(left, top, w, h)

        g.drawString(
            "x: [${xLabels.first()}; ${xLabels.last()}]     y: [${yLabels.first()}; ${yLabels.last()}]",
            left,
            pad + fm.ascent,
        )

        for (i in 0 until ticks) {
            val px = left + (w.toDouble() * i / (ticks - 1)).roundToInt()
            g.drawLine(px, top + h, px, top + h + tick)
            g.drawString(
                xLabels[i],
                px - fm.stringWidth(xLabels[i]) / 2,
                top + h + tick + fm.ascent + 2,
            )
        }

        for (i in 0 until ticks) {
            val py = top + h - (h.toDouble() * i / (ticks - 1)).roundToInt()
            g.drawLine(left - tick, py, left, py)
            g.drawString(
                yLabels[i],
                left - tick - 2 - fm.stringWidth(yLabels[i]),
                py + (fm.ascent - fm.descent) / 2,
            )
        }

        g.dispose()
        return result
    }
    private fun fmt(v: Double): String {
        val bd = BigDecimal(v).round(MathContext(6)).stripTrailingZeros()
        if (bd.signum() == 0) return "0"
        val plain = bd.toPlainString()
        return if (plain.length > 12) bd.toString() else plain
    }
}
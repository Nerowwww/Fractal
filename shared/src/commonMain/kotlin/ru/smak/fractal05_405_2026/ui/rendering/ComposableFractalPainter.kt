package ru.smak.fractal05_405_2026.ui.rendering

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.model.RenderConfig

class ComposableFractalPainter(
    private val renderer: FractalRenderer,
) : FractalPainter {

    var drawScope: DrawScope? = null

    override fun paint(plane: Plane) {
        paint(plane, RenderConfig(nMax = 200))
    }

    override fun paint(plane: Plane, config : RenderConfig) {
        val scope = drawScope ?: return
        if (plane.width <= 0 || plane.height <= 0) return

        val pixels = renderer.render(plane, config.nMax)

        scope.drawImage(pixels.toImageBitmap(plane.width, plane.height))
    }

    private fun IntArray.toImageBitmap(width: Int, height: Int): ImageBitmap {
        val bytes = ByteArray(size * 4)
        for (i in indices) {
            val c = this[i]
            bytes[i * 4] = (c and 0xFF).toByte()
            bytes[i * 4 + 1] = (c shr 8 and 0xFF).toByte()
            bytes[i * 4 + 2] = (c shr 16 and 0xFF).toByte()
            bytes[i * 4 + 3] = (c shr 24 and 0xFF).toByte()
        }
        val info = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)
        return Image.makeRaster(info, bytes, width * 4).toComposeImageBitmap()
    }
}
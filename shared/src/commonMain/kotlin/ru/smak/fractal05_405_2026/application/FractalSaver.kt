package ru.smak.fractal05_405_2026.application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.Color
import java.awt.Component
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.lang.reflect.Method
import java.math.BigDecimal
import java.math.MathContext
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ImageFormat(
    val description: String,
    val extensions: List<String>,
) {
    PNG("PNG (*.png)", listOf("png")),
    JPG("JPEG (*.jpg, *.jpeg)", listOf("jpg", "jpeg"));

    val defaultExtension: String get() = extensions.first()
}
object FractalImageSaver {
    fun ensureExtension(file: File, format: ImageFormat): File =
        if (file.extension.lowercase() in format.extensions) file
        else File("${file.path}.${format.defaultExtension}")
    fun askTarget(parent: Component?): Pair<File, ImageFormat>? {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }

        val chooser = JFileChooser().apply {
            dialogTitle = "Сохранить фрактал"
            isAcceptAllFileFilterUsed = false
            ImageFormat.entries.forEach {
                addChoosableFileFilter(
                    FileNameExtensionFilter(it.description, *it.extensions.toTypedArray())
                )
            }
            fileFilter = choosableFileFilters.first()
        }
        while (true) {
            if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null

            val format = ImageFormat.entries.first { it.description == chooser.fileFilter.description }
            val file = ensureExtension(chooser.selectedFile, format)

            if (!file.exists()) return file to format

            val answer = JOptionPane.showConfirmDialog(
                parent,
                "Файл «${file.name}» уже существует. Перезаписать?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
            )
            if (answer == JOptionPane.YES_OPTION) return file to format
        }
    }
    fun saveFractal(
        parent: Component?,
        plane: Plane,
        renderer: FractalRenderer,
        scope: CoroutineScope,
        nMax: Int? = null,
        iterations: Int? = nMax,
        colorScheme: Any? = null,
        fractalFunction: Any? = null,
        extraRenderArgs: List<Any?> = emptyList(),
        onBeforeRender: ((FractalRenderer) -> Unit)? = null,
    ) {
        val snapshot = plane.copy()
        if (snapshot.width <= 0 || snapshot.height <= 0) return

        val (file, format) = askTarget(parent) ?: return

        val resolvedIterations = iterations ?: nMax
        val combinedExtraArgs = buildList {
            if (colorScheme != null) add(colorScheme)
            if (fractalFunction != null) add(fractalFunction)
            addAll(extraRenderArgs)
        }

        scope.launch(Dispatchers.Default) {
            try {
                onBeforeRender?.invoke(renderer)
                val pixels = renderPixelsSafely(
                    renderer = renderer,
                    plane = snapshot,
                    nMax = resolvedIterations,
                    extraArgs = combinedExtraArgs,
                )
                val image = composeImage(pixels, snapshot)
                writeImage(image, file, format)
            } catch (e: Exception) {
                SwingUtilities.invokeLater {
                    JOptionPane.showMessageDialog(
                        parent,
                        "Не удалось сохранить файл:\n${e.message}",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    private fun renderPixelsSafely(
        renderer: FractalRenderer,
        plane: Plane,
        nMax: Int?,
        extraArgs: List<Any?>,
    ): IntArray {
        val nonNullExtra = extraArgs.filterNotNull()
        if (nonNullExtra.isNotEmpty()) {
            val extendedResult = tryInvokeExtendedRender(renderer, plane, nMax, nonNullExtra)
            if (extendedResult != null) return extendedResult
        }

        return try {
            renderer.render(plane, nMax)
        } catch (_: NoSuchMethodError) {
            renderer.render(plane)
        }
    }
    private fun tryInvokeExtendedRender(
        renderer: FractalRenderer,
        plane: Plane,
        nMax: Int?,
        extraArgs: List<Any>,
    ): IntArray? {
        val candidates: List<Method> = renderer.javaClass.methods
            .filter { it.name == "render" && it.returnType == IntArray::class.java }
            .sortedByDescending { it.parameterCount }

        for (method in candidates) {
            val params = method.parameterTypes
            if (params.isEmpty() || !params[0].isAssignableFrom(Plane::class.java)) continue

            val args = Array<Any?>(params.size) { null }
            args[0] = plane

            var matched = true
            var extraIdx = 0

            for (i in 1 until params.size) {
                val targetType = params[i]
                when {
                    extraIdx < extraArgs.size && isAssignable(targetType, extraArgs[extraIdx]) -> {
                        args[i] = extraArgs[extraIdx]
                        extraIdx++
                    }
                    nMax != null && (targetType == Int::class.java || targetType == Int::class.javaObjectType || targetType == Integer::class.java) -> {
                        args[i] = nMax
                    }
                    targetType == Int::class.javaObjectType || targetType == Integer::class.java -> {
                        args[i] = nMax
                    }
                    else -> {
                        matched = false
                        break
                    }
                }
            }

            if (matched) {
                val invoked = runCatching { method.invoke(renderer, *args) }.getOrNull()
                if (invoked is IntArray) return invoked
            }
        }
        return null
    }
    private fun isAssignable(targetType: Class<*>, value: Any): Boolean {
        if(targetType.isInstance(value)) return true
        return when (targetType) {
            Int::class.java, Int::class.javaObjectType -> value is Int
            Double::class.java, Double::class.javaObjectType -> value is Double
            Float::class.java, Float::class.javaObjectType -> value is Float
            Boolean::class.java, Boolean::class.javaObjectType -> value is Boolean
            else -> false
        }
    }
    private fun writeImage(image: BufferedImage, file: File, format: ImageFormat) {
        when (format) {
            ImageFormat.PNG -> check(ImageIO.write(image, "png", file)) { "Не найден PNG-кодировщик" }
            ImageFormat.JPG -> {
                val writer =ImageIO.getImageWritersByFormatName("jpg").next()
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
    private fun composeImage(pixels: IntArray, plane: Plane): BufferedImage {
        val w = plane.width
        val h = plane.height

        val fractal = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        fractal.setRGB(0, 0, w, h, pixels, 0, w)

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


@Composable
fun MenuScope.SaveFractalItem(
    parent: Component?,
    getPlane: () -> Plane,
    renderer: FractalRenderer,
    getNMax: () -> Int? = { null },
    getIterations: () -> Int? = getNMax,
    getColorScheme: () -> Any? = { null },
    getFractalFunction: () -> Any? = { null },
    getExtraRenderArgs: () -> List<Any?> = { emptyList() },
    onBeforeRender: ((FractalRenderer) -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    Item(
        "Сохранить как...",
        shortcut = KeyShortcut(Key.S, ctrl = true),
        onClick = {
            FractalImageSaver.saveFractal(
                parent = parent,
                plane = getPlane(),
                renderer = renderer,
                scope = scope,
                nMax = getNMax(),
                iterations = getIterations(),
                colorScheme = getColorScheme(),
                fractalFunction = getFractalFunction(),
                extraRenderArgs = getExtraRenderArgs(),
                onBeforeRender = onBeforeRender,
            )
        },
    )
}






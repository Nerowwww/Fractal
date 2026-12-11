package ru.smak.fractal05_405_2026.files

import java.io.File
import java.util.Properties
import ru.smak.fractal05_405_2026.domain.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.FractalType
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.RenderConfig

// Записываем параметры и идентификаторы формулы/цветов, а не функции-лямбды.
data class FractalDocument(
    val plane: Plane,
    val config: RenderConfig,
    val baseNMax: Int = config.nMax,
    val dynamicIterations: Boolean = false,
)

object FractalFile {
    fun save(file: File, document: FractalDocument) {
        validate(document)
        val config = document.config
        val properties = Properties().apply {
            setProperty("format", "mandelbrot-frac")
            setProperty("version", "2")
            setProperty("xMin", document.plane.xMin.toString())
            setProperty("xMax", document.plane.xMax.toString())
            setProperty("yMin", document.plane.yMin.toString())
            setProperty("yMax", document.plane.yMax.toString())
            setProperty("nMax", config.nMax.toString())
            setProperty("rSquared", config.rSquared.toString())
            setProperty("fractalType", config.fractalType.name)
            setProperty("colorScheme", config.colorScheme.name)
            setProperty("baseNMax", document.baseNMax.toString())
            setProperty("dynamicIterations", document.dynamicIterations.toString())
        }
        file.outputStream().use { properties.store(it, "Fractal settings") }
    }

    fun load(file: File): FractalDocument {
        require(file.length() <= 65536) { "Файл слишком большой." }
        val properties = Properties().apply { file.inputStream().use { load(it) } }
        require(properties.getProperty("format") == "mandelbrot-frac") { "Это не файл фрактала." }
        val version = properties.getProperty("version")
        require(version == "1" || version == "2") { "Неизвестная версия формата." }
        fun number(key: String) = properties.getProperty(key)?.toDoubleOrNull()
            ?: throw IllegalArgumentException("Некорректный параметр: $key")
        fun integer(key: String) = properties.getProperty(key)?.toIntOrNull()
            ?: throw IllegalArgumentException("Некорректный параметр: $key")
        val config = RenderConfig(
            nMax = integer("nMax"),
            rSquared = number("rSquared"),
            fractalType = if (version == "1") FractalType.SQUARE else
                FractalType.entries.find { it.name == properties.getProperty("fractalType") }
                    ?: throw IllegalArgumentException("Неизвестная формула фрактала."),
            colorScheme = if (version == "1") ColorSchemeType.ORIGINAL else
                ColorSchemeType.entries.find { it.name == properties.getProperty("colorScheme") }
                    ?: throw IllegalArgumentException("Неизвестная цветовая схема."),
        )
        val document = FractalDocument(
            plane = Plane(number("xMin"), number("xMax"), number("yMin"), number("yMax")),
            config = config,
            baseNMax = if (version == "1") config.nMax else integer("baseNMax"),
            dynamicIterations = if (version == "1") false else
                properties.getProperty("dynamicIterations")?.toBooleanStrictOrNull()
                    ?: throw IllegalArgumentException("Некорректный режим итераций."),
        )
        validate(document)
        return document
    }

    private fun validate(document: FractalDocument) {
        val p = document.plane
        require(listOf(p.xMin, p.xMax, p.yMin, p.yMax).all { it.isFinite() } &&
            p.xMin < p.xMax && p.yMin < p.yMax &&
            (p.xMax - p.xMin).isFinite() && (p.yMax - p.yMin).isFinite()) {
            "Некорректные границы фрактала."
        }
        require(document.config.nMax in 1..1_000_000 && document.baseNMax in 1..1_000_000) {
            "Некорректное число итераций."
        }
        require(document.config.rSquared.isFinite() && document.config.rSquared > 0) {
            "Некорректный радиус."
        }
    }
}

package ru.smak.fractal05_405_2026.files

import java.io.File
import java.util.Properties
import ru.smak.fractal05_405_2026.domain.Plane

// Сохраняем параметры, по которым можно заново построить тот же фрактал.
data class FractalDocument(val plane: Plane, val nMax: Int, val rSquared: Double)

object FractalFile {
    // Записать границы области и настройки расчёта в текстовый файл.
    fun save(file: File, document: FractalDocument) {
        validate(document)
        val properties = Properties().apply {
            setProperty("format", "mandelbrot-frac")
            setProperty("version", "1")
            setProperty("xMin", document.plane.xMin.toString())
            setProperty("xMax", document.plane.xMax.toString())
            setProperty("yMin", document.plane.yMin.toString())
            setProperty("yMax", document.plane.yMax.toString())
            setProperty("nMax", document.nMax.toString())
            setProperty("rSquared", document.rSquared.toString())
        }
        file.outputStream().use { properties.store(it, "Mandelbrot fractal") }
    }

    // Прочитать и проверить параметры перед восстановлением изображения.
    fun load(file: File): FractalDocument {
        require(file.length() <= 65536) { "Файл слишком большой." }
        val properties = Properties().apply { file.inputStream().use { load(it) } }
        require(properties.getProperty("format") == "mandelbrot-frac") { "Это не файл фрактала." }
        require(properties.getProperty("version") == "1") { "Неизвестная версия формата." }
        fun number(key: String): Double = properties.getProperty(key)?.toDoubleOrNull()
            ?: throw IllegalArgumentException("Некорректный параметр: $key")
        val document = FractalDocument(
            Plane(number("xMin"), number("xMax"), number("yMin"), number("yMax")),
            properties.getProperty("nMax")?.toIntOrNull()
                ?: throw IllegalArgumentException("Некорректное число итераций."),
            number("rSquared"),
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
        require(document.nMax in 1..1_000_000) { "Некорректное число итераций." }
        require(document.rSquared.isFinite() && document.rSquared > 0) { "Некорректный радиус." }
    }
}

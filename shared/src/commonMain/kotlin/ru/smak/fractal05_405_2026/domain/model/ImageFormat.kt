package ru.smak.fractal05_405_2026.domain.model

enum class ImageFormat(
    val description: String,
    val extensions: List<String>,
) {
    PNG("PNG (*.png)", listOf("png")),
    JPG("JPEG (*.jpg, *.jpeg)", listOf("jpg", "jpeg"));

    val defaultExtension: String get() = extensions.first()
    fun ensureExtension(filePath: String): String {
        val fileName = filePath.substringAfterLast('/').substringAfterLast('\\')
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return if (ext in extensions) filePath else "$filePath.$defaultExtension"
    }
}
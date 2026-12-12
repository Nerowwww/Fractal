package ru.smak.fractal05_405_2026.application.excursion

enum class VideoFormat(
    val description: String,
    val extensions: List<String>,
) {
    MP4("Видео MP4 (*.mp4)", listOf("mp4"));

    val defaultExtension: String get() = extensions.first()

    fun ensureExtension(filePath: String): String {
        val fileName = filePath.substringAfterLast('/').substringAfterLast('\\')
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return if (ext in extensions) filePath else "$filePath.$defaultExtension"
    }
}
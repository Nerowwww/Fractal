package ru.smak.fractal05_405_2026.application.model

data class ExcursionSettings(
    val durationSeconds: Int = 20,
    val fps: Int = 30,
    val width: Int = 1280,
    val height: Int = 720
){
    init {
        require(durationSeconds in 1..3600)
        require(fps in 1..60)

        require(width in 160..3840)
        require(height in 120..2160)

        // Для выбранного режима кодирования H.264
        require(width % 2 == 0)
        require(height % 2 == 0)
    }

    val totalFrames: Int
        get() = durationSeconds * fps
}
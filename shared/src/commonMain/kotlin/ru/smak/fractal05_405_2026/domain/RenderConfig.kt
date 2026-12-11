package ru.smak.fractal05_405_2026.domain

// Параметры, определяющие изображение фрактала.
data class RenderConfig(
    val nMax: Int,
    val rSquared: Double = 4.0,
    val fractalType: FractalType = FractalType.SQUARE,
    val colorScheme: ColorSchemeType = ColorSchemeType.ORIGINAL,
)

package ru.smak.fractal05_405_2026.domain.math

object FractalFormulas {
    // Классический
    val Square: (Complex, Complex) -> Complex = { z, c -> (z * z) + c }

    // Кубический
    val Cube: (Complex, Complex) -> Complex = { z, c -> (z * z * z) + c }

    // Степень 4
    val Fourth: (Complex, Complex) -> Complex = { z, c -> (z * z * z * z) + c }
}
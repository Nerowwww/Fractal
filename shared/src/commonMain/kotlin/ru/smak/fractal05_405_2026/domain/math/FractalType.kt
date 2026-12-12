package ru.smak.fractal05_405_2026.domain.math

enum class FractalType(
    val displayName: String,
    val formula: (Complex, Complex) -> Complex
) {
    SQUARE("Z^2 + C", FractalFormulas.Square),
    CUBE("Z^3 + C", FractalFormulas.Cube),
    FOURTH("Z^4 + C", FractalFormulas.Fourth)
}
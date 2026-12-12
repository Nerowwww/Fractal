package ru.smak.fractal05_405_2026.domain.color

enum class ColorSchemeType(
    val displayName: String,
    val colorFunction: (Float) -> Int
) {
    ORIGINAL("Original", ColorSchemes.Original),
    FIRE("Fire", ColorSchemes.Fire),
    OCEAN("Ocean", ColorSchemes.Ocean)
}
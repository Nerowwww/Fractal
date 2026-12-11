package ru.smak.fractal05_405_2026.application

expect object FractalFile {
    fun save(filePath: String, document: FractalDocument)
    fun load(filePath: String): FractalDocument
}
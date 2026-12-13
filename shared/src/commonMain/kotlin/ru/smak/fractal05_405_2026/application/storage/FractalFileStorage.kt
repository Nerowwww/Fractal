package ru.smak.fractal05_405_2026.application.storage

interface FractalFileStorage {
    fun save(filePath: String, document: FractalDocument)
    fun load(filePath: String): FractalDocument
}
package ru.smak.fractal05_405_2026.domain

interface AlgebraicFractal {
    fun isInSet(c: Complex): Float
    fun isInSet(c: Complex, nMax: Int): Float = isInSet(c)
}
package com.byd.workout.ui.exercise

fun <T> List<T>.swapped(i: Int, j: Int): List<T> {
    if (i !in indices || j !in indices || i == j) return this
    return toMutableList().also {
        it[i] = this[j]
        it[j] = this[i]
    }
}

fun <T> List<T>.withoutIndex(index: Int): List<T> =
    if (index !in indices) this else filterIndexed { k, _ -> k != index }

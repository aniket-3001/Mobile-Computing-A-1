// File: Stop.kt
package com.example.thefirstandroidapp

data class Stop(
    val name: String,
    val dist: Double,
    val country: String,
    var hasReached: Boolean = false
)

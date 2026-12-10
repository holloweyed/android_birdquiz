package com.example.birdquiz

data class Bird(
    val id: Int,
    val name: String,
    val englishName: String,
    val description: String,
    val imageResId: Int,
    val isFavorite: Boolean = false
)

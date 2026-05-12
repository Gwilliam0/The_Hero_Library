package com.example.lists

import androidx.compose.ui.Alignment
import java.io.Serializable

// The API returns an image object containing a URL string
data class HeroImages(val sm: String)

data class Hero(
    val id: Int,
    val name: String,
    val images: HeroImages,
    val powerstats: PowerStats,
    val biography: Biography
) : Serializable

data class PowerStats(
    val intelligence: Int,
    val strength: Int,
    val speed: Int,
    val durability: Int,
    val power: Int,
    val combat: Int
) : Serializable

data class Biography(
    val fullName: String,
    val placeOfBirth: String,
    val firstAppearance: String,
    val publisher: String,
    val alignment: String,
) : Serializable
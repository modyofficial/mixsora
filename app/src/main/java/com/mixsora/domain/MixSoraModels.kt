package com.mixsora.domain

import kotlinx.serialization.Serializable
import java.util.UUID

enum class SignatureLookId {
    NATURAL_SKIN_PRO, PORTRA_FILM, FUJI_SOFT, OLD_MONEY, CINEMATIC_PRO,
    DARK_MOODY, GOLDEN_HOUR, FASHION_EDITORIAL, VINTAGE_GOLD, MONOCHROME_MASTER
}

@Serializable
data class EditRecipe(
    val recipeId: String = UUID.randomUUID().toString(),
    val name: String,
    val baseLook: SignatureLookId,
    val lookIntensity: Float = 0.85f,
    val exposureEv: Float = 0f,
    val skinSmoothing: Float = 0.35f,
    val texturePreservation: Float = 0.90f,
    val createdAt: Long = System.currentTimeMillis()
)

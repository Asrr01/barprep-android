package com.barprep.app.data

import androidx.compose.ui.graphics.Color

enum class BookMaterial(val label: String) {
    LINEN("Linen"),
    LEATHER("Leather"),
    MATTE_PAPER("Matte Paper"),
}

enum class BookTypography(val label: String) {
    SERIF("Serif"),
    MODERN("Modern"),
    CRAFT("Craft"),
}

enum class BookEmblem(val label: String) {
    BARPREP_CUP("BarPrep"),
    COFFEE_BEAN("Bean"),
    BOTANICAL_SPRIG("Sprig"),
    COCKTAIL_SHAKER("Shaker"),
}

data class VenueBook(
    val id: String,
    val title: String,
    val categoryTag: String, // "My Bars", "Shared"
    val isFavorite: Boolean,
    val coverColorHex: Long,
    val textColorHex: Long,
    val material: BookMaterial,
    val typography: BookTypography,
    val emblem: BookEmblem,
    val customLogoUri: String? = null,
) {
    val coverColor: Color get() = Color(coverColorHex)
    val textColor: Color get() = Color(textColorHex)
}

data class IngredientSpec(
    val name: String,
    val quantity: Double?,
    val unit: String,
    val secondaryLabel: String? = null,
    val isScalable: Boolean = true,
)

data class RecipeStepSpec(
    val number: Int,
    val title: String,
    val description: String,
    val timerSeconds: Int? = null,
)

data class RecipeSpec(
    val id: String,
    val venueId: String,
    val name: String,
    val nickname: String,
    val temp: String, // "Iced" | "Hot" | "Prep"
    val isSignature: Boolean = false,
    val durationLabel: String,
    val durationSeconds: Int,
    val glassware: String,
    val iceType: String,
    val garnish: String,
    val baseYieldMl: Double? = null,
    val defaultDilutionPct: Int = 0,
    val ingredients: List<IngredientSpec>,
    val steps: List<RecipeStepSpec>,
    val notes: String,
    val counterpartId: String? = null,
)

data class ActiveTimer(
    val id: String,
    val label: String,
    val recipeId: String?,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isRunning: Boolean,
)

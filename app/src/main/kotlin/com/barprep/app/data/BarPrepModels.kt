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
    val subtitle: String,
    val categoryTag: String, // "My Bars", "Shared"
    val isFavorite: Boolean,
    val isCoffeeVenue: Boolean,
    val coverColorHex: Long,
    val textColorHex: Long,
    val material: BookMaterial,
    val typography: BookTypography,
    val emblem: BookEmblem,
    val prepCount: Int,
    val customLogoUri: String? = null,
) {
    val coverColor: Color get() = Color(coverColorHex)
    val textColor: Color get() = Color(textColorHex)
}

data class IngredientSpec(
    val name: String,
    val quantity: Double?,
    val unit: String,
    val secondaryLabel: String? = null, // e.g., "/ 30ml hot water" or "Ice & lemon peel"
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
    val durationLabel: String, // e.g. "03:15 min"
    val durationSeconds: Int,
    val glassware: String,
    val iceType: String,
    val garnish: String,
    val baseYieldMl: Double? = null,
    val defaultDilutionPct: Int = 0,
    val shelfLifeHours: Int? = null,
    val ingredients: List<IngredientItem>,
    val steps: List<RecipeStepSpec>,
    val notes: String,
    val counterpartId: String? = null,
)

typealias IngredientItem = IngredientSpec

enum class PrepStatus(val label: String) {
    FRESH("Fresh"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Expired"),
    DISCARDED("Discarded"),
}

data class PrepBatch(
    val id: String,
    val recipeId: String?,
    val name: String,
    val venueId: String,
    val venueName: String,
    val containerLabel: String,
    val madeAtMillis: Long,
    val expiresAtMillis: Long,
    val isDiscarded: Boolean = false,
) {
    fun status(nowMillis: Long): PrepStatus {
        if (isDiscarded) return PrepStatus.DISCARDED
        val remaining = expiresAtMillis - nowMillis
        if (remaining <= 0L) return PrepStatus.EXPIRED
        if (remaining <= 24L * 3600L * 1000L) return PrepStatus.EXPIRING_SOON
        return PrepStatus.FRESH
    }
}

data class DialInEntry(
    val id: String,
    val venueId: String,
    val beanName: String,
    val roastDaysOff: Int,
    val grinderSetting: Double,
    val doseGrams: Double,
    val yieldGrams: Double,
    val timeSeconds: Int,
    val waterTempC: Int = 93,
    val tdsPercent: Double? = null,
    val tastingTags: List<String>,
    val notes: String,
    val isLockedIn: Boolean,
    val author: String,
    val timestampLabel: String,
) {
    val ratioLabel: String
        get() {
            if (doseGrams <= 0.0) return "1:2.0"
            val ratio = yieldGrams / doseGrams
            return "1:${String.format(java.util.Locale.US, "%.1f", ratio)}"
        }
}

data class ActiveTimer(
    val id: String,
    val label: String,
    val recipeId: String?,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isRunning: Boolean,
)

package com.nutrivision.ai.domain.model

/**
 * User profile data used for BMI, calorie targets, and AI personalization.
 * Stored locally in DataStore; can be synced to Firestore later.
 */
data class UserProfile(
    val displayName: String = "Friend",
    val heightCm: Int = 170,
    val weightKg: Float = 70f,
    val ageYears: Int = 28,
    val sex: Sex = Sex.UNSPECIFIED,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val dailyCalorieGoal: Int = 2000,
    val dailyWaterMl: Int = 2000,
    val dietaryPreferences: Set<String> = emptySet()
) {
    val bmi: Float
        get() = if (heightCm == 0) 0f else weightKg / ((heightCm / 100f) * (heightCm / 100f))

    val bmiCategory: String
        get() = when {
            bmi < 18.5f -> "Underweight"
            bmi < 25f -> "Healthy"
            bmi < 30f -> "Overweight"
            else -> "Obese"
        }
}

enum class Sex { MALE, FEMALE, UNSPECIFIED }
enum class ActivityLevel(val multiplier: Float) {
    SEDENTARY(1.2f),
    LIGHT(1.375f),
    MODERATE(1.55f),
    ACTIVE(1.725f),
    VERY_ACTIVE(1.9f)
}

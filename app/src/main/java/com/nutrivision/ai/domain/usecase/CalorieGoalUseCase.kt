package com.nutrivision.ai.domain.usecase

import com.nutrivision.ai.domain.model.Sex
import com.nutrivision.ai.domain.model.UserProfile
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Computes the recommended daily calorie target using the Mifflin-St Jeor
 * equation, multiplied by the user's activity level. Pure function, easy to
 * unit-test.
 */
class CalorieGoalUseCase @Inject constructor() {
    operator fun invoke(profile: UserProfile): Int {
        val bmr = when (profile.sex) {
            Sex.MALE -> 10 * profile.weightKg + 6.25f * profile.heightCm - 5 * profile.ageYears + 5
            Sex.FEMALE -> 10 * profile.weightKg + 6.25f * profile.heightCm - 5 * profile.ageYears - 161
            Sex.UNSPECIFIED ->
                10 * profile.weightKg + 6.25f * profile.heightCm - 5 * profile.ageYears - 78
        }
        return (bmr * profile.activityLevel.multiplier).roundToInt()
    }
}

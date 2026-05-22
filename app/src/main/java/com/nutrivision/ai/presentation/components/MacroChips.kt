package com.nutrivision.ai.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nutrivision.ai.core.theme.BrandColors
import com.nutrivision.ai.domain.model.Nutrition
import kotlin.math.roundToInt

@Composable
fun MacroChips(nutrition: Nutrition, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ColorPill(BrandColors.MacroProtein) {
            Text("P ${nutrition.proteinGrams.roundToInt()}g")
        }
        ColorPill(BrandColors.MacroCarbs) {
            Text("C ${nutrition.carbsGrams.roundToInt()}g")
        }
        ColorPill(BrandColors.MacroFat) {
            Text("F ${nutrition.fatGrams.roundToInt()}g")
        }
    }
}

package com.nutrivision.ai.presentation.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrivision.ai.core.theme.BrandColors
import com.nutrivision.ai.domain.model.Difficulty
import com.nutrivision.ai.domain.model.Recipe
import com.nutrivision.ai.presentation.components.ColorPill
import com.nutrivision.ai.presentation.components.GlassCard
import com.nutrivision.ai.presentation.components.MacroChips

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    onBack: () -> Unit = {},
    viewModel: RecipesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("AI Recipes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::fetch) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Regenerate")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { IngredientsEditor(state, viewModel) }

            when {
                state.loading -> item { LoadingState() }
                state.error != null -> item { ErrorState(state.error!!, onRetry = viewModel::fetch) }
                state.recipes.isEmpty() -> item { EmptyState() }
                else -> items(state.recipes) { RecipeCard(it) }
            }
        }
    }
}

@Composable
private fun IngredientsEditor(state: RecipesUiState, vm: RecipesViewModel) {
    var text by remember(state.ingredients) {
        mutableStateOf(state.ingredients.joinToString(", "))
    }
    GlassCard {
        Column {
            Text(
                "Ingredients",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("e.g. tomato, eggs, cheese") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    vm.setManualIngredients(text)
                    vm.fetch()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generate recipes", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe) {
    GlassCard {
        Column {
            Text(
                recipe.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                recipe.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorPill(BrandColors.NeonGreen) { Text("${recipe.cookTimeMinutes} min") }
                ColorPill(BrandColors.NeonTeal) { Text(recipe.difficulty.label) }
                ColorPill(BrandColors.DeepPurple) { Text("${recipe.servings} servings") }
            }
            Spacer(Modifier.height(12.dp))
            MacroChips(recipe.estimatedNutrition)
            Spacer(Modifier.height(12.dp))
            if (recipe.ingredients.isNotEmpty()) {
                Text("Ingredients", style = MaterialTheme.typography.titleMedium)
                recipe.ingredients.forEach { Text("• $it", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Spacer(Modifier.height(8.dp))
            }
            if (recipe.steps.isNotEmpty()) {
                Text("Steps", style = MaterialTheme.typography.titleMedium)
                recipe.steps.forEachIndexed { i, step ->
                    Text("${i + 1}. $step", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private val Difficulty.label: String
    get() = when (this) {
        Difficulty.EASY -> "Easy"
        Difficulty.MEDIUM -> "Medium"
        Difficulty.HARD -> "Hard"
    }

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text("Cooking up ideas…", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    GlassCard {
        Column {
            Text(
                "Couldn't generate recipes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
private fun EmptyState() {
    GlassCard {
        Text(
            "Type some ingredients above (or scan food first) to get AI recipe suggestions.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

package week11.st991708434.finalproject.ui.screens.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import week11.st991708434.finalproject.model.CookingTime
import week11.st991708434.finalproject.model.CuisineType
import week11.st991708434.finalproject.model.ServingSize
import week11.st991708434.finalproject.model.SkillLevel
import week11.st991708434.finalproject.ui.components.SelectableChip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealPreferencesStep(
    selectedCuisines: Set<CuisineType>,
    selectedCookingTime: CookingTime,
    selectedSkillLevel: SkillLevel,
    selectedServingSize: ServingSize,
    onToggleCuisine: (CuisineType) -> Unit,
    onSelectCookingTime: (CookingTime) -> Unit,
    onSelectSkillLevel: (SkillLevel) -> Unit,
    onSelectServingSize: (ServingSize) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Meal Preferences",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Favorite Cuisines
        Text(
            text = "Favorite Cuisines",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CuisineType.entries.forEach { cuisine ->
                SelectableChip(
                    text = cuisine.displayName,
                    selected = cuisine in selectedCuisines,
                    onClick = { onToggleCuisine(cuisine) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cooking Time
        Text(
            text = "Cooking Time",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CookingTime.entries.forEach { time ->
                SelectableChip(
                    text = time.displayName,
                    selected = time == selectedCookingTime,
                    onClick = { onSelectCookingTime(time) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Skill Level
        Text(
            text = "Skill Level",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkillLevel.entries.forEach { level ->
                SelectableChip(
                    text = level.displayName,
                    selected = level == selectedSkillLevel,
                    onClick = { onSelectSkillLevel(level) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Serving Size
        Text(
            text = "Serving Size",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ServingSize.entries.forEach { size ->
                SelectableChip(
                    text = size.displayName,
                    selected = size == selectedServingSize,
                    onClick = { onSelectServingSize(size) }
                )
            }
        }
    }
}

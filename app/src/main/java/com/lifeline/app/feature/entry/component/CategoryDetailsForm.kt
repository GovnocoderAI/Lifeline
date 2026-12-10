package com.lifeline.app.feature.entry.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lifeline.app.R
import com.lifeline.app.core.designsystem.component.ScoreSelector
import com.lifeline.app.core.designsystem.theme.Spacing
import com.lifeline.app.domain.model.ActivityDetails
import com.lifeline.app.domain.model.CustomDetails
import com.lifeline.app.domain.model.Exercise
import com.lifeline.app.domain.model.FoodDetails
import com.lifeline.app.domain.model.MealType
import com.lifeline.app.domain.model.SleepDetails
import com.lifeline.app.domain.model.StudyDetails
import com.lifeline.app.domain.model.WorkoutDetails

@Composable
fun CategoryDetailsForm(
    details: ActivityDetails,
    onDetailsChange: (ActivityDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        when (details) {
            is SleepDetails -> SleepForm(details, onDetailsChange)
            is FoodDetails -> FoodForm(details, onDetailsChange)
            is WorkoutDetails -> WorkoutForm(details, onDetailsChange)
            is StudyDetails -> StudyForm(details, onDetailsChange)
            is CustomDetails -> CustomForm(details, onDetailsChange)
        }
    }
}

@Composable
private fun SleepForm(details: SleepDetails, onChange: (ActivityDetails) -> Unit) {
    LabeledScore(
        label = stringResource(R.string.details_sleep_quality),
        value = details.quality,
        onChange = { onChange(details.copy(quality = it)) }
    )
}

@Composable
private fun FoodForm(details: FoodDetails, onChange: (ActivityDetails) -> Unit) {
    Text(
        text = stringResource(R.string.details_food_meal_type),
        style = MaterialTheme.typography.labelLarge
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        MealType.entries.forEach { meal ->
            FilterChip(
                selected = details.mealType == meal,
                onClick = { onChange(details.copy(mealType = meal)) },
                label = { Text(stringResource(meal.labelRes())) }
            )
        }
    }
    OutlinedTextField(
        value = details.description,
        onValueChange = { onChange(details.copy(description = it)) },
        label = { Text(stringResource(R.string.details_food_description)) },
        modifier = Modifier.fillMaxWidth()
    )
    NumberField(
        label = stringResource(R.string.details_food_calories),
        value = details.calories,
        onValueChange = { onChange(details.copy(calories = it)) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun WorkoutForm(details: WorkoutDetails, onChange: (ActivityDetails) -> Unit) {
    OutlinedTextField(
        value = details.workoutType,
        onValueChange = { onChange(details.copy(workoutType = it)) },
        label = { Text(stringResource(R.string.details_workout_type)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    LabeledScore(
        label = stringResource(R.string.details_workout_intensity),
        value = details.intensity,
        onChange = { onChange(details.copy(intensity = it)) }
    )
    Text(
        text = stringResource(R.string.details_workout_exercises),
        style = MaterialTheme.typography.labelLarge
    )
    details.exercises.forEachIndexed { index, exercise ->
        ExerciseEditorCard(
            exercise = exercise,
            onChange = { updated ->
                val list = details.exercises.toMutableList().also { it[index] = updated }
                onChange(details.copy(exercises = list))
            },
            onRemove = {
                val list = details.exercises.toMutableList().also { it.removeAt(index) }
                onChange(details.copy(exercises = list))
            }
        )
    }
    TextButton(
        onClick = { onChange(details.copy(exercises = details.exercises + Exercise(name = ""))) }
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(Spacing.xs))
        Text(stringResource(R.string.details_workout_add_exercise))
    }
}

@Composable
private fun StudyForm(details: StudyDetails, onChange: (ActivityDetails) -> Unit) {
    OutlinedTextField(
        value = details.subject,
        onValueChange = { onChange(details.copy(subject = it)) },
        label = { Text(stringResource(R.string.details_study_subject)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    LabeledScore(
        label = stringResource(R.string.details_study_focus),
        value = details.focusLevel,
        onChange = { onChange(details.copy(focusLevel = it)) }
    )
    NumberField(
        label = stringResource(R.string.details_study_pomodoros),
        value = details.pomodoros,
        onValueChange = { onChange(details.copy(pomodoros = it ?: 0)) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CustomForm(details: CustomDetails, onChange: (ActivityDetails) -> Unit) {
    OutlinedTextField(
        value = details.text,
        onValueChange = { onChange(details.copy(text = it)) },
        label = { Text(stringResource(R.string.details_custom_text)) },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ExerciseEditorCard(
    exercise: Exercise,
    onChange: (Exercise) -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = exercise.name,
                    onValueChange = { onChange(exercise.copy(name = it)) },
                    label = { Text(stringResource(R.string.details_exercise_name)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.action_remove)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                NumberField(
                    label = stringResource(R.string.details_exercise_sets),
                    value = exercise.sets,
                    onValueChange = { onChange(exercise.copy(sets = it)) },
                    modifier = Modifier.weight(1f)
                )
                NumberField(
                    label = stringResource(R.string.details_exercise_reps),
                    value = exercise.reps,
                    onValueChange = { onChange(exercise.copy(reps = it)) },
                    modifier = Modifier.weight(1f)
                )
                DecimalField(
                    label = stringResource(R.string.details_exercise_weight),
                    value = exercise.weightKg,
                    onValueChange = { onChange(exercise.copy(weightKg = it)) },
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

@Composable
private fun LabeledScore(label: String, value: Int?, onChange: (Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        ScoreSelector(value = value, onChange = onChange)
    }
}

@Composable
private fun NumberField(
    label: String,
    value: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value?.toString().orEmpty(),
        onValueChange = { text -> onValueChange(text.filter(Char::isDigit).take(5).toIntOrNull()) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
private fun DecimalField(
    label: String,
    value: Double?,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty(),
        onValueChange = { text ->
            val normalized = text.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
            onValueChange(normalized.toDoubleOrNull())
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

private fun MealType.labelRes(): Int = when (this) {
    MealType.BREAKFAST -> R.string.meal_breakfast
    MealType.LUNCH -> R.string.meal_lunch
    MealType.DINNER -> R.string.meal_dinner
    MealType.SNACK -> R.string.meal_snack
}

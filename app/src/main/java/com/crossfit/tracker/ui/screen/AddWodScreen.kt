package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.data.model.WodType
import com.crossfit.tracker.ui.viewmodel.WodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWodScreen(
    onNavigateBack: () -> Unit,
    wodViewModel: WodViewModel = viewModel()
) {
    var wodName by remember { mutableStateOf("") }
    var selectedWodType by remember { mutableStateOf(WodType.FOR_TIME) }
    var description by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var timeMinutes by remember { mutableStateOf("") }
    var timeSeconds by remember { mutableStateOf("") }
    var rounds by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }

    val saveSuccess by wodViewModel.saveSuccess.collectAsState()

    LaunchedEffect(saveSuccess) {
        if (saveSuccess == true) {
            wodViewModel.clearSaveSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Log WOD",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            AddWodField(
                value = wodName,
                onValueChange = { wodName = it },
                label = "WOD NAME (OPTIONAL)",
                placeholder = "e.g. Fran, Murph, Custom",
                config = TextFieldConfig(singleLine = true)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WORKOUT TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WodTypeSegmentSelector(
                    selectedType = selectedWodType,
                    onTypeSelected = { selectedWodType = it }
                )
            }

            AddWodField(
                value = description,
                onValueChange = { description = it },
                label = "WORKOUT DESCRIPTION",
                placeholder = "e.g. 21-15-9 Thruster 43kg, Pull-ups",
                config = TextFieldConfig(minLines = 3, maxLines = 6)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "RESULT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (selectedWodType) {
                    WodType.FOR_TIME, WodType.TABATA, WodType.CUSTOM -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AddWodField(
                                value = timeMinutes,
                                onValueChange = { timeMinutes = it.filter { c -> c.isDigit() } },
                                label = "MINUTES",
                                placeholder = "0",
                                modifier = Modifier.weight(1f),
                                config = TextFieldConfig(keyboardType = KeyboardType.Number, singleLine = true)
                            )
                            AddWodField(
                                value = timeSeconds,
                                onValueChange = { timeSeconds = it.filter { c -> c.isDigit() } },
                                label = "SECONDS",
                                placeholder = "00",
                                modifier = Modifier.weight(1f),
                                config = TextFieldConfig(keyboardType = KeyboardType.Number, singleLine = true)
                            )
                        }
                    }
                    WodType.AMRAP, WodType.EMOM -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AddWodField(
                                value = rounds,
                                onValueChange = { rounds = it.filter { c -> c.isDigit() } },
                                label = "ROUNDS",
                                placeholder = "0",
                                modifier = Modifier.weight(1f),
                                config = TextFieldConfig(keyboardType = KeyboardType.Number, singleLine = true)
                            )
                            AddWodField(
                                value = reps,
                                onValueChange = { reps = it.filter { c -> c.isDigit() } },
                                label = "+ REPS",
                                placeholder = "0",
                                modifier = Modifier.weight(1f),
                                config = TextFieldConfig(keyboardType = KeyboardType.Number, singleLine = true)
                            )
                        }
                    }
                }
            }

            AddWodField(
                value = notes,
                onValueChange = { notes = it },
                label = "NOTES (OPTIONAL)",
                placeholder = "How did it feel? Scaling used?",
                config = TextFieldConfig(minLines = 2, maxLines = 4)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val totalSeconds = when {
                        timeMinutes.isNotEmpty() || timeSeconds.isNotEmpty() ->
                            (timeMinutes.toIntOrNull() ?: 0) * 60 + (timeSeconds.toIntOrNull() ?: 0)
                        else -> null
                    }
                    wodViewModel.insertWod(
                        wodName = wodName,
                        wodType = selectedWodType,
                        description = description,
                        timeSeconds = totalSeconds,
                        rounds = rounds.toIntOrNull(),
                        reps = reps.toIntOrNull(),
                        notes = notes
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "SAVE WOD",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private data class TextFieldConfig(
    val keyboardType: KeyboardType = KeyboardType.Text,
    val singleLine: Boolean = false,
    val minLines: Int = 1,
    val maxLines: Int = Int.MAX_VALUE
)

@Composable
private fun AddWodField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    config: TextFieldConfig = TextFieldConfig()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = config.singleLine,
        minLines = config.minLines,
        maxLines = config.maxLines,
        keyboardOptions = KeyboardOptions(keyboardType = config.keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
private fun WodTypeSegmentSelector(
    selectedType: WodType,
    onTypeSelected: (WodType) -> Unit
) {
    val types = listOf(WodType.FOR_TIME, WodType.AMRAP, WodType.EMOM, WodType.TABATA, WodType.CUSTOM)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            types.forEach { type ->
                val selected = selectedType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (selected) Modifier.background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(8.dp)
                            ) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = { onTypeSelected(type) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = type.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

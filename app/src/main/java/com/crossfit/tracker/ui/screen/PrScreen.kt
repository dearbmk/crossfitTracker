package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.data.model.DEFAULT_EXERCISES
import com.crossfit.tracker.data.model.PersonalRecord
import com.crossfit.tracker.ui.viewmodel.PrViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrScreen(prViewModel: PrViewModel = viewModel()) {
    val allPrs by prViewModel.allPrs.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val groupedPrs = remember(allPrs) { allPrs.groupBy { it.exerciseName } }
    val bestPrs = remember(groupedPrs) {
        groupedPrs
            .mapNotNull { (_, records) -> records.maxByOrNull { it.weight } }
            .sortedBy { it.exerciseName }
    }

    if (showAddDialog) {
        AddPrDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { exercise, weight, reps, notes ->
                prViewModel.insertPr(exercise, weight, reps, notes)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add PR", modifier = Modifier.size(24.dp))
            }
        }
    ) { padding ->
        if (bestPrs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "No PRs yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Track your personal records",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    PrScreenHeader(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp))
                }
                item {
                    PrStatsRow(
                        totalLifts = allPrs.size,
                        exerciseCount = bestPrs.size,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "Major Lifts",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Your strength benchmarks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
                items(bestPrs, key = { it.exerciseName }) { pr ->
                    PrCard(
                        pr = pr,
                        allRecords = groupedPrs[pr.exerciseName] ?: emptyList(),
                        onDelete = { prViewModel.deletePr(it) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun PrScreenHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "Personal Records",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun PrStatsRow(
    totalLifts: Int,
    exerciseCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PrStatCard(
            icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) },
            label = "TOTAL LIFTS",
            value = totalLifts.toString(),
            modifier = Modifier.weight(1f)
        )
        PrStatCard(
            icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) },
            label = "EXERCISES",
            value = exerciseCount.toString(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PrStatCard(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun PrCard(
    pr: PersonalRecord,
    allRecords: List<PersonalRecord>,
    onDelete: (PersonalRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val isNewPr = allRecords.size == 1 || allRecords.maxByOrNull { it.date }?.id == pr.id

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
    ) {
        Column {
            PrCardHeader(
                pr = pr,
                isNewPr = isNewPr,
                allRecords = allRecords,
                expanded = expanded,
                dateFormat = dateFormat,
                onExpandToggle = { expanded = !expanded }
            )
            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                PrExpandedContent(allRecords = allRecords, pr = pr, dateFormat = dateFormat, onDelete = onDelete)
            }
        }
    }
}

@Composable
private fun PrCardHeader(
    pr: PersonalRecord,
    isNewPr: Boolean,
    allRecords: List<PersonalRecord>,
    expanded: Boolean,
    dateFormat: SimpleDateFormat,
    onExpandToggle: () -> Unit
) {
    val hasMultipleRecords = allRecords.size > 1
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PrCardIcon(expanded = expanded)
        Spacer(modifier = Modifier.width(12.dp))
        PrExerciseInfo(pr = pr, isNewPr = isNewPr, hasMultipleRecords = hasMultipleRecords, dateFormat = dateFormat, modifier = Modifier.weight(1f))
        PrExpandButton(expanded = expanded, hasMultipleRecords = hasMultipleRecords, onExpandToggle = onExpandToggle)
    }
}

@Composable
private fun PrCardIcon(expanded: Boolean) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (expanded) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.FitnessCenter,
            contentDescription = null,
            tint = if (expanded) Color.White else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun PrExerciseInfo(
    pr: PersonalRecord,
    isNewPr: Boolean,
    hasMultipleRecords: Boolean,
    dateFormat: SimpleDateFormat,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pr.exerciseName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isNewPr && hasMultipleRecords) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(50.dp)) {
                    Text(
                        text = "New PR",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black
                    )
                }
            }
        }
        val prText = if (pr.reps == 1) "%.1f kg".format(pr.weight)
                     else "%.1f kg x %d".format(pr.weight, pr.reps)
        Text(
            text = "PR: $prText · ${dateFormat.format(Date(pr.date))}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrExpandButton(expanded: Boolean, hasMultipleRecords: Boolean, onExpandToggle: () -> Unit) {
    if (hasMultipleRecords) {
        IconButton(onClick = onExpandToggle) {
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrExpandedContent(
    allRecords: List<PersonalRecord>,
    pr: PersonalRecord,
    dateFormat: SimpleDateFormat,
    onDelete: (PersonalRecord) -> Unit
) {
    val sortedRecords = allRecords.sortedBy { it.date }
    val maxWeight = sortedRecords.maxOfOrNull { it.weight } ?: 1f
    Column(modifier = Modifier.padding(16.dp)) {
        PrWeightBarChart(sortedRecords = sortedRecords, pr = pr, maxWeight = maxWeight)
        Spacer(modifier = Modifier.height(12.dp))
        sortedRecords.reversed().forEach { record ->
            PrRecordRow(record = record, pr = pr, dateFormat = dateFormat, onDelete = onDelete)
        }
    }
}

@Composable
private fun PrWeightBarChart(
    sortedRecords: List<PersonalRecord>,
    pr: PersonalRecord,
    maxWeight: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        sortedRecords.takeLast(10).forEach { record ->
            val fraction = (record.weight / maxWeight).coerceIn(0.1f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(
                        if (record.id == pr.id) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
            )
        }
    }
}

@Composable
private fun PrRecordRow(
    record: PersonalRecord,
    pr: PersonalRecord,
    dateFormat: SimpleDateFormat,
    onDelete: (PersonalRecord) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dateFormat.format(Date(record.date)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (record.reps == 1) "%.1f kg".format(record.weight)
                   else "%.1f kg × %d".format(record.weight, record.reps),
            style = MaterialTheme.typography.titleSmall,
            color = if (record.id == pr.id) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = { onDelete(record) }, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPrDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Float, Int, String) -> Unit
) {
    var exerciseName by remember { mutableStateOf("") }
    var customExercise by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    var showDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Add Personal Record",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = showDropdown,
                    onExpandedChange = { showDropdown = !showDropdown }
                ) {
                    OutlinedTextField(
                        value = exerciseName,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text(
                                "EXERCISE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = showDropdown,
                        onDismissRequest = { showDropdown = false }
                    ) {
                        (DEFAULT_EXERCISES + listOf("Custom")).forEach { exercise ->
                            DropdownMenuItem(
                                text = { Text(exercise) },
                                onClick = {
                                    exerciseName = exercise
                                    showDropdown = false
                                }
                            )
                        }
                    }
                }

                if (exerciseName == "Custom" || exerciseName.isEmpty()) {
                    OutlinedTextField(
                        value = customExercise,
                        onValueChange = { customExercise = it },
                        label = {
                            Text(
                                "CUSTOM EXERCISE NAME",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    label = {
                        Text(
                            "WEIGHT (KG)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it.filter { c -> c.isDigit() } },
                    label = {
                        Text(
                            "REPS (1 FOR 1RM)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = {
                        Text(
                            "NOTES (OPTIONAL)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalExercise = if (exerciseName == "Custom" || exerciseName.isEmpty()) customExercise else exerciseName
                    val weightFloat = weight.toFloatOrNull() ?: 0f
                    val repsInt = reps.toIntOrNull() ?: 1
                    if (finalExercise.isNotBlank() && weightFloat > 0) {
                        onConfirm(finalExercise, weightFloat, repsInt, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("SAVE PR", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "Cancel",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

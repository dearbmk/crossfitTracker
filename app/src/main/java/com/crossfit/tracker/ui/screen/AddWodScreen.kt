package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.data.model.WodType
import com.crossfit.tracker.ui.theme.AddWodBackground
import com.crossfit.tracker.ui.theme.AddWodSurface
import com.crossfit.tracker.ui.theme.CrossFitOrange
import com.crossfit.tracker.ui.theme.CrossFitTextPrimary
import com.crossfit.tracker.ui.theme.NeonAccent
import com.crossfit.tracker.ui.viewmodel.WodViewModel
import java.text.SimpleDateFormat
import java.util.*

private val AddWodTextSecondary = Color(0xFF888888)
private val AddWodBorder = Color(0xFF2A2A2A)

@Composable
fun AddWodScreen(
    onNavigateBack: () -> Unit,
    wodViewModel: WodViewModel = viewModel()
) {
    var selectedWodType by remember { mutableStateOf(WodType.FOR_TIME) }
    var description by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var timeMinutes by remember { mutableStateOf("") }
    var timeSeconds by remember { mutableStateOf("") }
    var rounds by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var isRxSelected by remember { mutableStateOf(true) }
    var tags by remember { mutableStateOf(listOf<String>()) }

    val saveSuccess by wodViewModel.saveSuccess.collectAsState()

    LaunchedEffect(saveSuccess) {
        if (saveSuccess == true) {
            wodViewModel.clearSaveSuccess()
            onNavigateBack()
        }
    }

    LaunchedEffect(description, notes) {
        val regex = Regex("#(\\w+)")
        val detected = (regex.findAll(description) + regex.findAll(notes))
            .map { it.groupValues[1] }
            .filter { it.isNotBlank() }
            .distinct()
            .toList()
        tags = detected
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AddWodBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            AddWodHeader(
                onClose = onNavigateBack,
                onSave = {
                    val totalSeconds = when {
                        timeMinutes.isNotEmpty() || timeSeconds.isNotEmpty() ->
                            (timeMinutes.toIntOrNull() ?: 0) * 60 + (timeSeconds.toIntOrNull() ?: 0)
                        else -> null
                    }
                    wodViewModel.insertWod(
                        wodName = "",
                        wodType = selectedWodType,
                        description = description,
                        timeSeconds = totalSeconds,
                        rounds = rounds.toIntOrNull(),
                        reps = reps.toIntOrNull(),
                        notes = notes,
                        isRx = isRxSelected,
                        tags = tags.joinToString(",")
                    )
                }
            )

            DateTimeRow()

            WodTypeTabStrip(
                selectedType = selectedWodType,
                onTypeSelected = { selectedWodType = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            PrescribedSection(
                description = description,
                onDescriptionChange = { description = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            WorkoutStatusSection(
                isRx = isRxSelected,
                onToggle = { isRxSelected = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            WorkoutResultSection(
                wodType = selectedWodType,
                timeMinutes = timeMinutes,
                timeSeconds = timeSeconds,
                rounds = rounds,
                reps = reps,
                onTimeMinutesChange = { timeMinutes = it.filter(Char::isDigit) },
                onTimeSecondsChange = { timeSeconds = it.filter(Char::isDigit) },
                onRoundsChange = { rounds = it.filter(Char::isDigit) },
                onRepsChange = { reps = it.filter(Char::isDigit) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            PerformanceNotesSection(
                notes = notes,
                onNotesChange = { notes = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            DetectedTagsSection(
                tags = tags,
                onRemoveTag = { removed -> tags = tags.filter { it != removed } }
            )

            Spacer(modifier = Modifier.height(20.dp))

            MediaRow()

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun AddWodHeader(
    onClose: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AddWodBackground)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AddWodSurface)
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = CrossFitTextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Text(
            text = "Log Workout",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CrossFitTextPrimary,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
        )

        TextButton(onClick = onSave) {
            Text(
                text = "Save",
                color = CrossFitOrange,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }

    HorizontalDivider(color = AddWodBorder, thickness = 1.dp)
}

@Composable
private fun DateTimeRow() {
    val (dateText, timeText) = remember {
        val now = Date()
        SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(now) to
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = CrossFitOrange,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = dateText,
                color = CrossFitTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = CrossFitOrange,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = timeText,
                color = CrossFitTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }

    HorizontalDivider(color = AddWodBorder, thickness = 1.dp)
}

@Composable
private fun WodTypeTabStrip(
    selectedType: WodType,
    onTypeSelected: (WodType) -> Unit
) {
    val types = listOf(WodType.FOR_TIME, WodType.AMRAP, WodType.EMOM, WodType.TABATA)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        types.forEach { type ->
            val isSelected = selectedType == type
            Column(
                modifier = Modifier
                    .clickable { onTypeSelected(type) }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = type.displayName,
                    color = if (isSelected) NeonAccent else AddWodTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(40.dp)
                            .background(NeonAccent, RoundedCornerShape(1.dp))
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }

    HorizontalDivider(color = AddWodBorder, thickness = 1.dp)
}

@Composable
private fun PrescribedSection(
    description: String,
    onDescriptionChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(text = "PRESCRIBED (RX)")
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = AddWodTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 100.dp),
            placeholder = {
                Text(
                    text = "Enter workout description...\nUse #Deadlift #BoxJump to tag movements",
                    color = AddWodTextSecondary,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrossFitOrange.copy(alpha = 0.6f),
                unfocusedBorderColor = AddWodBorder,
                focusedContainerColor = AddWodSurface,
                unfocusedContainerColor = AddWodSurface,
                focusedTextColor = CrossFitTextPrimary,
                unfocusedTextColor = CrossFitTextPrimary
            ),
            shape = RoundedCornerShape(10.dp),
            minLines = 4
        )
    }
}

@Composable
private fun WorkoutStatusSection(
    isRx: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        SectionLabel(text = "WORKOUT STATUS")
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(AddWodSurface)
                .padding(4.dp)
        ) {
            RxScaledChip(
                label = "RX",
                selected = isRx,
                selectedColor = CrossFitOrange,
                onClick = { onToggle(true) }
            )
            RxScaledChip(
                label = "SCALED",
                selected = !isRx,
                selectedColor = Color(0xFF555555),
                onClick = { onToggle(false) }
            )
        }
    }
}

@Composable
private fun RxScaledChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .then(if (selected) Modifier.background(selectedColor) else Modifier)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else AddWodTextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun WorkoutResultSection(
    wodType: WodType,
    timeMinutes: String,
    timeSeconds: String,
    rounds: String,
    reps: String,
    onTimeMinutesChange: (String) -> Unit,
    onTimeSecondsChange: (String) -> Unit,
    onRoundsChange: (String) -> Unit,
    onRepsChange: (String) -> Unit
) {
    val labelText = when (wodType) {
        WodType.AMRAP, WodType.EMOM -> "WORKOUT RESULT (${wodType.displayName.uppercase()})"
        else -> "WORKOUT RESULT (FOR TIME)"
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        SectionLabel(text = labelText)
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, CrossFitOrange, RoundedCornerShape(12.dp))
                .background(AddWodSurface, RoundedCornerShape(12.dp))
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            when (wodType) {
                WodType.AMRAP, WodType.EMOM -> RoundsRepsInput(
                    rounds = rounds,
                    reps = reps,
                    onRoundsChange = onRoundsChange,
                    onRepsChange = onRepsChange
                )
                else -> TimeInput(
                    minutes = timeMinutes,
                    seconds = timeSeconds,
                    onMinutesChange = onTimeMinutesChange,
                    onSecondsChange = onTimeSecondsChange
                )
            }
        }
    }
}

@Composable
private fun TimeInput(
    minutes: String,
    seconds: String,
    onMinutesChange: (String) -> Unit,
    onSecondsChange: (String) -> Unit
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        ResultNumberField(
            value = minutes,
            onValueChange = onMinutesChange,
            placeholder = "08"
        )
        Text(
            text = ":",
            color = CrossFitTextPrimary,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp)
        )
        ResultNumberField(
            value = seconds,
            onValueChange = onSecondsChange,
            placeholder = "42"
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "MIN",
            color = AddWodTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 40.dp)
        )
        Text(
            text = "SEC",
            color = AddWodTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RoundsRepsInput(
    rounds: String,
    reps: String,
    onRoundsChange: (String) -> Unit,
    onRepsChange: (String) -> Unit
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        ResultNumberField(
            value = rounds,
            onValueChange = onRoundsChange,
            placeholder = "05"
        )
        Text(
            text = "+",
            color = CrossFitTextPrimary,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp)
        )
        ResultNumberField(
            value = reps,
            onValueChange = onRepsChange,
            placeholder = "12"
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "ROUNDS",
            color = AddWodTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 32.dp)
        )
        Text(
            text = "REPS",
            color = AddWodTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ResultNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.width(80.dp),
        placeholder = {
            Text(
                text = placeholder,
                color = AddWodTextSecondary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        },
        textStyle = LocalTextStyle.current.copy(
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = CrossFitTextPrimary
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedTextColor = CrossFitTextPrimary,
            unfocusedTextColor = CrossFitTextPrimary
        )
    )
}

@Composable
private fun PerformanceNotesSection(
    notes: String,
    onNotesChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(text = "MY PERFORMANCE NOTES")
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = AddWodTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 80.dp),
            placeholder = {
                Text(
                    text = "How did it feel? Any notes on performance...",
                    color = AddWodTextSecondary,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrossFitOrange.copy(alpha = 0.6f),
                unfocusedBorderColor = AddWodBorder,
                focusedContainerColor = AddWodSurface,
                unfocusedContainerColor = AddWodSurface,
                focusedTextColor = CrossFitTextPrimary,
                unfocusedTextColor = CrossFitTextPrimary
            ),
            shape = RoundedCornerShape(10.dp),
            minLines = 3
        )
    }
}

@Composable
private fun DetectedTagsSection(
    tags: List<String>,
    onRemoveTag: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        SectionLabel(text = "DETECTED TAGS")
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tags.forEach { tag ->
                TagChip(
                    tag = tag,
                    onRemove = { onRemoveTag(tag) }
                )
            }
            AddTagButton()
        }
    }
}

@Composable
private fun TagChip(
    tag: String,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(NeonAccent.copy(alpha = 0.15f))
            .border(1.dp, NeonAccent.copy(alpha = 0.4f), RoundedCornerShape(50.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "#$tag",
            color = NeonAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove tag",
                tint = NeonAccent.copy(alpha = 0.7f),
                modifier = Modifier.size(10.dp)
            )
        }
    }
}

@Composable
private fun AddTagButton() {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(AddWodSurface)
            .border(1.dp, AddWodBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add tag",
            tint = AddWodTextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MediaRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MediaButton(
            icon = Icons.Default.Photo,
            label = "Add Photo",
            modifier = Modifier.weight(1f)
        )
        MediaButton(
            icon = Icons.Default.Share,
            label = "Share Result",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MediaButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(80.dp)
            .border(1.5.dp, AddWodBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AddWodTextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = AddWodTextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = AddWodTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp
    )
}

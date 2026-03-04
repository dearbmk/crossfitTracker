package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.data.model.PersonalRecord
import com.crossfit.tracker.data.model.WodEntry
import com.crossfit.tracker.data.model.WodType
import com.crossfit.tracker.ui.viewmodel.PrViewModel
import com.crossfit.tracker.ui.viewmodel.WodViewModel
import com.crossfit.tracker.util.formatTime
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onAddWod: () -> Unit,
    onOpenTimer: () -> Unit,
    wodViewModel: WodViewModel = viewModel(),
    prViewModel: PrViewModel = viewModel()
) {
    val todayWods by wodViewModel.todayWods.collectAsState()
    val allWods by wodViewModel.allWods.collectAsState()
    val allPrs by prViewModel.allPrs.collectAsState()

    val weeklyCompletedDays = computeWeeklyCompletedDays(allWods)
    val bestPrPerExercise = allPrs
        .groupBy { it.exerciseName }
        .mapNotNull { (_, records) -> records.maxByOrNull { it.weight } }
        .sortedBy { it.exerciseName }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddWod,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log WOD", modifier = Modifier.size(24.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item { HomeHeader() }
            item {
                WeeklyProgressCard(
                    weeklyCompletedDays = weeklyCompletedDays,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                TodaysWodCard(
                    todayWods = todayWods,
                    wodViewModel = wodViewModel,
                    onOpenTimer = onOpenTimer,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                QuickStatsRow(
                    totalWods = allWods.size,
                    thisWeekWods = weeklyCompletedDays,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            if (bestPrPerExercise.isNotEmpty()) {
                item {
                    PrRecordsSection(
                        prs = bestPrPerExercise,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "WOD Log",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Calendar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyProgressCard(
    weeklyCompletedDays: Int,
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
    val todayIndex = run {
        val cal = Calendar.getInstance()
        val dow = cal[Calendar.DAY_OF_WEEK]
        // Calendar.MONDAY=2..SUNDAY=1, convert to 0=Mon..6=Sun
        (dow + 5) % 7
    }
    val goalDays = 7
    val progressFraction = (weeklyCompletedDays.toFloat() / goalDays).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly Progress",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$weeklyCompletedDays OF $goalDays GOALS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLabels.forEachIndexed { index, label ->
                    val isCompleted = index < weeklyCompletedDays
                    val isToday = index == todayIndex
                    DayIndicator(
                        label = label,
                        isCompleted = isCompleted,
                        isToday = isToday && !isCompleted
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${(progressFraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun DayIndicator(
    label: String,
    isCompleted: Boolean,
    isToday: Boolean
) {
    val size = 36.dp
    Box(
        modifier = Modifier
            .size(size)
            .then(
                when {
                    isCompleted -> Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary)
                    isToday -> Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            1.5.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                    else -> Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodaysWodCard(
    todayWods: List<WodEntry>,
    wodViewModel: WodViewModel,
    onOpenTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF1A0F05),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
    ) {
        if (todayWods.isEmpty()) {
            TodaysWodEmpty(onOpenTimer = onOpenTimer)
        } else {
            TodaysWodContent(
                wod = todayWods.first(),
                wodViewModel = wodViewModel,
                onOpenTimer = onOpenTimer
            )
        }
    }
}

@Composable
private fun TodaysWodEmpty(onOpenTimer: () -> Unit) {
    Column(modifier = Modifier.padding(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "TODAY'S WOD",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = "FOR TIME",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Black
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No WOD logged today",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onOpenTimer,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "START TIMER",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TodaysWodContent(
    wod: WodEntry,
    wodViewModel: WodViewModel,
    onOpenTimer: () -> Unit
) {
    val wodType = WodType.entries.find { it.name == wod.wodType } ?: WodType.CUSTOM
    Column(modifier = Modifier.padding(20.dp)) {
        WodTitleRow(wod = wod, wodType = wodType)
        WodDescriptionSection(description = wod.description)
        Spacer(modifier = Modifier.height(16.dp))
        WodResultRow(wod = wod, wodViewModel = wodViewModel, onOpenTimer = onOpenTimer)
    }
}

@Composable
private fun WodTitleRow(wod: WodEntry, wodType: WodType) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = if (wod.wodName.isNotBlank()) wod.wodName else "TODAY'S WOD",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(50.dp)
        ) {
            Text(
                text = wodType.displayName.uppercase(),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun WodDescriptionSection(description: String) {
    if (description.isBlank()) return
    Spacer(modifier = Modifier.height(12.dp))
    description.lines().take(5).filter { it.isNotBlank() }.forEach { line ->
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 7.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WodResultRow(wod: WodEntry, wodViewModel: WodViewModel, onOpenTimer: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WodResultLabel(wod = wod, wodViewModel = wodViewModel)
        Button(
            onClick = onOpenTimer,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "START TIMER",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WodResultLabel(wod: WodEntry, wodViewModel: WodViewModel) {
    Column {
        val resultLabel = when {
            wod.timeSeconds != null -> "BEST TIME"
            wod.rounds != null -> "LAST RESULT"
            else -> "RESULT"
        }
        Text(
            text = resultLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val resultValue = when {
            wod.timeSeconds != null -> formatTime(wod.timeSeconds)
            wod.rounds != null -> "${wod.rounds} rds + ${wod.reps ?: 0} reps"
            else -> "—"
        }
        Text(
            text = resultValue,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun QuickStatsRow(
    totalWods: Int,
    thisWeekWods: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickStatCard(
            label = "TOTAL WODS",
            value = totalWods.toString(),
            modifier = Modifier.weight(1f)
        )
        QuickStatCard(
            label = "THIS WEEK",
            value = thisWeekWods.toString(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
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
private fun PrRecordsSection(
    prs: List<PersonalRecord>,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "1RM Records",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = {}) {
                Text(
                    text = "See All",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            prs.take(6).forEach { pr ->
                PrRecordChip(pr = pr, dateFormat = dateFormat)
            }
        }
    }
}

@Composable
private fun PrRecordChip(
    pr: PersonalRecord,
    dateFormat: SimpleDateFormat
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(140.dp)
            .border(
                width = 4.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 0.dp, bottomEnd = 0.dp)
            )
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Text(
                text = pr.exerciseName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "%.1f kg".format(pr.weight),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dateFormat.format(Date(pr.date)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private fun computeWeeklyCompletedDays(allWods: List<WodEntry>): Int {
    val cal = Calendar.getInstance()
    val today = cal.timeInMillis
    cal[Calendar.DAY_OF_WEEK] = cal.firstDayOfWeek
    cal[Calendar.HOUR_OF_DAY] = 0
    cal[Calendar.MINUTE] = 0
    cal[Calendar.SECOND] = 0
    cal[Calendar.MILLISECOND] = 0
    // Adjust to Monday-based week
    val dayOfWeek = cal[Calendar.DAY_OF_WEEK]
    val daysToMonday = (dayOfWeek - Calendar.MONDAY + 7) % 7
    cal.add(Calendar.DAY_OF_YEAR, -daysToMonday)
    val weekStart = cal.timeInMillis

    return allWods
        .filter { it.date >= weekStart && it.date <= today }
        .map { wod ->
            val wodCal = Calendar.getInstance()
            wodCal.timeInMillis = wod.date
            wodCal[Calendar.HOUR_OF_DAY] = 0
            wodCal[Calendar.MINUTE] = 0
            wodCal[Calendar.SECOND] = 0
            wodCal[Calendar.MILLISECOND] = 0
            wodCal.timeInMillis
        }
        .distinct()
        .size
}

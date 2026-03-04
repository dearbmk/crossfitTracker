package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.data.model.WodEntry
import com.crossfit.tracker.data.model.WodType
import com.crossfit.tracker.ui.theme.CrossFitDarkBg
import com.crossfit.tracker.ui.theme.CrossFitDarkSurface
import com.crossfit.tracker.ui.theme.CrossFitOrange
import com.crossfit.tracker.ui.theme.CrossFitTextPrimary
import com.crossfit.tracker.ui.theme.CrossFitTextSecondary
import com.crossfit.tracker.ui.viewmodel.WodViewModel
import com.crossfit.tracker.util.formatTime
import java.text.SimpleDateFormat
import java.util.*

private val HistorySurface = Color(0xFF1C1208)
private val HistoryCardBorder = Color(0xFF3A2615)

@Composable
fun HistoryScreen(
    onAddWod: () -> Unit,
    wodViewModel: WodViewModel = viewModel()
) {
    val allWods by wodViewModel.allWods.collectAsState()

    val today = remember { Calendar.getInstance() }
    var selectedDayMillis by remember { mutableStateOf<Long?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    val weekDays = remember(today) { buildWeekDays(today) }

    val uniqueTags = remember(allWods) {
        allWods.flatMap { it.parseTags() }.distinct().sorted()
    }

    val filteredWods = remember(allWods, selectedDayMillis, selectedTag) {
        allWods
            .let { list ->
                if (selectedDayMillis == null) list
                else list.filter { wod -> isSameDay(wod.date, selectedDayMillis!!) }
            }
            .let { list ->
                if (selectedTag.isNullOrEmpty()) list
                else list.filter { wod -> wod.parseTags().contains(selectedTag) }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrossFitDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                HistoryTopBar()
            }
            item {
                WeeklyCalendarStrip(
                    weekDays = weekDays,
                    selectedDayMillis = selectedDayMillis,
                    today = today,
                    onDayClick = { dayMillis ->
                        selectedDayMillis = if (selectedDayMillis == dayMillis) null else dayMillis
                    }
                )
            }
            item {
                FilterChipRow(
                    tags = uniqueTags,
                    selectedTag = selectedTag,
                    onTagSelected = { tag ->
                        selectedTag = if (selectedTag == tag) null else tag
                    }
                )
            }
            if (filteredWods.isEmpty()) {
                item {
                    EmptyHistoryMessage()
                }
            } else {
                items(filteredWods, key = { it.id }) { wod ->
                    WodHistoryCard(
                        wod = wod,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddWod,
            containerColor = CrossFitOrange,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Workout",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun HistoryTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CrossFitDarkBg)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CalendarToday,
            contentDescription = null,
            tint = CrossFitOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "WOD History",
            color = CrossFitTextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = CrossFitTextSecondary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun WeeklyCalendarStrip(
    weekDays: List<CalendarDay>,
    selectedDayMillis: Long?,
    today: Calendar,
    onDayClick: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        weekDays.forEach { day ->
            val isToday = isSameDay(day.millis, today.timeInMillis)
            val isSelected = selectedDayMillis != null && isSameDay(day.millis, selectedDayMillis)

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isSelected -> CrossFitOrange
                            isToday -> CrossFitOrange.copy(alpha = 0.2f)
                            else -> Color.Transparent
                        }
                    )
                    .clickable { onDayClick(day.millis) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = day.dayName,
                    color = when {
                        isSelected -> Color.Black
                        isToday -> CrossFitOrange
                        else -> CrossFitTextSecondary
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = day.dayNumber,
                    color = when {
                        isSelected -> Color.Black
                        isToday -> CrossFitOrange
                        else -> CrossFitTextPrimary
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    HorizontalDivider(color = Color(0xFF2A1A08), thickness = 1.dp)
}

@Composable
private fun FilterChipRow(
    tags: List<String>,
    selectedTag: String?,
    onTagSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChipItem(
            label = "All Logs",
            selected = selectedTag == null,
            onClick = { onTagSelected("") }
        )
        tags.forEach { tag ->
            FilterChipItem(
                label = "#$tag",
                selected = selectedTag == tag,
                onClick = { onTagSelected(tag) }
            )
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) CrossFitOrange else Color(0xFF2E1E0E))
            .border(
                width = 1.dp,
                color = if (selected) CrossFitOrange else Color(0xFF3A2615),
                shape = RoundedCornerShape(50.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else CrossFitTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun WodHistoryCard(
    wod: WodEntry,
    modifier: Modifier = Modifier
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val dateLabel = remember(wod.date) { buildDateLabel(wod.date) }
    val wodType = WodType.entries.find { it.name == wod.wodType } ?: WodType.CUSTOM

    val resultText = when {
        wod.timeSeconds != null -> formatTime(wod.timeSeconds)
        wod.rounds != null -> "${wod.rounds}r + ${wod.reps ?: 0}"
        else -> null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = HistorySurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, HistoryCardBorder)
    ) {
        Column {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$dateLabel, ${timeFormat.format(Date(wod.date))}",
                    color = CrossFitTextSecondary,
                    fontSize = 12.sp
                )
                if (wod.isRx) {
                    RxBadge()
                } else {
                    ScaledBadge()
                }
            }

            HorizontalDivider(color = HistoryCardBorder, thickness = 1.dp)

            // Body
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (wod.description.isNotBlank()) {
                    Text(
                        text = wodType.displayName,
                        color = CrossFitTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = buildTagAnnotatedString(wod.description),
                        color = CrossFitTextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }

                if (wod.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "My Performance",
                        color = CrossFitTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = buildTagAnnotatedString(wod.notes),
                        color = CrossFitTextSecondary,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }
            }

            HorizontalDivider(color = HistoryCardBorder, thickness = 1.dp)

            // Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (resultText != null) {
                    Text(
                        text = "Result: ",
                        color = CrossFitTextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = resultText,
                        color = CrossFitOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = CrossFitTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = CrossFitTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun RxBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(CrossFitOrange),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "RX",
            color = Color.Black,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ScaledBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF444444)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SCALED",
            color = CrossFitTextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun EmptyHistoryMessage() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No workouts yet",
                color = CrossFitTextSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Log your first WOD to get started",
                color = CrossFitTextSecondary.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }
    }
}

private fun buildTagAnnotatedString(text: String) = buildAnnotatedString {
    val regex = Regex("#(\\w+)")
    var lastIndex = 0
    regex.findAll(text).forEach { match ->
        append(text.substring(lastIndex, match.range.first))
        withStyle(SpanStyle(color = CrossFitOrange, fontWeight = FontWeight.Bold)) {
            append(match.value)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < text.length) append(text.substring(lastIndex))
}

private fun WodEntry.parseTags(): List<String> =
    tags.split(",").map { it.trim() }.filter { it.isNotBlank() }

private fun isSameDay(millis1: Long, millis2: Long): Boolean {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis1
    val year = cal.get(Calendar.YEAR)
    val day = cal.get(Calendar.DAY_OF_YEAR)
    cal.timeInMillis = millis2
    return year == cal.get(Calendar.YEAR) && day == cal.get(Calendar.DAY_OF_YEAR)
}

private fun buildDateLabel(millis: Long): String {
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        isSameDay(millis, today.timeInMillis) -> "Today"
        isSameDay(millis, yesterday.timeInMillis) -> "Yesterday"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(millis))
    }
}

private data class CalendarDay(
    val dayName: String,
    val dayNumber: String,
    val millis: Long
)

private fun buildWeekDays(reference: Calendar): List<CalendarDay> {
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val cal = reference.clone() as Calendar
    cal.add(Calendar.DAY_OF_YEAR, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val mondayMillis = cal.timeInMillis

    return dayNames.mapIndexed { offset, name ->
        cal.timeInMillis = mondayMillis
        cal.add(Calendar.DAY_OF_YEAR, offset)
        CalendarDay(name, cal.get(Calendar.DAY_OF_MONTH).toString(), cal.timeInMillis)
    }
}

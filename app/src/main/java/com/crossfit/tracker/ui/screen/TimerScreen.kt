package com.crossfit.tracker.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crossfit.tracker.ui.viewmodel.TimerMode
import com.crossfit.tracker.ui.viewmodel.TimerState
import com.crossfit.tracker.ui.viewmodel.TimerViewModel
import com.crossfit.tracker.util.formatTime

@Composable
fun TimerScreen(timerViewModel: TimerViewModel = viewModel()) {
    val timerState by timerViewModel.timerState.collectAsState()
    val elapsedSeconds by timerViewModel.elapsedSeconds.collectAsState()
    val remainingSeconds by timerViewModel.remainingSeconds.collectAsState()
    val currentRound by timerViewModel.currentRound.collectAsState()
    val timerMode by timerViewModel.timerMode.collectAsState()
    val targetMinutes by timerViewModel.targetMinutes.collectAsState()
    val emomInterval by timerViewModel.emomInterval.collectAsState()
    val totalRounds by timerViewModel.totalRounds.collectAsState()

    when (timerState) {
        TimerState.RUNNING, TimerState.PAUSED -> TimerRunningScreen(
            state = TimerRunningState(
                timerState = timerState,
                timerMode = timerMode,
                elapsedSeconds = elapsedSeconds,
                remainingSeconds = remainingSeconds,
                currentRound = currentRound,
                totalRounds = totalRounds,
                targetMinutes = targetMinutes,
                emomInterval = emomInterval
            ),
            timerViewModel = timerViewModel
        )
        TimerState.FINISHED -> TimerFinishedScreen(
            timerMode = timerMode,
            elapsedSeconds = elapsedSeconds,
            timerViewModel = timerViewModel
        )
        TimerState.IDLE -> TimerIdleScreen(
            timerMode = timerMode,
            targetMinutes = targetMinutes,
            emomInterval = emomInterval,
            totalRounds = totalRounds,
            timerViewModel = timerViewModel
        )
    }
}

@Composable
private fun TimerIdleScreen(
    timerMode: TimerMode,
    targetMinutes: Int,
    emomInterval: Int,
    totalRounds: Int,
    timerViewModel: TimerViewModel
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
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
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "CrossFit Timer",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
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
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            CircularTimerDisplay(
                displaySeconds = 0,
                totalSeconds = targetMinutes * 60,
                timerState = TimerState.IDLE,
                modeName = timerMode.name.replace("_", " ")
            )

            TimerModeSegmentControl(
                selectedMode = timerMode,
                onModeSelected = { timerViewModel.setMode(it) }
            )

            DurationSettingsCard(
                timerMode = timerMode,
                targetMinutes = targetMinutes,
                emomInterval = emomInterval,
                totalRounds = totalRounds,
                onTargetMinutesChange = { timerViewModel.setTargetMinutes(it) },
                onEmomIntervalChange = { timerViewModel.setEmomInterval(it) },
                onTotalRoundsChange = { timerViewModel.setTotalRounds(it) }
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { timerViewModel.reset() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RESET",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = { timerViewModel.start() },
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "START",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class TimerRunningState(
    val timerState: TimerState,
    val timerMode: TimerMode,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val currentRound: Int,
    val totalRounds: Int,
    val targetMinutes: Int,
    val emomInterval: Int
)

@Composable
private fun TimerRunningScreen(
    state: TimerRunningState,
    timerViewModel: TimerViewModel
) {
    val displaySeconds = when (state.timerMode) {
        TimerMode.FOR_TIME -> state.elapsedSeconds
        TimerMode.AMRAP, TimerMode.COUNTDOWN, TimerMode.EMOM -> state.remainingSeconds
    }
    val totalProgressSeconds = when (state.timerMode) {
        TimerMode.FOR_TIME, TimerMode.AMRAP, TimerMode.COUNTDOWN -> (state.targetMinutes * 60).coerceAtLeast(1)
        TimerMode.EMOM -> state.emomInterval.coerceAtLeast(1)
    }
    val progressFraction = when (state.timerMode) {
        TimerMode.FOR_TIME -> (state.elapsedSeconds.toFloat() / totalProgressSeconds).coerceIn(0f, 1f)
        else -> (1f - (state.remainingSeconds.toFloat() / totalProgressSeconds)).coerceIn(0f, 1f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        TimerTopLabel(
            timerMode = state.timerMode,
            targetMinutes = state.targetMinutes,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 24.dp, end = 20.dp)
        )
        TimerPauseChip(
            timerState = state.timerState,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp)
        )
        TimerMainRow(
            state = state,
            timerViewModel = timerViewModel,
            displaySeconds = displaySeconds,
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp)
        )
        TimerBottomSection(
            timerState = state.timerState,
            timerViewModel = timerViewModel,
            progressFraction = progressFraction,
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
        )
    }
}

private fun buildTimerTopLabel(timerMode: TimerMode, targetMinutes: Int): String = buildString {
    append(timerMode.name.replace("_", " "))
    if (timerMode == TimerMode.AMRAP || timerMode == TimerMode.EMOM) {
        append(" $targetMinutes")
    }
    append(" · WOD")
}

@Composable
private fun TimerTopLabel(timerMode: TimerMode, targetMinutes: Int, modifier: Modifier = Modifier) {
    Text(
        text = buildTimerTopLabel(timerMode, targetMinutes),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun TimerPauseChip(timerState: TimerState, modifier: Modifier = Modifier) {
    if (timerState == TimerState.PAUSED) {
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp),
            modifier = modifier
        ) {
            Text(
                text = "PAUSED",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TimerMainRow(
    state: TimerRunningState,
    timerViewModel: TimerViewModel,
    displaySeconds: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (state.timerMode == TimerMode.EMOM) {
            EmomRoundSection(
                currentRound = state.currentRound,
                totalRounds = state.totalRounds,
                modifier = Modifier.weight(1f)
            )
        }
        val timeColModifier = if (state.timerMode == TimerMode.EMOM) Modifier.weight(1f) else Modifier.fillMaxWidth()
        TimerTimeColumn(state = state, timerViewModel = timerViewModel, displaySeconds = displaySeconds, modifier = timeColModifier)
    }
}

@Composable
private fun EmomRoundSection(currentRound: Int, totalRounds: Int, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = "RND",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 2.sp
        )
        Text(
            text = currentRound.toString(),
            fontSize = 80.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = FontFamily.Monospace,
            lineHeight = 80.sp
        )
        Text(
            text = "OF $totalRounds",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(120.dp)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    )
    Spacer(modifier = Modifier.width(24.dp))
}

@Composable
private fun TimerTimeColumn(
    state: TimerRunningState,
    timerViewModel: TimerViewModel,
    displaySeconds: Int,
    modifier: Modifier = Modifier
) {
    val isCountingDown = state.timerMode == TimerMode.AMRAP ||
            state.timerMode == TimerMode.COUNTDOWN ||
            state.timerMode == TimerMode.EMOM
    val timeColor = when {
        state.timerState == TimerState.PAUSED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        isCountingDown && state.remainingSeconds <= 10 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = formatTime(displaySeconds),
            fontSize = 64.sp,
            fontWeight = FontWeight.Black,
            color = timeColor,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            lineHeight = 64.sp
        )
        if (state.timerMode == TimerMode.FOR_TIME) {
            Text(
                text = "ELAPSED",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun TimerBottomSection(
    timerState: TimerState,
    timerViewModel: TimerViewModel,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        TimerControlRow(timerState = timerState, timerViewModel = timerViewModel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color(0xFF1A1A1A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun TimerControlRow(timerState: TimerState, timerViewModel: TimerViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = {
                if (timerState == TimerState.RUNNING) timerViewModel.pause()
                else timerViewModel.resume()
            },
            modifier = Modifier.weight(1f).height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = if (timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (timerState == TimerState.RUNNING) "PAUSE" else "RESUME",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black
            )
        }
        Button(
            onClick = { timerViewModel.reset() },
            modifier = Modifier.weight(1f).height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1A1A1A),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "STOP", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun TimerFinishedScreen(
    timerMode: TimerMode,
    elapsedSeconds: Int,
    timerViewModel: TimerViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "TIME'S UP!",
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = (-1).sp
            )
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = timerMode.name.replace("_", " "),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatTime(elapsedSeconds),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Button(
                onClick = { timerViewModel.reset() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "NEW SESSION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun CircularTimerDisplay(
    displaySeconds: Int,
    totalSeconds: Int,
    timerState: TimerState,
    modeName: String
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryDim = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val fraction = if (totalSeconds > 0) (displaySeconds.toFloat() / totalSeconds).coerceIn(0f, 1f) else 0f
    val sweepAngle = 360f * fraction

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Background track
            drawArc(
                color = primaryDim,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Progress arc
            if (sweepAngle > 0f) {
                drawArc(
                    color = primary,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (timerState == TimerState.IDLE) "00:00" else "%d:%02d".format(displaySeconds / 60, displaySeconds % 60),
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (timerState == TimerState.IDLE) "READY" else modeName.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun TimerModeSegmentControl(
    selectedMode: TimerMode,
    onModeSelected: (TimerMode) -> Unit
) {
    val modes = listOf(
        TimerMode.FOR_TIME to "FOR TIME",
        TimerMode.AMRAP to "AMRAP",
        TimerMode.EMOM to "EMOM",
        TimerMode.COUNTDOWN to "CNTDWN"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            modes.forEach { (mode, label) ->
                val selected = selectedMode == mode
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
                        onClick = { onModeSelected(mode) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = label,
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

@Composable
private fun DurationSettingsCard(
    timerMode: TimerMode,
    targetMinutes: Int,
    emomInterval: Int,
    totalRounds: Int,
    onTargetMinutesChange: (Int) -> Unit,
    onEmomIntervalChange: (Int) -> Unit,
    onTotalRoundsChange: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
    ) {
        when (timerMode) {
            TimerMode.AMRAP, TimerMode.COUNTDOWN -> AmrapCountdownDurationSettings(
                targetMinutes = targetMinutes,
                onTargetMinutesChange = onTargetMinutesChange
            )
            TimerMode.EMOM -> EmomDurationSettings(
                emomInterval = emomInterval,
                totalRounds = totalRounds,
                onEmomIntervalChange = onEmomIntervalChange,
                onTotalRoundsChange = onTotalRoundsChange
            )
            TimerMode.FOR_TIME -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Timer runs until you stop it",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AmrapCountdownDurationSettings(
    targetMinutes: Int,
    onTargetMinutesChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DURATION",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            StepperControl(
                label = "$targetMinutes min",
                onDecrement = { if (targetMinutes > 1) onTargetMinutesChange(targetMinutes - 1) },
                onIncrement = { if (targetMinutes < 60) onTargetMinutesChange(targetMinutes + 1) }
            )
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(1.dp)
                .height(48.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        )
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "COUNTDOWN",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "10s",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun EmomDurationSettings(
    emomInterval: Int,
    totalRounds: Int,
    onEmomIntervalChange: (Int) -> Unit,
    onTotalRoundsChange: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EmomIntervalStepper(emomInterval = emomInterval, onEmomIntervalChange = onEmomIntervalChange)
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            )
            EmomRoundsStepper(totalRounds = totalRounds, onTotalRoundsChange = onTotalRoundsChange)
        }
    }
}

@Composable
private fun EmomIntervalStepper(emomInterval: Int, onEmomIntervalChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "INTERVAL",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        StepperControl(
            label = "${emomInterval}s",
            onDecrement = { if (emomInterval > 30) onEmomIntervalChange(emomInterval - 30) },
            onIncrement = { if (emomInterval < 300) onEmomIntervalChange(emomInterval + 30) }
        )
    }
}

@Composable
private fun EmomRoundsStepper(totalRounds: Int, onTotalRoundsChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "ROUNDS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        StepperControl(
            label = "$totalRounds",
            onDecrement = { if (totalRounds > 1) onTotalRoundsChange(totalRounds - 1) },
            onIncrement = { if (totalRounds < 30) onTotalRoundsChange(totalRounds + 1) }
        )
    }
}

@Composable
private fun StepperControl(
    label: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalIconButton(
            onClick = onDecrement,
            modifier = Modifier.size(32.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.widthIn(min = 56.dp),
            textAlign = TextAlign.Center
        )
        FilledTonalIconButton(
            onClick = onIncrement,
            modifier = Modifier.size(32.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

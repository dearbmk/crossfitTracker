package com.crossfit.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class TimerMode { FOR_TIME, AMRAP, EMOM, COUNTDOWN }
enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }

class TimerViewModel : ViewModel() {

    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds

    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds

    private val _currentRound = MutableStateFlow(1)
    val currentRound: StateFlow<Int> = _currentRound

    private val _timerMode = MutableStateFlow(TimerMode.FOR_TIME)
    val timerMode: StateFlow<TimerMode> = _timerMode

    // Config
    private val _targetMinutes = MutableStateFlow(20)
    val targetMinutes: StateFlow<Int> = _targetMinutes

    private val _emomInterval = MutableStateFlow(60)
    val emomInterval: StateFlow<Int> = _emomInterval

    private val _totalRounds = MutableStateFlow(5)
    val totalRounds: StateFlow<Int> = _totalRounds

    private var timerJob: Job? = null
    private var configSeconds: Int = 0

    fun setMode(mode: TimerMode) {
        if (_timerState.value == TimerState.IDLE) {
            _timerMode.value = mode
        }
    }

    fun setTargetMinutes(minutes: Int) {
        _targetMinutes.value = minutes
    }

    fun setEmomInterval(seconds: Int) {
        _emomInterval.value = seconds
    }

    fun setTotalRounds(rounds: Int) {
        _totalRounds.value = rounds
    }

    fun start() {
        if (_timerState.value == TimerState.RUNNING) return

        when (_timerMode.value) {
            TimerMode.FOR_TIME -> startCountUp()
            TimerMode.AMRAP -> startAmrap()
            TimerMode.EMOM -> startEmom()
            TimerMode.COUNTDOWN -> startCountdown(_targetMinutes.value * 60)
        }
    }

    private fun startCountUp() {
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING) {
                delay(1000)
                _elapsedSeconds.value++
            }
        }
    }

    private fun startAmrap() {
        configSeconds = _targetMinutes.value * 60
        _remainingSeconds.value = configSeconds
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING && _remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value--
                _elapsedSeconds.value++
            }
            if (_remainingSeconds.value == 0) {
                _timerState.value = TimerState.FINISHED
            }
        }
    }

    private fun startEmom() {
        val interval = _emomInterval.value
        _remainingSeconds.value = interval
        _currentRound.value = 1
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING &&
                _currentRound.value <= _totalRounds.value) {
                delay(1000)
                _elapsedSeconds.value++
                _remainingSeconds.value--
                if (_remainingSeconds.value <= 0) {
                    _currentRound.value++
                    if (_currentRound.value <= _totalRounds.value) {
                        _remainingSeconds.value = interval
                    } else {
                        _timerState.value = TimerState.FINISHED
                    }
                }
            }
        }
    }

    private fun startCountdown(seconds: Int) {
        _remainingSeconds.value = seconds
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING && _remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value--
                _elapsedSeconds.value++
            }
            if (_remainingSeconds.value == 0) {
                _timerState.value = TimerState.FINISHED
            }
        }
    }

    fun pause() {
        if (_timerState.value == TimerState.RUNNING) {
            timerJob?.cancel()
            _timerState.value = TimerState.PAUSED
        }
    }

    fun resume() {
        if (_timerState.value != TimerState.PAUSED) return
        when (_timerMode.value) {
            TimerMode.FOR_TIME -> startCountUp()
            TimerMode.AMRAP, TimerMode.COUNTDOWN -> resumeAmrapCountdown()
            TimerMode.EMOM -> resumeEmom()
        }
    }

    private fun resumeAmrapCountdown() {
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING && _remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value--
                _elapsedSeconds.value++
            }
            if (_remainingSeconds.value == 0) _timerState.value = TimerState.FINISHED
        }
    }

    private fun resumeEmom() {
        val interval = _emomInterval.value
        _timerState.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING &&
                _currentRound.value <= _totalRounds.value) {
                delay(1000)
                _elapsedSeconds.value++
                _remainingSeconds.value--
                if (_remainingSeconds.value <= 0) {
                    _currentRound.value++
                    if (_currentRound.value <= _totalRounds.value) {
                        _remainingSeconds.value = interval
                    } else {
                        _timerState.value = TimerState.FINISHED
                    }
                }
            }
        }
    }

    fun reset() {
        timerJob?.cancel()
        _timerState.value = TimerState.IDLE
        _elapsedSeconds.value = 0
        _remainingSeconds.value = 0
        _currentRound.value = 1
    }

    fun formatTime(totalSeconds: Int): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s)
        else "%d:%02d".format(m, s)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}

package com.sregfenterprises.corruptchairman.calendar

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

class GameCalendarManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("game_calendar", Context.MODE_PRIVATE)
    private val KEY_WEEK = "current_week"
    private val KEY_DATE = "current_date" // ISO-8601 string (e.g., "2025-09-06")

    // Reactive state for Compose
    private val _currentWeek: MutableStateFlow<Int>
    val currentWeek: StateFlow<Int> get() = _currentWeek

    private val _currentDate: MutableStateFlow<LocalDate>
    val currentDate: StateFlow<LocalDate> get() = _currentDate

    init {
        // Load saved values from SharedPreferences or use defaults
        val savedWeek = prefs.getInt(KEY_WEEK, 1)
        val savedDateString = prefs.getString(KEY_DATE, null)
        val savedDate = savedDateString?.let { LocalDate.parse(it) } ?: LocalDate.of(2025, 9, 6)

        _currentWeek = MutableStateFlow(savedWeek)
        _currentDate = MutableStateFlow(savedDate)
    }

    /** Initialize season if none exists or force a new season */
    fun initialize(seasonStartDate: LocalDate = LocalDate.of(2025, 9, 6)) {
        if (!prefs.contains(KEY_WEEK) || !prefs.contains(KEY_DATE)) {
            _currentWeek.value = 1
            _currentDate.value = seasonStartDate
            saveToPrefs()
        }
    }

    fun getCurrentWeek(): Int = _currentWeek.value
    fun getCurrentDate(): LocalDate = _currentDate.value

    /** Advance week by 1, update date, update reactive state, persist */
    fun advanceWeek() {
        _currentWeek.value += 1
        _currentDate.value = _currentDate.value.plusWeeks(1)
        saveToPrefs()
    }

    /** Reset season to a given start date */
    fun resetSeason(startDate: LocalDate = LocalDate.of(2025, 9, 6)) {
        _currentWeek.value = 1
        _currentDate.value = startDate
        saveToPrefs()
    }

    /** Persist current state to SharedPreferences */
    private fun saveToPrefs() {
        prefs.edit()
            .putInt(KEY_WEEK, _currentWeek.value)
            .putString(KEY_DATE, _currentDate.value.toString())
            .apply()
    }
}

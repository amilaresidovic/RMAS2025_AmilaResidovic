package com.example.zavrsniprojekat.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import java.util.*

class PeriodViewModel : ViewModel() {
    private val startDay = 1
    private val endDay = 10

    val isInPeriod = mutableStateOf(false)
    val currentDate = mutableStateOf("")
    val deadline = mutableStateOf("")

    init {
        checkPeriod()
    }

    fun checkPeriod() {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        val currentMonth = calendar.get(Calendar.MONTH) + 1
        val currentYear = calendar.get(Calendar.YEAR)

        currentDate.value = String.format("%02d.%02d.%d", currentDay, currentMonth, currentYear)
        deadline.value = String.format("%02d.%02d.%d", endDay, currentMonth, currentYear)

        isInPeriod.value = currentDay in startDay..endDay
    }

    fun getPeriodRange(): String {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH) + 1
        return String.format("%02d.%02d-%02d.%02d", startDay, currentMonth, endDay, currentMonth)
    }
}
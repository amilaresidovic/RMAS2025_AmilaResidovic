package com.example.zavrsniprojekat.models

data class Reading(
    val id: String = "",
    val date: String = "",
    val reading: String = "",
    val timestamp: Long = 0L,
    val oldReading: String = "",
    val oldDate: String = ""
)
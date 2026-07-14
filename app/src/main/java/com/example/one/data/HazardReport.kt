package com.example.one.data

data class HazardReport(
    val id: Int? = null,
    val location: String,
    val date: String,
    val time: String,
    val reporterName: String,
    val hazardType: String,
    val latitude: Double,
    val longitude: Double,
    val deviceInfo: String,
    val description: String
)

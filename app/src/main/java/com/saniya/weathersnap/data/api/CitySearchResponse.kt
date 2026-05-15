package com.saniya.weathersnap.data.api

data class CitySearchResponse(
    val results: List<CityResult>?
)

data class CityResult(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)
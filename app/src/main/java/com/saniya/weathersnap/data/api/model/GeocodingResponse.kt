package com.saniya.weathersnap.data.api.model

data class GeocodingResponse(
    val results: List<CityDto>?
)

data class CityDto(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
)

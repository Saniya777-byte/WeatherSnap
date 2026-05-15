package com.saniya.weathersnap.data.repository

import com.saniya.weathersnap.data.api.GeocodingApiService
import com.saniya.weathersnap.data.api.WeatherApiService
import com.saniya.weathersnap.data.api.model.CityDto
import com.saniya.weathersnap.data.api.model.WeatherResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val geocodingApi: GeocodingApiService,
    private val weatherApi: WeatherApiService
) {
    private val cityCache = mutableMapOf<String, List<CityDto>>()

    suspend fun searchCities(name: String): Result<List<CityDto>> = try {
        if (cityCache.containsKey(name)) {
            Result.success(cityCache[name]!!)
        } else {
            val response = geocodingApi.searchCity(name)
            val results = response.results ?: emptyList()
            cityCache[name] = results
            Result.success(results)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getWeather(lat: Double, lon: Double): Result<WeatherResponse> = try {
        val response = weatherApi.getForecast(lat, lon)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

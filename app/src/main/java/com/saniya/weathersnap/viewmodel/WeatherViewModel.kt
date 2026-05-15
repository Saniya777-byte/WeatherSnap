package com.saniya.weathersnap.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saniya.weathersnap.data.api.model.CityDto
import com.saniya.weathersnap.data.api.model.WeatherSnapshot
import com.saniya.weathersnap.data.repository.WeatherRepository
import com.saniya.weathersnap.utils.WeatherUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WeatherState {
    object Empty : WeatherState()
    object Loading : WeatherState()
    data class Success(val snapshot: WeatherSnapshot) : WeatherState()
    data class Error(val message: String) : WeatherState()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _suggestions = MutableStateFlow<List<CityDto>>(emptyList())
    val suggestions = _suggestions.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Empty)
    val weatherState = _weatherState.asStateFlow()

    private var isSelectingCity = false

    init {
        _searchQuery
            .debounce(500)
            .distinctUntilChanged()
            .filter { it.length > 2 && !isSelectingCity }
            .onEach { query ->
                val result = repository.searchCities(query)
                result.onSuccess {
                    _suggestions.value = it
                }.onFailure {
                    _suggestions.value = emptyList()
                }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        isSelectingCity = false
        _searchQuery.value = query
        if (query.length <= 2) {
            _suggestions.value = emptyList()
        }
    }

    fun selectCity(city: CityDto) {
        isSelectingCity = true
        _suggestions.value = emptyList()
        _searchQuery.value = city.name
        fetchWeather(city)
    }

    private fun fetchWeather(city: CityDto) {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            val result = repository.getWeather(city.latitude, city.longitude)
            result.onSuccess { response ->
                val snapshot = WeatherSnapshot(
                    cityName = city.name,
                    temperature = response.current.temperature,
                    condition = WeatherUtils.getWeatherCondition(response.current.weatherCode),
                    humidity = response.current.humidity,
                    windSpeed = response.current.windSpeed,
                    pressure = response.current.pressure
                )
                _weatherState.value = WeatherState.Success(snapshot)
            }.onFailure {
                _weatherState.value = WeatherState.Error(it.message ?: "Unknown error")
            }
        }
    }
}

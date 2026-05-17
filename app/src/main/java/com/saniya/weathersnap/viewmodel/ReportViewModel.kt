package com.saniya.weathersnap.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saniya.weathersnap.data.api.model.WeatherSnapshot
import com.saniya.weathersnap.data.local.entity.ReportEntity
import com.saniya.weathersnap.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: ReportRepository,
    private val savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val weatherSnapshot = savedStateHandle.getStateFlow<WeatherSnapshot?>("weather", null)
    val notes = savedStateHandle.getStateFlow("notes", "")
    val imagePath = savedStateHandle.getStateFlow<String?>("imagePath", null)
    val originalSize = savedStateHandle.getStateFlow("originalSize", 0L)
    val compressedSize = savedStateHandle.getStateFlow("compressedSize", 0L)

    private val _isSaving = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    fun setWeather(snapshot: WeatherSnapshot) {
        savedStateHandle["weather"] = snapshot
    }

    fun updateNotes(newNotes: String) {
        savedStateHandle["notes"] = newNotes
    }

    fun setImage(path: String, origSize: Long, compSize: Long) {
        imagePath.value?.let { oldPath ->
            val oldFile = File(oldPath)
            if (oldFile.exists() && oldPath.contains(context.cacheDir.path)) {
                oldFile.delete()
            }
        }
        savedStateHandle["imagePath"] = path
        savedStateHandle["originalSize"] = origSize
        savedStateHandle["compressedSize"] = compSize
    }

    fun saveReport(onSuccess: () -> Unit) {
        if (_isSaving.value) return
        val snapshot = weatherSnapshot.value ?: return
        val tempPath = imagePath.value ?: return
        
        viewModelScope.launch {
            _isSaving.value = true
            val permanentPath = withContext(Dispatchers.IO) {
                val tempFile = File(tempPath)
                val permFile = File(context.filesDir, "report_${System.currentTimeMillis()}.jpg")
                if (tempFile.exists()) {
                    tempFile.copyTo(permFile, overwrite = true)
                    tempFile.delete() // Clean up cache
                    permFile.absolutePath
                } else {
                    tempPath
                }
            }

            val entity = ReportEntity(
                cityName = snapshot.cityName,
                temperature = snapshot.temperature,
                condition = snapshot.condition,
                humidity = snapshot.humidity,
                windSpeed = snapshot.windSpeed,
                pressure = snapshot.pressure,
                imagePath = permanentPath,
                notes = notes.value,
                originalSize = originalSize.value,
                compressedSize = compressedSize.value
            )
            repository.saveReport(entity)
            
            // Clear draft
            savedStateHandle["imagePath"] = null
            savedStateHandle["notes"] = ""
            
            onSuccess()
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Cleanup unsaved temp image
        imagePath.value?.let { path ->
            val file = File(path)
            if (file.exists() && path.contains(context.cacheDir.path)) {
                file.delete()
            }
        }
    }
}

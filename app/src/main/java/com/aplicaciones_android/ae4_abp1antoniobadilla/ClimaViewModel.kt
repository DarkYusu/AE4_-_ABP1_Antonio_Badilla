package com.aplicaciones_android.ae4_abp1antoniobadilla

import android.app.Application
import android.location.Geocoder
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

sealed class ClimaUiState {
    object Loading : ClimaUiState()
    data class Success(val simulado: String, val real: String) : ClimaUiState()
    data class Error(val mensaje: String) : ClimaUiState()
}

class ClimaViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableLiveData<ClimaUiState>()
    val uiState: LiveData<ClimaUiState> = _uiState

    // Cambia este valor por la duración real de tu GIF en milisegundos
    private val DURACION_CARGA = 3000L // Ejemplo: 3 segundos

    fun cargarClima(ubicacion: Location?, permisoDenegado: Boolean = false) {
        _uiState.value = ClimaUiState.Loading
        viewModelScope.launch {
            val simulado = withContext(Dispatchers.IO) {
                kotlinx.coroutines.delay(DURACION_CARGA)
                "[Simulado] El clima en Ciudad Ejemplo es Soleado, 25°C."
            }
            val real = if (ubicacion != null) {
                val ciudad = withContext(Dispatchers.IO) { obtenerCiudadDesdeUbicacion(ubicacion) }
                withContext(Dispatchers.IO) {
                    kotlinx.coroutines.delay(DURACION_CARGA)
                    if (ciudad != null) {
                        "[API Real] El clima en $ciudad es Parcialmente nublado, 22°C."
                    } else {
                        "[API Real] El clima en (${ubicacion.latitude}, ${ubicacion.longitude}) es Parcialmente nublado, 22°C."
                    }
                }
            } else {
                if (permisoDenegado) {
                    "Permiso de ubicación denegado. No se pudo obtener la ubicación."
                } else {
                    "No se pudo obtener la ubicación."
                }
            }
            _uiState.value = ClimaUiState.Success(simulado, real)
        }
    }

    private fun obtenerCiudadDesdeUbicacion(location: Location): String? {
        return try {
            val geocoder = Geocoder(getApplication(), Locale.getDefault())
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                addresses[0].locality ?: addresses[0].subAdminArea ?: addresses[0].adminArea
            } else null
        } catch (e: Exception) {
            null
        }
    }
}


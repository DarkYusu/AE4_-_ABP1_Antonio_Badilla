package com.aplicaciones_android.ae4_abp1antoniobadilla

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import kotlinx.coroutines.*
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Observer

class MainActivity : AppCompatActivity() {
    private lateinit var imageViewRickRoll: ImageView
    private lateinit var textViewSimulado: TextView
    private lateinit var textViewReal: TextView
    private lateinit var textViewCargando: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val activityJob = Job()
    private val activityScope = CoroutineScope(Dispatchers.Main + activityJob)
    private val REQUEST_LOCATION_PERMISSION = 100
    private var reintentarClimaReal = false

    // Cambia este valor por la duración real de tu GIF en milisegundos
    private val DURACION_CARGA = 3000L // Ejemplo: 3 segundos

    // Reemplaza el uso de 'by viewModels()' por ViewModelProvider para compatibilidad universal
    private lateinit var climaViewModel: ClimaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        imageViewRickRoll = findViewById(R.id.imageViewRickRoll)
        textViewSimulado = findViewById(R.id.textViewSimulado)
        textViewReal = findViewById(R.id.textViewReal)
        textViewCargando = findViewById(R.id.textViewCargando)
        progressBar = findViewById(R.id.progressBar)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        climaViewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application)).get(ClimaViewModel::class.java)
        climaViewModel.uiState.observe(this, Observer { state ->
            when (state) {
                is ClimaUiState.Loading -> mostrarCarga(true)
                is ClimaUiState.Success -> {
                    mostrarCarga(false)
                    textViewSimulado.text = state.simulado
                    textViewReal.text = state.real
                }
                is ClimaUiState.Error -> {
                    mostrarCarga(false)
                    textViewSimulado.text = ""
                    textViewReal.text = state.mensaje
                }
            }
        })

        solicitarPermisoYObtenerUbicacion()
    }

    private fun solicitarPermisoYObtenerUbicacion() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_LOCATION_PERMISSION)
        } else {
            obtenerUbicacionYActualizarVM()
        }
    }

    private fun obtenerUbicacionYActualizarVM() {
        CoroutineScope(Dispatchers.Main).launch {
            val ubicacion = withContext(Dispatchers.IO) { obtenerUbicacionActual() }
            climaViewModel.cargarClima(ubicacion)
        }
    }

    private fun mostrarCarga(mostrar: Boolean) {
        if (mostrar) {
            textViewCargando.visibility = android.view.View.VISIBLE
            textViewSimulado.visibility = android.view.View.GONE
            textViewReal.visibility = android.view.View.GONE
            progressBar.visibility = android.view.View.VISIBLE
            // Mostrar GIF animado durante la carga
            Glide.with(this)
                .asGif()
                .load(R.drawable.rickroll)
                .into(imageViewRickRoll)
        } else {
            textViewCargando.visibility = android.view.View.GONE
            textViewSimulado.visibility = android.view.View.VISIBLE
            textViewReal.visibility = android.view.View.VISIBLE
            progressBar.visibility = android.view.View.GONE
            // Al terminar la carga, mostrar solo el primer frame del GIF (imagen estática)
            Glide.with(this)
                .load(R.drawable.rickroll)
                .frame(0)
                .into(imageViewRickRoll)
        }
    }


    private suspend fun obtenerUbicacionActual(): Location? {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Solicitar permisos si no están concedidos
            reintentarClimaReal = true
            withContext(Dispatchers.Main) {
                ActivityCompat.requestPermissions(this@MainActivity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_LOCATION_PERMISSION)
            }
            return null
        }
        // Intentar obtener la última ubicación conocida
        val lastLocation = suspendCancellableCoroutine<Location?> { cont ->
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                cont.resume(location)
            }.addOnFailureListener {
                cont.resume(null)
            }
        }
        if (lastLocation != null) return lastLocation
        // Si no hay ubicación reciente, solicitar una actualización activa
        return suspendCancellableCoroutine { cont ->
            val locationRequest = LocationRequest.Builder(1000L).setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY).setMaxUpdates(1).build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    fusedLocationClient.removeLocationUpdates(this)
                    cont.resume(result.lastLocation)
                }
            }
            fusedLocationClient.requestLocationUpdates(locationRequest, callback, mainLooper)
            cont.invokeOnCancellation { fusedLocationClient.removeLocationUpdates(callback) }
        }
    }

    private fun obtenerCiudadDesdeUbicacion(location: Location): String? {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                addresses[0].locality ?: addresses[0].subAdminArea ?: addresses[0].adminArea
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUbicacionYActualizarVM()
            } else {
                climaViewModel.cargarClima(null, permisoDenegado = true)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        activityJob.cancel() // Cancelar todas las coroutines asociadas a la actividad
    }
}
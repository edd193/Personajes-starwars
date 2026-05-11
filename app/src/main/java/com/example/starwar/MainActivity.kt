package com.example.starwar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// ======================================
// MODELO
// ======================================

data class Personaje(
    val name: String,
    val image: String
)

// ======================================
// API
// ======================================

interface ApiService {

    @GET("all.json")
    suspend fun obtenerPersonajes():
            List<Personaje>
}

// ======================================
// RETROFIT
// ======================================

object RetrofitClient {

    val api: ApiService by lazy {

        Retrofit.Builder()
            .baseUrl(
                "https://akabab.github.io/starwars-api/api/"
            )
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}

// ======================================
// REPOSITORY
// ======================================

class Repository {

    suspend fun obtenerPersonajes():
            List<Personaje> {

        return RetrofitClient
            .api
            .obtenerPersonajes()
    }
}

// ======================================
// ESTADOS UI
// ======================================

sealed class UiState {

    object Loading : UiState()

    data class Success(
        val personajes: List<Personaje>
    ) : UiState()

    data class Error(
        val mensaje: String
    ) : UiState()
}

// ======================================
// VIEWMODEL
// ======================================

class MainViewModel : ViewModel() {

    private val repository = Repository()

    var uiState by mutableStateOf<UiState>(
        UiState.Loading
    )
        private set

    init {
        cargarDatos()
    }

    private fun cargarDatos() {

        viewModelScope.launch {

            try {

                val personajes =
                    repository.obtenerPersonajes()

                uiState =
                    UiState.Success(personajes)

            } catch (e: Exception) {

                uiState =
                    UiState.Error(
                        "Error al cargar personajes"
                    )
            }
        }
    }
}

// ======================================
// MAIN ACTIVITY
// ======================================

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                val viewModel = remember {
                    MainViewModel()
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    when (val state =
                        viewModel.uiState) {

                        is UiState.Loading -> {
                            PantallaCarga()
                        }

                        is UiState.Error -> {
                            PantallaError(
                                state.mensaje
                            )
                        }

                        is UiState.Success -> {
                            ListaPersonajes(
                                state.personajes
                            )
                        }
                    }
                }
            }
        }
    }
}

// ======================================
// CARGANDO
// ======================================

@Composable
fun PantallaCarga() {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator()
    }
}

// ======================================
// ERROR
// ======================================

@Composable
fun PantallaError(
    mensaje: String
) {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Text(text = mensaje)
    }
}

// ======================================
// LISTA PERSONAJES
// ======================================

@Composable
fun ListaPersonajes(
    personajes: List<Personaje>
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {

        items(personajes) { personaje ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    // IMAGEN REAL
                    AsyncImage(
                        model = personaje.image,
                        contentDescription = null,
                        modifier =
                            Modifier.size(100.dp),
                        contentScale =
                            ContentScale.Crop
                    )

                    Spacer(
                        modifier =
                            Modifier.width(16.dp)
                    )

                    Text(
                        text = personaje.name,
                        style = MaterialTheme
                            .typography
                            .titleMedium
                    )
                }
            }
        }
    }
}
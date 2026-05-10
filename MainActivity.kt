package com.example.starwarsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

data class Character(
    val name: String
)

data class CharacterResponse(
    val results: List<Character>
)

interface StarWarsApi {

    @GET("people/")
    suspend fun getCharacters(): CharacterResponse
}

object RetrofitInstance {

    val api: StarWarsApi by lazy {

        Retrofit.Builder()
            .baseUrl("https://swapi.py4e.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApi::class.java)
    }
}

class CharacterRepository {

    suspend fun getCharacters(): List<Character> {
        return RetrofitInstance.api.getCharacters().results
    }
}

sealed class UiState {

    object Loading : UiState()

    data class Success(
        val characters: List<Character>
    ) : UiState()

    data class Error(
        val message: String
    ) : UiState()
}

class CharacterViewModel : ViewModel() {

    private val repository = CharacterRepository()

    var uiState by mutableStateOf<UiState>(UiState.Loading)
        private set

    init {
        fetchCharacters()
    }

    private fun fetchCharacters() {

        viewModelScope.launch {

            uiState = UiState.Loading

            try {

                val characters = repository.getCharacters()

                uiState = UiState.Success(characters)

            } catch (e: Exception) {

                uiState = UiState.Error(
                    "Error al cargar personajes"
                )
            }
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                val viewModel = remember {
                    CharacterViewModel()
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    CharacterScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun CharacterScreen(
    viewModel: CharacterViewModel
) {

    when (val state = viewModel.uiState) {

        is UiState.Loading -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }
        }

        is UiState.Success -> {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                items(state.characters) { character ->

                    CharacterItem(character)
                }
            }
        }

        is UiState.Error -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Text(text = state.message)
            }
        }
    }
}

@Composable
fun CharacterItem(
    character: Character
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = "https://picsum.photos/200",
                contentDescription = "Imagen",
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Text(
                text = character.name,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
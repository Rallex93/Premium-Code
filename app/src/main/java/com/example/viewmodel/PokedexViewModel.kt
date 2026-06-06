package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Pokemon
import com.example.model.PokemonType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokedexViewModel : ViewModel() {

    private val _allPokemon = MutableStateFlow<List<Pokemon>>(emptyList())
    
    private val _uiState = MutableStateFlow(PokedexUiState())
    val uiState: StateFlow<PokedexUiState> = _uiState.asStateFlow()

    init {
        loadPokedexData()
    }

    private fun loadPokedexData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Simulate network/database loading
            delay(1200)
            
            val mockData = listOf(
                Pokemon(1, "Bulbasaur", PokemonType.GRASS, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png"),
                Pokemon(4, "Charmander", PokemonType.FIRE, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/4.png"),
                Pokemon(7, "Squirtle", PokemonType.WATER, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/7.png"),
                Pokemon(25, "Pikachu", PokemonType.ELEC, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png"),
                Pokemon(133, "Eevee", PokemonType.NORMAL, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/133.png"),
                Pokemon(143, "Snorlax", PokemonType.NORMAL, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/143.png"),
                Pokemon(150, "Mewtwo", PokemonType.NORMAL, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/150.png"),
                Pokemon(151, "Mew", PokemonType.NORMAL, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/151.png")
            )
            
            _allPokemon.value = mockData
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    displayedPokemon = mockData
                ) 
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        filterPokemon()
    }

    fun updateTypeFilter(type: PokemonType?) {
        _uiState.update { it.copy(selectedType = type) }
        filterPokemon()
    }

    private fun filterPokemon() {
        val currentState = _uiState.value
        val filtered = _allPokemon.value.filter { pokemon ->
            val matchesQuery = pokemon.name.contains(currentState.searchQuery, ignoreCase = true)
            val matchesType = currentState.selectedType == null || pokemon.type == currentState.selectedType
            matchesQuery && matchesType
        }
        _uiState.update { it.copy(displayedPokemon = filtered) }
    }
}

data class PokedexUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedType: PokemonType? = null,
    val displayedPokemon: List<Pokemon> = emptyList()
)

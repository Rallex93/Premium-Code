package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Pokemon
import com.example.model.PokemonType
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.data.PetEntity
import com.example.data.InteractionLogEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository
    
    private val _petState = MutableStateFlow(Pokemon(id = 133, name = "Eevee", type = PokemonType.NORMAL, imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/133.png"))
    val petState: StateFlow<Pokemon> = _petState.asStateFlow()

    val recentLogs: StateFlow<List<InteractionLogEntity>>
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database)
        
        recentLogs = repository.recentLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        viewModelScope.launch {
            repository.petState.collect { entity ->
                if (entity != null) {
                    _petState.value = _petState.value.copy(
                        id = entity.pokemonId,
                        name = entity.name,
                        type = PokemonType.valueOf(entity.type),
                        hunger = entity.hunger,
                        energy = entity.energy,
                        happiness = entity.happiness,
                        friendship = entity.friendship,
                        health = entity.health,
                        xp = entity.experience,
                        level = entity.level,
                        evolutionStage = entity.evolutionStage,
                        isSleeping = entity.isSleeping
                    )
                } else {
                    saveCurrentState()
                }
            }
        }
        startDecayLoop()
    }

    private suspend fun saveCurrentState() {
        val current = _petState.value
        repository.savePetState(
            PetEntity(
                pokemonId = current.id,
                name = current.name,
                type = current.type.name,
                hunger = current.hunger,
                energy = current.energy,
                happiness = current.happiness,
                friendship = current.friendship,
                health = current.health,
                experience = current.xp,
                level = current.level,
                evolutionStage = current.evolutionStage,
                isSleeping = current.isSleeping
            )
        )
    }

    private fun startDecayLoop() {
        viewModelScope.launch {
            var ticks = 0
            while (true) {
                delay(10000) // Slower decay for testing
                _petState.update { current ->
                    current.copy(
                        hunger = (current.hunger - 1f).coerceAtLeast(0f),
                        energy = (current.energy - 0.5f).coerceAtLeast(0f),
                        happiness = if (current.hunger < 30f) {
                            (current.happiness - 2f).coerceAtLeast(0f)
                        } else {
                            current.happiness
                        }
                    )
                }
                ticks++
                if (ticks % 3 == 0) {
                    saveCurrentState()
                }
            }
        }
    }

    fun feed() {
        _petState.update { it.copy(hunger = (it.hunger + 25f).coerceAtMost(100f), xp = it.xp + 10) }
        logAction("Feed", "Fed ${_petState.value.name}")
        checkLevelUp()
    }

    fun play() {
        _petState.update {
            it.copy(
                happiness = (it.happiness + 20f).coerceAtMost(100f),
                energy = (it.energy - 15f).coerceAtLeast(0f),
                xp = it.xp + 25
            )
        }
        logAction("Play", "Played with ${_petState.value.name}")
        checkLevelUp()
    }

    fun sleep() {
        _petState.update { it.copy(energy = 100f) }
        logAction("Sleep", "${_petState.value.name} took a nap")
        viewModelScope.launch { saveCurrentState() }
    }
    
    private fun checkLevelUp() {
        val current = _petState.value
        if (current.xp >= current.maxXp) {
            _petState.update {
                it.copy(
                    level = it.level + 1,
                    xp = it.xp - it.maxXp,
                    maxXp = (it.maxXp * 1.5f).toInt()
                )
            }
            logAction("Level Up!", "${current.name} reached Level ${current.level + 1}!")
        }
        viewModelScope.launch { saveCurrentState() }
    }
    
    private fun logAction(action: String, detail: String) {
        viewModelScope.launch {
            repository.addLog(action, detail)
        }
    }
}

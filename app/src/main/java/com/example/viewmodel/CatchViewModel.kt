package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GameRepository
import kotlinx.coroutines.launch

class CatchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database)
    }

    fun capturePokemon(pokemonId: Int, name: String, pokeballUsed: String) {
        viewModelScope.launch {
            repository.addCapture(pokemonId, name, pokeballUsed)
            repository.addLog("Captured", "Caught $name with a $pokeballUsed!")
        }
    }
}

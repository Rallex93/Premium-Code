package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(private val database: AppDatabase) {
    
    val petState: Flow<PetEntity?> = database.petDao().getPetState()
    val recentLogs: Flow<List<InteractionLogEntity>> = database.interactionLogDao().getRecentLogs()
    val recentCaptures: Flow<List<CapturedPokemonEntity>> = database.capturedPokemonDao().getRecentCaptures()
    val allCaptures: Flow<List<CapturedPokemonEntity>> = database.capturedPokemonDao().getAllCaptured()

    suspend fun savePetState(pet: PetEntity) {
        database.petDao().savePetState(pet)
    }

    suspend fun addLog(action: String, detail: String) {
        database.interactionLogDao().insertLog(InteractionLogEntity(actionType = action, detail = detail))
    }

    suspend fun addCapture(pokemonId: Int, name: String, pokeballUsed: String) {
        database.capturedPokemonDao().insertCapture(
            CapturedPokemonEntity(pokemonId = pokemonId, name = name, pokeballUsed = pokeballUsed)
        )
    }
}

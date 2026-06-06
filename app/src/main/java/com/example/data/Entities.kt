package com.example.data

import androidx.room.*

@Entity(tableName = "pet_state")
data class PetEntity(
    @PrimaryKey val id: Int = 1,
    val pokemonId: Int = 133,
    val name: String = "Eevee",
    val type: String = "NORMAL",
    val hunger: Float = 80f,
    val energy: Float = 80f,
    val happiness: Float = 80f,
    val friendship: Float = 50f,
    val health: Float = 100f,
    val experience: Int = 0,
    val level: Int = 1,
    val evolutionStage: Int = 1,
    val isSleeping: Boolean = false,
    val lastUpdateTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "interaction_logs")
data class InteractionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actionType: String,
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "captured_pokemon")
data class CapturedPokemonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pokemonId: Int,
    val name: String,
    val captureTime: Long = System.currentTimeMillis(),
    val pokeballUsed: String
)

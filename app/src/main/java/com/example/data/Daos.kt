package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM pet_state WHERE id = 1")
    fun getPetState(): Flow<PetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePetState(pet: PetEntity)
}

@Dao
interface InteractionLogDao {
    @Query("SELECT * FROM interaction_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<InteractionLogEntity>>

    @Insert
    suspend fun insertLog(log: InteractionLogEntity)
}

@Dao
interface CapturedPokemonDao {
    @Query("SELECT * FROM captured_pokemon ORDER BY captureTime DESC")
    fun getAllCaptured(): Flow<List<CapturedPokemonEntity>>

    @Query("SELECT * FROM captured_pokemon ORDER BY captureTime DESC LIMIT 5")
    fun getRecentCaptures(): Flow<List<CapturedPokemonEntity>>

    @Insert
    suspend fun insertCapture(captured: CapturedPokemonEntity)
}

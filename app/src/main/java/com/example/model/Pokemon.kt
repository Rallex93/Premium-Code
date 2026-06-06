package com.example.model

enum class PokemonType {
    ELEC, WATER, FIRE, GRASS, NORMAL
}

data class Pokemon(
    val id: Int = 25,
    val name: String = "Pikachu",
    val type: PokemonType = PokemonType.ELEC,
    val level: Int = 5,
    val xp: Int = 120,
    val maxXp: Int = 500,
    val hunger: Float = 60f, // 0 to 100
    val energy: Float = 85f, // 0 to 100
    val happiness: Float = 90f, // 0 to 100
    val friendship: Float = 50f, // 0 to 100
    val health: Float = 100f, // 0 to 100
    val evolutionStage: Int = 1,
    val isSleeping: Boolean = false,
    val imageUrl: String = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png"
)

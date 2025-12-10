package com.example.werewolf_bot

enum class Role {
    VILLAGER,
    WEREWOLF,
    SEER
}

enum class GamePhase {
    DAY,
    NIGHT
}

enum class GameStatus {
    WAITING_FOR_PLAYERS,
    IN_PROGRESS,
    FINISHED
}

data class Player(
    val id: Long,
    val name: String,
    var role: Role? = null,
    var isAlive: Boolean = true
)

data class Game(
    val id: String,
    val players: MutableList<Player> = mutableListOf(),
    var phase: GamePhase = GamePhase.NIGHT,
    var turn: Int = 1,
    var status: GameStatus = GameStatus.WAITING_FOR_PLAYERS
)

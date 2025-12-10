package com.example.werewolf_bot

import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class GameService {

    private val games = ConcurrentHashMap<String, Game>()

    fun createGame(): Game {
        val gameId = UUID.randomUUID().toString()
        val game = Game(id = gameId)
        games[gameId] = game
        return game
    }

    fun getGame(gameId: String): Game? {
        return games[gameId]
    }

    fun addPlayer(gameId: String, player: Player): Boolean {
        val game = getGame(gameId)
        if (game != null && game.players.none { it.id == player.id }) {
            game.players.add(player)
            return true
        }
        return false
    }

    fun assignRoles(gameId: String) {
        val game = getGame(gameId)
        val players = game?.players
        if (players != null) {
            val shuffledPlayers = players.shuffled()
            val numPlayers = shuffledPlayers.size
            val numWerewolves = when {
                numPlayers <= 6 -> 2
                else -> 3
            }
            val numSeers = 1

            shuffledPlayers.forEachIndexed { index, player ->
                player.role = when {
                    index < numWerewolves -> Role.WEREWOLF
                    index < numWerewolves + numSeers -> Role.SEER
                    else -> Role.VILLAGER
                }
            }
        }
    }
}

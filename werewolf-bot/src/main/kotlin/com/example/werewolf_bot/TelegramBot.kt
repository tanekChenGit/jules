package com.example.werewolf_bot

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.telegram.telegrambots.bots.TelegramLongPollingBot
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import java.util.concurrent.ConcurrentHashMap

@Component
class TelegramBot(
    private val gameService: GameService,
    @Value("\${telegram.bot.token}") private val token: String,
    @Value("\${telegram.bot.username}") private val username: String
) : TelegramLongPollingBot(token) {

    private val games = ConcurrentHashMap<Long, String>()

    override fun getBotUsername(): String = username

    override fun onUpdateReceived(update: Update) {
        if (update.hasMessage() && update.message.hasText()) {
            val message = update.message
            val chatId = message.chatId
            val text = message.text

            when {
                text.startsWith("/start") -> handleStart(chatId)
                text.startsWith("/join") -> handleJoin(chatId, message.from.id, message.from.firstName)
                text.startsWith("/startgame") -> handleStartGame(chatId)
            }
        }
    }

    private fun handleStart(chatId: Long) {
        val gameId = games[chatId]
        if (gameId != null && gameService.getGame(gameId)?.status != GameStatus.FINISHED) {
            sendMessage(chatId, "A game is already in progress. Please wait for it to finish.")
            return
        }
        val game = gameService.createGame()
        games[chatId] = game.id
        sendMessage(chatId, "New game created! Type /join to join. Please send a private message to the bot to receive your role.")
    }

    private fun handleJoin(chatId: Long, userId: Long, name: String) {
        val gameId = games[chatId]
        if (gameId != null) {
            val game = gameService.getGame(gameId)
            if (game?.status == GameStatus.WAITING_FOR_PLAYERS) {
                val player = Player(id = userId, name = name)
                if (gameService.addPlayer(gameId, player)) {
                    sendMessage(chatId, "$name has joined the game.")
                } else {
                    sendMessage(chatId, "$name has already joined the game.")
                }
            } else {
                sendMessage(chatId, "The game has already started. You can't join now.")
            }
        } else {
            sendMessage(chatId, "No game in progress. Type /start to create one.")
        }
    }

    private fun handleStartGame(chatId: Long) {
        val gameId = games[chatId]
        if (gameId != null) {
            val game = gameService.getGame(gameId)
            if (game != null && game.players.size >= 5) {
                game.status = GameStatus.IN_PROGRESS
                gameService.assignRoles(gameId)
                game.players.forEach { player ->
                    try {
                        sendMessage(player.id, "Your role is: ${player.role}")
                    } catch (e: Exception) {
                        sendMessage(chatId, "Could not send a message to ${player.name}. Please make sure they have started a conversation with the bot.")
                    }
                }
                sendMessage(chatId, "The game has started! It is now night.")
            } else {
                sendMessage(chatId, "Not enough players to start the game. You need at least 5 players.")
            }
        }
    }

    private fun sendMessage(chatId: Long, text: String) {
        val message = SendMessage(chatId.toString(), text)
        execute(message)
    }
}

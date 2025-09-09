package ru.tracker.bot.core.service

import com.pengrad.telegrambot.request.GetUpdates
import com.pengrad.telegrambot.request.SendMessage
import org.springframework.stereotype.Service
import ru.tracker.bot.core.client.TelegramClient

@Service
class TelegramService(
    private val telegramClient: TelegramClient,
) {
    suspend fun sendMessage(chatId: Long, text: String) = telegramClient.sendMessage(SendMessage(chatId, text))

    suspend fun getUpdates(offset: Int, limit: Int, timeout: Int) =
        telegramClient.getUpdates(GetUpdates().offset(offset).limit(limit).timeout(timeout))
}
package ru.tracker.bot.core.handler.message.text.command

import com.pengrad.telegrambot.model.Message

interface CommandMessageHandler {

    val command: String

    suspend fun handleCommandMessage(message: Message): String?
}
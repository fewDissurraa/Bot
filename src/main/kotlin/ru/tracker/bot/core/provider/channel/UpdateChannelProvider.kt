package ru.tracker.bot.core.provider.channel

import com.pengrad.telegrambot.model.Update
import kotlinx.coroutines.channels.Channel
import org.springframework.stereotype.Component

/**
 * @see ru.tracker.bot.setup.config.CoroutineConfig.updateCoroutineLaunchingAction
 */
@Component
class UpdateChannelProvider(
    private val updateChannel: Channel<Update>,
) {
    fun send(update: Update) {
        updateChannel.trySend(update)
    }
}
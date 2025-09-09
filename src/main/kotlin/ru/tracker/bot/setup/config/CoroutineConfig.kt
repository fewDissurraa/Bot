package ru.tracker.bot.setup.config

import com.pengrad.telegrambot.model.Update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.tracker.bot.core.handler.update.UpdateHandler
import ru.tracker.bot.core.support.context.UpdateContext

@Configuration
class CoroutineConfig {

    @Bean
    fun coroutineScope(): CoroutineScope = CoroutineScope(Dispatchers.IO)


    /**
     * @see ru.tracker.bot.core.manager.UpdateCoroutineManager
     */
    @Bean
    fun updateCoroutineLaunchingAction(
        updateHandler: UpdateHandler,
        updateChannel: Channel<Update>,
    ): suspend () -> Unit = {
        for (update in updateChannel) {
            withContext(UpdateContext(update)) {
                updateHandler.handle(update)
            }
        }
    }
}
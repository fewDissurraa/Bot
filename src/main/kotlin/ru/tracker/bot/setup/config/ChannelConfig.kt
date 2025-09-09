package ru.tracker.bot.setup.config

import com.pengrad.telegrambot.model.Message
import com.pengrad.telegrambot.model.Update
import kotlinx.coroutines.channels.Channel
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.tracker.bot.setup.properties.BotProperties
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap

@Configuration
class ChannelConfig(
    private val botProperties: BotProperties,
) {

    @Bean
    fun updateChannel() = Channel<Update>(capacity = botProperties.channelBufferSize)

    @Bean
    fun messageChannels(): ConcurrentMap<Long, Channel<Message>> = ConcurrentHashMap()
}
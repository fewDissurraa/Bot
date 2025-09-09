package ru.tracker.bot.core.controller

import com.pengrad.telegrambot.model.Update
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.tracker.bot.core.provider.channel.UpdateChannelProvider
import ru.tracker.bot.setup.constants.WEBHOOK_PATH

@RestController
@RequestMapping(WEBHOOK_PATH)
class WebhookController(
    private val updateChannelProvider: UpdateChannelProvider,
) {

    @PostMapping
    fun handleUpdate(
        @RequestBody update: Update,
    ) = updateChannelProvider.send(update)
}
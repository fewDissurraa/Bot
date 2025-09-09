package ru.tracker.bot.setup.properties

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PositiveOrZero
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.validation.annotation.Validated
import ru.tracker.bot.setup.annotation.ValidatedBotProperties

@Validated
@ValidatedBotProperties
@ConfigurationProperties("bot")
data class BotProperties(
    @NotBlank val secretToken: String,
    val updateReceiveMethod: UpdateReceiveMethod,
    val webhook: WebhookProperties?,
    val polling: PollingProperties?,
    @Positive val channelBufferSize: Int,
)

enum class UpdateReceiveMethod {
    POLLING,
    WEBHOOK,
}

@Validated
data class PollingProperties(
    @Positive val limit: Int,
    @PositiveOrZero val timeout: Int,
    @Positive val rate: Int,
)

@Validated
data class WebhookProperties(
    @NotBlank val url: String,
    val onSetError: OnSetError,
)

enum class OnSetError {
    INTERRUPT,
    START_POLLING,
}

@Configuration
@EnableConfigurationProperties(BotProperties::class)
class BotPropertiesSupport
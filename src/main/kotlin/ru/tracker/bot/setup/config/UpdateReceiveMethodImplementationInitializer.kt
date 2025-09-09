package ru.tracker.bot.setup.config

import com.pengrad.telegrambot.request.SetWebhook
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.BeanFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.context.annotation.Configuration
import retrofit2.HttpException
import ru.tracker.bot.core.client.TelegramClient
import ru.tracker.bot.core.service.UpdatePollingComponent
import ru.tracker.bot.setup.properties.BotProperties
import ru.tracker.bot.setup.properties.OnSetError
import ru.tracker.bot.setup.properties.UpdateReceiveMethod

private val logger = KotlinLogging.logger {}

@Configuration
class UpdateReceiveMethodImplementationInitializer(
    private val botProperties: BotProperties,
    private val telegramClient: TelegramClient,
    private val beanFactory: BeanFactory,
    private val coroutineScope: CoroutineScope,
) : InitializingBean {

    override fun afterPropertiesSet() {
        try {
            validateBotToken()

            when (botProperties.updateReceiveMethod) {
                UpdateReceiveMethod.WEBHOOK -> initializeWebhook()
                UpdateReceiveMethod.POLLING -> startPolling()
            }
        } catch (e: Exception) {
            // Закрываем все корутины
            coroutineScope.cancel("Во время запуска получения update произошла ошибка", e)

            throw e
        }
    }

    private fun validateBotToken() {
        logger.debug { "Проверяем валидность токена" }
        val botInfo = tryGetBotInfo()
        logger.info { "Токен валидный. Имя бота: ${botInfo.firstName()}" }
    }

    private fun tryGetBotInfo() = runBlocking(Dispatchers.IO) {
        try {
            telegramClient.getBotInfo()  // Выкидывает исключение в случае ошибки
        } catch (e: HttpException) {
            throw IllegalArgumentException("Токен невалидный", e)
        }
    }

    private fun initializeWebhook() {
        val webhookUrl = botProperties.webhook!!.url
        val webhookInfo = runBlocking(Dispatchers.IO) { telegramClient.getWebhookInfo() }
        if (webhookInfo.url() == webhookUrl) {
            logger.debug { "Установленный url совпадает с указанным в WEB_HOOK_URL" }
            return
        }

        runBlocking(Dispatchers.IO) {
            try {
                telegramClient.setWebhook(
                    SetWebhook()
                        .url(webhookUrl)
                        .allowedUpdates("message")
                        .secretToken(botProperties.secretToken)
                )
                logger.info { "Webhook установлен" }
            } catch (e: Exception) {
                resolveException(e)
            }
        }
    }

    private fun resolveException(e: Exception) = when (botProperties.webhook!!.onSetError) {
        OnSetError.START_POLLING -> {
            logger.error(e) {
                "Во время установки webhook'a произошла ошибка. " +
                        "Так как bot.webhook.on-set-error = START_POLLING, запускаем polling"
            }
            startPolling()
        }

        OnSetError.INTERRUPT -> throw e
    }

    private fun startPolling() {
        beanFactory.getBean(UpdatePollingComponent::class.java).startPollUpdates()
    }
}
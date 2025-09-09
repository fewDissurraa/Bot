package ru.tracker.bot.core.client

import com.pengrad.telegrambot.model.Message
import com.pengrad.telegrambot.model.Update
import com.pengrad.telegrambot.model.User
import com.pengrad.telegrambot.model.WebhookInfo
import com.pengrad.telegrambot.request.GetUpdates
import com.pengrad.telegrambot.request.SendMessage
import com.pengrad.telegrambot.request.SetWebhook
import com.pengrad.telegrambot.response.BaseResponse
import com.pengrad.telegrambot.response.GetMeResponse
import com.pengrad.telegrambot.response.GetUpdatesResponse
import com.pengrad.telegrambot.response.GetWebhookInfoResponse
import com.pengrad.telegrambot.response.SendResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import retrofit2.http.*
import ru.tracker.bot.setup.exception.TelegramClientException
import ru.tracker.web.clients.builder.factory.WebClientBuilderFactory

private val logger = KotlinLogging.logger {}

internal interface TelegramApi {

    @POST("getUpdates")
    suspend fun getUpdates(
        @Body params: MutableMap<String, Any>,
    ): GetUpdatesResponse

    @POST("sendMessage")
    suspend fun sendMessage(
        @Body params: MutableMap<String, Any>,
    ): SendResponse

    @POST("setWebhook")
    suspend fun setWebhook(
        @Body setWebhook: SetWebhook
    ): BaseResponse

    @GET("getWebhookInfo")
    suspend fun getWebhookInfo(): GetWebhookInfoResponse

    @GET("getMe")
    suspend fun getMe(): GetMeResponse
}

@Component
class TelegramClient(
    webClientBuilderFactory: WebClientBuilderFactory,
) {
    private val telegramApi = webClientBuilderFactory.create("telegram")
        .build(TelegramApi::class.java)

    suspend fun getUpdates(getUpdates: GetUpdates): List<Update> {
        logger.debug { "Получение обновлений" }
        return telegramApi.getUpdates(getUpdates.parameters).let {
            if (it.isOk) {
                it.updates()
            } else {
                throw TelegramClientException("Не удалось получить updates. Причина: ${it.description()}")
            }
        }
    }

    suspend fun sendMessage(sendMessage: SendMessage): Message {
        logger.debug { "Отправка сообщения" }
        return telegramApi.sendMessage(sendMessage.parameters).let {
            if (it.isOk) {
                it.message()
            } else {
                throw TelegramClientException("Не удалось отправить сообщение. Причина: ${it.description()}")
            }
        }
    }

    suspend fun setWebhook(setWebhook: SetWebhook) {
        logger.debug { "Установка webhook" }
        telegramApi.setWebhook(setWebhook).let {
            if (!it.isOk) {
                throw TelegramClientException("Не удалось установить webhook на бота. Причина: ${it.description()}")
            }
        }
    }

    suspend fun getWebhookInfo(): WebhookInfo {
        logger.debug { "Получение информации о webhook'е" }
        return telegramApi.getWebhookInfo().let {
            if (it.isOk) {
                it.webhookInfo()
            } else {
                throw TelegramClientException(
                    "Не удалось получить информацию о webhook'е. Причина: ${it.description()}"
                )
            }
        }
    }

    suspend fun getBotInfo(): User {
        logger.debug { "Получение информации о боте" }
        return telegramApi.getMe().let {
            if (it.isOk) {
                it.user()
            } else {
                if (it.errorCode() == 401) {
                    throw TelegramClientException("Неверный токен бота. Проверьте токен!")
                }

                throw TelegramClientException(
                    "Не удалось получить информацию о боте. Причина: ${it.description()}"
                )
            }
        }
    }
}

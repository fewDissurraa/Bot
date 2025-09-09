package ru.tracker.web.clients.builder.factory

import ru.tracker.web.clients.builder.WebClientBuilder
import ru.tracker.web.clients.properties.WebClientsProperties

class WebClientBuilderFactory(
    private val webClientsProperties: WebClientsProperties,
) {

    fun create(webClientName: String) : WebClientBuilder {
        val httpClientInfo = webClientsProperties.clients[webClientName]
            ?: throw IllegalArgumentException("Клиент с именем $webClientName не определен")
        return WebClientBuilder(webClientsProperties.default, httpClientInfo)
    }
}
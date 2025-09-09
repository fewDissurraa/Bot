package ru.tracker.web.clients.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.tracker.web.clients.builder.factory.WebClientBuilderFactory
import ru.tracker.web.clients.properties.WebClientsProperties

@Configuration
@EnableConfigurationProperties(WebClientsProperties::class)
class WebClientsConfig {

    @Bean
    fun webClientBuilderFactory(webClientsProperties: WebClientsProperties) =
        WebClientBuilderFactory(webClientsProperties)
}

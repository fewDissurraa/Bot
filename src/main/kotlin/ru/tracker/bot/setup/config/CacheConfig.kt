package ru.tracker.bot.setup.config

import com.fasterxml.jackson.databind.ObjectMapper
import java.time.Duration
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer

@Configuration
@EnableCaching
class CacheConfig(
    private val objectMapper: ObjectMapper,
) {

    @Bean
    fun redisCacheManager(
        redisConnectionFactory: RedisConnectionFactory,
        objectMapper: ObjectMapper,
    ): RedisCacheManager = RedisCacheManager.builder(redisConnectionFactory)
            .withCacheConfiguration("links", defaultCacheConfiguration())
            .withCacheConfiguration("supportedLinks", defaultCacheConfiguration())
            .transactionAware()
            .build()

    private fun defaultCacheConfiguration(ttl: Duration = Duration.ofMinutes(5)): RedisCacheConfiguration {
        val jsonRedisSerializer = GenericJackson2JsonRedisSerializer(objectMapper)
        val stringRedisSerializer = StringRedisSerializer()
        return RedisCacheConfiguration.defaultCacheConfig()
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(stringRedisSerializer))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonRedisSerializer))
            .disableCachingNullValues()
            .entryTtl(ttl)
    }
}
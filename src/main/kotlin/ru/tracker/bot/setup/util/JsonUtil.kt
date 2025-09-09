package ru.tracker.bot.setup.util

import com.fasterxml.jackson.databind.ObjectMapper

val objectMapper = ObjectMapper()

fun <T> toJson(t: T) = objectMapper.writeValueAsString(t)

fun <T> fromJson(json: String, clazz: Class<T>) = objectMapper.readValue(json, clazz)
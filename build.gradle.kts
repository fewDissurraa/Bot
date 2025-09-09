plugins {
    kotlin("jvm") version "2.0.20"
    kotlin("plugin.spring") version "2.0.20"
}

kotlin {
    jvmToolchain(21)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

group = project.property("group") as String
version = project.property("version") as String

repositories {
    mavenCentral()
    gradlePluginPortal()
}

tasks.test {
    useJUnitPlatform()
}

dependencies {
    implementation(libs.spring.boot)
    implementation(libs.kotlin.logging)
    implementation("org.springframework.boot:spring-boot-starter-web:3.4.4")
    implementation("org.springframework.boot:spring-boot-starter-validation:3.4.4")
    implementation("org.springframework.boot:spring-boot-starter-aop:3.4.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    implementation("com.github.pengrad:java-telegram-bot-api:8.3.0")

    implementation("com.google.code.gson:gson:2.13.1")


    implementation("org.springframework.boot:spring-boot-starter-data-redis:3.4.4")
    implementation("org.springframework.boot:spring-boot-starter-webflux:3.4.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.10.2")
    implementation("org.jetbrains.kotlin:kotlin-reflect:2.1.20")

    implementation(project(":web-clients-starter"))
}
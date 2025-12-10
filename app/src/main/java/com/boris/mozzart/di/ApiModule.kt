package com.boris.mozzart.di


import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

private const val BASE_URL = "https://take-home-api-7m87.onrender.com/api/"

val apiModule = module {

    single<Json> {
        Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            isLenient = true
        }
    }

    single {

        HttpClient(OkHttp) {

            engine {
                config {
                    this.connectionPool(ConnectionPool(4, 5, TimeUnit.SECONDS))
                }
            }
            defaultRequest {
                url(BASE_URL)
            }
            install(Logging) {
                logger =  Logger.ANDROID
                level = LogLevel.ALL
            }

            install(ContentNegotiation) {
                json(get<Json>())
                json(get<Json>(), ContentType.Text.Plain)
            }

            install(HttpTimeout) {
                connectTimeoutMillis = 60000 // 60 seconds
                socketTimeoutMillis = 60000 // 60 seconds
                requestTimeoutMillis = 80000 // 80 seconds
            }

        }
    }
}
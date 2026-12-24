package com.example

import com.example.cache.TaskCache
import com.example.database.DatabaseFactory
import com.example.plugins.*
import com.example.repositories.PostgresTaskRepository
import com.example.routes.taskRoutes
import com.example.services.CachedTaskService
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.metrics.micrometer.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import io.micrometer.prometheus.PrometheusConfig
import io.micrometer.prometheus.PrometheusMeterRegistry

fun main() {
    DatabaseFactory.init()

    val repository = PostgresTaskRepository()
    val cache = TaskCache()
    val service = CachedTaskService(repository, cache)
    val prometheusRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)

    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(MicrometerMetrics) {
            registry = prometheusRegistry
        }
        configureLogging()
        configureErrorHandling()
        install(ContentNegotiation) { json() }

        routing {
            healthRoutes(service, prometheusRegistry)
            taskRoutes(service)
        }
    }.start(wait = true)
}

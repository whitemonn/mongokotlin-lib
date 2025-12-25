package ua.mkotlin.larr4k


/**
 * Зручний builder для конфігурації та підключення до MongoDB.
 *
 * Приклад використання:
 * MKotlinBuilder()
 *     .uri("mongodb+srv://user:pass@cluster.mongodb.net/")
 *     .database("myapp")
 *     .enableAutoIndex(true)
 *     .build()
 *     .connect()
 */

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.ServerApiVersion
import com.mongodb.client.MongoClients
import mu.KotlinLogging
import org.bson.UuidRepresentation
import org.bson.codecs.configuration.CodecRegistries
import org.bson.codecs.pojo.Conventions.ANNOTATION_CONVENTION
import org.bson.codecs.pojo.PojoCodecProvider



import com.mongodb.ServerApi

import java.util.concurrent.TimeUnit

private val logger = KotlinLogging.logger {}

public class MKotlinBuilder {
    private var uri: String = "mongodb://localhost:27017"
    private var databaseName: String? = null
    private var enableAutoIndex: Boolean = false


    private var connectTimeoutMs: Int = 10_000
    private var serverSelectionTimeoutMs: Int = 30_000
    private var sslEnabled: Boolean = true
    private var retryWrites: Boolean = true

    public fun uri(uri: String): MKotlinBuilder = apply { this.uri = uri }
    public fun database(name: String): MKotlinBuilder = apply { this.databaseName = name }
    public fun enableAutoIndex(enabled: Boolean = true): MKotlinBuilder = apply { this.enableAutoIndex = enabled }


    public fun connectTimeout(ms: Int): MKotlinBuilder = apply { this.connectTimeoutMs = ms }
    public fun serverSelectionTimeout(ms: Int): MKotlinBuilder = apply { this.serverSelectionTimeoutMs = ms }
    public fun sslEnabled(enabled: Boolean): MKotlinBuilder = apply { this.sslEnabled = enabled }
    public fun retryWrites(enabled: Boolean): MKotlinBuilder = apply { this.retryWrites = enabled }

    public fun build(): MongoConnectionConfig {
        val dbName = databaseName ?: throw IllegalArgumentException("Назва бази даних обов'язкова! Виклич .database(\"name\")")
        return MongoConnectionConfig(
            uri = uri,
            databaseName = dbName,
            enableAutoIndex = enableAutoIndex,
            connectTimeoutMs = connectTimeoutMs,
            serverSelectionTimeoutMs = serverSelectionTimeoutMs,
            sslEnabled = sslEnabled,
            retryWrites = retryWrites
        )
    }
}

public data class MongoConnectionConfig(
    private val uri: String,
    private val databaseName: String,
    private val enableAutoIndex: Boolean,
    private val connectTimeoutMs: Int,
    private val serverSelectionTimeoutMs: Int,
    private val sslEnabled: Boolean,
    private val retryWrites: Boolean
) {
    public fun connect() {
        val pojoCodecRegistry = CodecRegistries.fromRegistries(
            MongoClientSettings.getDefaultCodecRegistry(),
            CodecRegistries.fromProviders(
                PojoCodecProvider.builder()
                    .automatic(true)
                    .conventions(listOf(ANNOTATION_CONVENTION))
                    .build()
            )
        )

        val connectionString = ConnectionString(uri)

        val settings = MongoClientSettings.builder()
            .applyConnectionString(connectionString)
            .serverApi(ServerApi.builder().version(ServerApiVersion.V1).build())
            .codecRegistry(pojoCodecRegistry)
            .uuidRepresentation(UuidRepresentation.STANDARD)

            .applyToSslSettings { builder ->
                builder.enabled(sslEnabled)

            }
            .applyToSocketSettings { builder ->
                builder.connectTimeout(connectTimeoutMs.toLong(), TimeUnit.MILLISECONDS)
                builder.readTimeout(connectTimeoutMs.toLong(), TimeUnit.MILLISECONDS)
            }
            .applyToClusterSettings { builder ->
                builder.serverSelectionTimeout(serverSelectionTimeoutMs.toLong(), TimeUnit.MILLISECONDS)
            }
            .retryWrites(retryWrites)
            .build()

        val client = MongoClients.create(settings)
        val database = client.getDatabase(databaseName)

        MongoClientFactory.setClientAndDatabase(client, database)

        logger.info { "✅ Успішно підключено до MongoDB! База: '$databaseName'" }

        if (enableAutoIndex) {
            logger.info { "🔧 Автоматичне створення індексів увімкнено" }
        }
    }
}
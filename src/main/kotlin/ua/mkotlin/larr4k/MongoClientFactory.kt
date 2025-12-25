package ua.mkotlin.larr4k




/**
 * Фабрика для доступу до MongoClient та MongoDatabase.
 * Ініціалізується через MKotlinBuilder.
 */

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoDatabase
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

public object MongoClientFactory {
    private var _client: MongoClient? = null
    private var _database: MongoDatabase? = null

    public val client: MongoClient
        get() = _client ?: throw IllegalStateException("MongoDB client не ініціалізовано.")

    public val database: MongoDatabase
        get() = _database ?: throw IllegalStateException("MongoDB database не ініціалізовано.")

    internal fun setClientAndDatabase(client: MongoClient, database: MongoDatabase) {
        if (_client != null) {
            logger.warn { "MongoDB вже ініціалізовано — попереднє підключення буде закрито" }
            close()
        }
        _client = client
        _database = database
        logger.info { "MongoDB успішно ініціалізовано: база '${database.name}'" }
    }

    public fun close() {
        _client?.use { client ->
            client.close()
            logger.info { "Підключення до MongoDB закрито" }
        }
        _client = null
        _database = null
    }
}
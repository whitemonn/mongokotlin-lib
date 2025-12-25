package ua.mkotlin.larr4k.transaction

import com.mongodb.client.ClientSession
import com.mongodb.client.MongoClient
import ua.mkotlin.larr4k.MongoClientFactory

public object MongoTransaction {
    public fun <T> withTransaction(block: (ClientSession) -> T): T {
        val client: MongoClient = MongoClientFactory.client
        client.startSession().use { session ->
            session.startTransaction()
            try {
                val result = block(session)
                session.commitTransaction()
                return result
            } catch (e: Exception) {
                session.abortTransaction()
                throw e
            }
        }
    }
}
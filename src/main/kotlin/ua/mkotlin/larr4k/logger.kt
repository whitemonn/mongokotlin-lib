package ua.mkotlin.larr4k



import com.github.benmanes.caffeine.cache.Caffeine
import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import mu.KotlinLogging
import ua.mkotlin.larr4k.events.MongoEvents
import ua.mkotlin.larr4k.localization.Localization.t
import ua.mkotlin.larr4k.validator.Validator

import java.util.UUID
import java.util.concurrent.TimeUnit

private val logger = KotlinLogging.logger {}

public class MongoRepository<T : BaseEntity>(
    private val collectionName: String,
    private val clazz: Class<T>
) {
    private val collection by lazy {
        MongoClientFactory.database.getCollection(collectionName, clazz)
    }

    private val cache = Caffeine.newBuilder()
        .maximumSize(5000)
        .expireAfterAccess(20, TimeUnit.MINUTES)
        .build<UUID, T>()

    public fun findByIdOrCreate(id: UUID, defaultFactory: () -> T): T {
        cache.getIfPresent(id)?.let { return it }

        collection.find(Filters.eq("_id", id)).first()?.let { entity ->
            MongoEvents.triggerAfterLoad(entity)
            cache.put(id, entity)
            return entity
        }

        val entity = defaultFactory().apply {
            try {
                val idField = this::class.java.getDeclaredField("id")
                idField.isAccessible = true
                idField.set(this, id)
            } catch (e: Exception) {
                logger.warn { "Не вдалося встановити id через reflection: ${e.message}" }
            }
        }

        MongoEvents.triggerBeforeCreate(entity)
        Validator.validate(entity)
        collection.insertOne(entity)
        cache.put(id, entity)
        logger.info { t("repo.created", collectionName, id) }

        return entity
    }

    public fun save(entity: T) {
        MongoEvents.triggerBeforeSave(entity)
        Validator.validate(entity)
        collection.replaceOne(Filters.eq("_id", entity.id), entity, ReplaceOptions().upsert(true))
        cache.put(entity.id, entity)
    }

    public fun delete(id: UUID) {
        collection.deleteOne(Filters.eq("_id", id))
        cache.invalidate(id)
    }

    public fun evict(id: UUID): Any = cache.invalidate(id)
    public fun clearCache(): Unit = cache.invalidateAll()
}
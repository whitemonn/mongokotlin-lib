package ua.mkotlin.larr4k

import ua.mkotlin.larr4k.validator.Validator



import com.github.benmanes.caffeine.cache.Caffeine
import com.mongodb.client.model.Filters
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.mongodb.client.model.ReplaceOptions
import mu.KotlinLogging
import ua.mkotlin.larr4k.annotations.MongoIndex
import ua.mkotlin.larr4k.events.MongoEvents
import ua.mkotlin.larr4k.i18n.Localization.t

import java.util.UUID
import java.util.concurrent.TimeUnit

private val logger = KotlinLogging.logger {}

/**
 * Універсальний репозиторій для роботи з MongoDB.
 * Підтримує кеш, події, валідацію та автоматичні індекси.
 */
public class MongoRepository<T : BaseEntity>(
    private val collectionName: String,
    private val clazz: Class<T>
) {
    private val collection by lazy {
        MongoClientFactory.database.getCollection(collectionName, clazz)
    }

    private val cache = Caffeine.newBuilder()
        .maximumSize(10_000)
        .expireAfterAccess(30, TimeUnit.MINUTES)
        .removalListener<UUID, T> { key, _, cause ->
            logger.debug { "Елемент з кешу видалено (id=$key, причина: $cause)" }
        }
        .build<UUID, T>()

    init {
        createIndexesIfAnnotated()
    }

    /**
     * Автоматично створює індекси, якщо на класі є анотація @MongoIndex
     */
    private fun createIndexesIfAnnotated() {
        val indexAnnotation = clazz.getAnnotation(MongoIndex::class.java) ?: return

        val indexFields = if (indexAnnotation.ascending) {
            Indexes.ascending(*indexAnnotation.fields)
        } else {
            Indexes.descending(*indexAnnotation.fields)
        }

        val options = IndexOptions().unique(indexAnnotation.unique)

        try {
            val indexName = collection.createIndex(indexFields, options)
            logger.info { "Створено індекс '$indexName' для колекції '$collectionName'" }
        } catch (e: Exception) {
            logger.warn { "Помилка створення індексу для '$collectionName': ${e.message}" }
        }
    }

    /**
     * Завантажує або створює документ за UUID.
     */
    public fun findByIdOrCreate(id: UUID, defaultFactory: () -> T): T {
        // Спочатку з кешу
        cache.getIfPresent(id)?.let {
            return it
        }

        // Потім з бази
        collection.find(Filters.eq("_id", id)).first()?.let { entity ->
            MongoEvents.triggerAfterLoad(entity)
            cache.put(id, entity)
            return entity
        }

        // Створюємо новий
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

    /**
     * Зберігає документ (upsert).
     */
    public fun save(entity: T) {
        MongoEvents.triggerBeforeSave(entity)
        Validator.validate(entity)
        collection.replaceOne(Filters.eq("_id", entity.id), entity, ReplaceOptions().upsert(true))
        cache.put(entity.id, entity)
    }

    /**
     * Видаляє документ.
     */
    public fun delete(id: UUID) {
        collection.deleteOne(Filters.eq("_id", id))
        cache.invalidate(id)
    }

    /**
     * Видаляє один елемент з кешу.
     */
    public fun evict(id: UUID): Unit = cache.invalidate(id)

    /**
     * Очищає весь кеш.
     */
    public fun clearCache(): Unit = cache.invalidateAll()
}
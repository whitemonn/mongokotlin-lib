package ua.mkotlin.larr4k.events

import ua.mkotlin.larr4k.BaseEntity
import java.io.Serializable


public object MongoEvents {
    private val beforeCreate = mutableListOf<(BaseEntity) -> Unit>()
    private val afterLoad = mutableListOf<(BaseEntity) -> Unit>()
    private val beforeSave = mutableListOf<(BaseEntity) -> Unit>()

    public fun onBeforeCreate(block: (BaseEntity) -> Unit): Serializable = beforeCreate.add(block)
    public fun onAfterLoad(block: (BaseEntity) -> Unit): Serializable = afterLoad.add(block)
    public fun onBeforeSave(block: (BaseEntity) -> Unit): Serializable = beforeSave.add(block)

    internal fun triggerBeforeCreate(entity: BaseEntity) = beforeCreate.forEach { it.invoke(entity) }
    internal fun triggerAfterLoad(entity: BaseEntity) = afterLoad.forEach { it.invoke(entity) }
    internal fun triggerBeforeSave(entity: BaseEntity) = beforeSave.forEach { it.invoke(entity) }
}
package ua.mkotlin.larr4k.events

import ua.mkotlin.larr4k.BaseEntity

public object MongoEvents {
    private val beforeCreate = mutableListOf<(BaseEntity) -> Unit>()
    private val afterLoad = mutableListOf<(BaseEntity) -> Unit>()
    private val beforeSave = mutableListOf<(BaseEntity) -> Unit>()

    public fun onBeforeCreate(block: (BaseEntity) -> Unit): Comparable<Boolean> = beforeCreate.add(block)
    public fun onAfterLoad(block: (BaseEntity) -> Unit): Comparable<Boolean> = afterLoad.add(block)
    public fun onBeforeSave(block: (BaseEntity) -> Unit): Boolean = beforeSave.add(block)

    internal fun triggerBeforeCreate(entity: BaseEntity) = beforeCreate.forEach { it(entity) }
    internal fun triggerAfterLoad(entity: BaseEntity) = afterLoad.forEach { it(entity) }
    internal fun triggerBeforeSave(entity: BaseEntity) = beforeSave.forEach { it(entity) }
}
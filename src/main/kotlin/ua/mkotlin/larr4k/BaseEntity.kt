package ua.mkotlin.larr4k

import org.bson.codecs.pojo.annotations.BsonId
import java.util.UUID

public abstract class BaseEntity(
    @BsonId public open val id: UUID = UUID.randomUUID()
)
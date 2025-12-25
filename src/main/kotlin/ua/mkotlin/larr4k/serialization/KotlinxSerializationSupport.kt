package ua.mkotlin.larr4k.serialization


import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.bson.BsonDocument
import org.bson.BsonReader
import org.bson.BsonWriter
import org.bson.codecs.BsonDocumentCodec
import org.bson.codecs.Codec
import org.bson.codecs.DecoderContext
import org.bson.codecs.EncoderContext
import org.bson.codecs.configuration.CodecRegistry


public object KotlinxSerializationSupport {

    private val mapper: ObjectMapper = ObjectMapper().registerKotlinModule()

    /**
     * Конвертує будь-який Kotlin-об'єкт у BsonDocument через JSON.
     */
    public fun <T> toBsonDocument(obj: T): BsonDocument {
        val jsonString = mapper.writeValueAsString(obj)
        return BsonDocument.parse(jsonString)
    }

    /**
     * Конвертує BsonDocument назад у Kotlin-об'єкт.
     */
    public fun <T> fromBsonDocument(bson: BsonDocument, clazz: Class<T>): T {
        val jsonString = bson.toJson()
        return mapper.readValue(jsonString, clazz)
    }

    /**
     * Кастомний кодек для використання з PojoCodecProvider або вручну.
     */
    public class JacksonBsonCodec<T>(private val clazz: Class<T>, private val registry: CodecRegistry) : Codec<T> {

        private val bsonCodec = BsonDocumentCodec(registry)

        override fun getEncoderClass(): Class<T> = clazz

        override fun encode(writer: BsonWriter, value: T, encoderContext: EncoderContext) {
            val bson = toBsonDocument(value)
            bsonCodec.encode(writer, bson, encoderContext)
        }

        override fun decode(reader: BsonReader, decoderContext: DecoderContext): T {
            val bson = bsonCodec.decode(reader, decoderContext)
            return fromBsonDocument(bson, clazz)
        }
    }
}
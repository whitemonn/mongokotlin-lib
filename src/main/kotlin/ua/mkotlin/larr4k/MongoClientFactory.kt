package ua.mkotlin.larr4k




import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.ServerApi
import com.mongodb.ServerApiVersion
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import org.bson.UuidRepresentation
import org.bson.codecs.configuration.CodecRegistries
import ua.mkotlin.larr4k.localization.Localization.t
import org.bson.codecs.pojo.Conventions.ANNOTATION_CONVENTION
import org.bson.codecs.pojo.PojoCodecProvider

public object MongoClientFactory {
    public lateinit var client: MongoClient
        private set

    public lateinit var database: com.mongodb.client.MongoDatabase
        private set

    public fun initialize(uri: String = "mongodb://localhost:27017", databaseName: String) {
        val pojoCodecRegistry = CodecRegistries.fromRegistries(
            MongoClientSettings.getDefaultCodecRegistry(),
            CodecRegistries.fromProviders(
                PojoCodecProvider.builder()
                    .automatic(true)
                    .conventions(listOf(ANNOTATION_CONVENTION))
                    .build()
            )
        )

        val settings = MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(uri))
            .serverApi(ServerApi.builder().version(ServerApiVersion.V1).build())
            .codecRegistry(pojoCodecRegistry)
            .uuidRepresentation(UuidRepresentation.STANDARD)
            .build()

        client = MongoClients.create(settings)
        database = client.getDatabase(databaseName)
        println(t("mongo.connected", databaseName))
    }

    public fun close() {
        client.close()
        println(t("mongo.closed"))
    }
}
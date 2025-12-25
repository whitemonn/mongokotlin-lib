
import ua.mkotlin.larr4k.BaseEntity
import ua.mkotlin.larr4k.MKotlinBuilder
import ua.mkotlin.larr4k.MongoClientFactory
import ua.mkotlin.larr4k.MongoRepository
import ua.mkotlin.larr4k.events.MongoEvents
import ua.mkotlin.larr4k.i18n.Localization
import ua.mkotlin.larr4k.validator.ValidationException
import ua.mkotlin.larr4k.validator.Validator

import java.util.Locale
import java.util.UUID





data class Player(
    override val id: UUID = UUID.randomUUID(),
    val username: String,
    var balance: Double = 0.0,
    var level: Int = 1
) : BaseEntity(id)


fun main() {
    // Українська локалізація
    Localization.locale = Locale("uk")
    System.setProperty("jdk.tls.client.protocols", "TLSv1.2")

    val uri = "mongodb+srv://larr4k4:shaman03@larr4k.ezq1cl9.mongodb.net/?retryWrites=true&w=majority"
    val databaseName = "test_db"

    MKotlinBuilder()
        .uri("mongodb+srv://larr4k4:shaman03K@larr4k.ezq1cl9.mongodb.net/?retryWrites=true&w=majority")
        .database("test_db")
        .connectTimeout(30_000)           // 30 секунд на підключення
        .serverSelectionTimeout(30_000)  // 30 секунд на вибір сервера
        .sslEnabled(true)
        .retryWrites(true)
        .enableAutoIndex(true)
        .build()
        .connect()

    println("🚀 Успішно підключено до MongoDB Atlas! База: $databaseName")

    // Репозиторій для гравців (назва колекції, потім клас)
    val playerRepo = MongoRepository("players", Player::class.java)

    // === Валідація ===
    Validator.add { entity ->
        if (entity is Player) {
            if (entity.username.isBlank()) throw ValidationException("Ім'я гравця не може бути порожнім!")
            if (entity.balance < 0) throw ValidationException("Баланс не може бути негативним!")
        }
    }

    // === Події ===
    MongoEvents.onBeforeCreate {
        println("🆕 Створюємо нового гравця: ${(it as Player).username}")
    }

    MongoEvents.onAfterLoad {
        println("📥 Завантажено гравця: ${(it as Player).username}")
    }

    MongoEvents.onBeforeSave {
        println("💾 Зберігаємо ${(it as Player).username} | баланс: ${(it as Player).balance}")
    }

    // Фіксований ID для тестування (завжди той самий гравець при повторних запусках)
    val testId = UUID.fromString("11111111-1111-1111-1111-111111111111")

    println("\n=== Починаємо тест ===")

    val player = playerRepo.findByIdOrCreate(testId) {
        Player(
            id = testId,
            username = "Larr4k4",
            balance = 1000.0,
            level = 50
        )
    }

    println("Гравець: ${player.username}")
    println("Баланс: ${player.balance}")
    println("Рівень: ${player.level}")


    player.balance += 337.0
    player.level += 10
    println("\nОновили в пам'яті: +337 монет, +10 рівнів")

    playerRepo.save(player)
    println("Збережено в базу")


    val checkPlayer = playerRepo.findByIdOrCreate(testId) {
        Player(username = "Це не виконається")
    }

    println("\nЗ бази/кешу:")
    println("Баланс: ${checkPlayer.balance}")
    println("Рівень: ${checkPlayer.level}")


    player.balance = 999999.0
    println("\n🧪 Тест кешу:")
    println("В оригінальному об'єкті (пам'ять): ${player.balance}")
    println("В checkPlayer (з кешу/бази): ${checkPlayer.balance}")


    MongoClientFactory.close()

    println("\n✅ Тест завершено успішно!")
    println("Перевір колекцію 'players' у базі 'test_db' на https://cloud.mongodb.com")
    println("Там буде твій гравець Larr4k4 з актуальним балансом і рівнем 🇺🇦🔥")
}
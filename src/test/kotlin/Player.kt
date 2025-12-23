
import ua.mkotlin.larr4k.BaseEntity
import ua.mkotlin.larr4k.MongoClientFactory
import ua.mkotlin.larr4k.MongoRepository
import ua.mkotlin.larr4k.events.MongoEvents
import ua.mkotlin.larr4k.localization.Localization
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

    Localization.locale = Locale("uk")


    val uri = "mongodb+srv://larr4k4:shaman03@larr4k.ezq1cl9.mongodb.net/"
    val databaseName = "test_db"

    MongoClientFactory.initialize(uri, databaseName)
    println("🚀 Підключено до MongoDB Atlas! База: $databaseName")


    val playerRepo = MongoRepository("players", Player::class.java)


    Validator.add { entity ->
        if (entity is Player) {
            if (entity.username.isBlank()) throw ValidationException("Ім'я не може бути порожнім!")
            if (entity.balance < 0) throw ValidationException("Баланс не може бути негативним!")
        }
    }


    MongoEvents.onBeforeCreate {
        println("🆕 Створюємо гравця: ${(it as Player).username}")
    }

    MongoEvents.onAfterLoad {
        println("📥 Завантажено гравця: ${(it as Player).username}")
    }

    MongoEvents.onBeforeSave {
        println("💾 Зберігаємо ${(it as Player).username} | баланс: ${(it as Player).balance}")
    }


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

    println("Гравець: ${player.username} | Баланс: ${player.balance} | Рівень: ${player.level}")


    player.balance += 337.0
    player.level += 10
    println("\nОновили в пам'яті: +337 монет, +10 рівнів")

    playerRepo.save(player)
    println("Збережено в базу")


    val checkPlayer = playerRepo.findByIdOrCreate(testId) { Player(username = "Не виконається") }
    println("\nЗ бази: Баланс = ${checkPlayer.balance} | Рівень = ${checkPlayer.level}")


    player.balance = 999999.0
    println("\n🧪 Кеш тест: змінили в пам'яті на 999999")
    println("В об'єкті player: ${player.balance}")
    println("В checkPlayer (з кешу/бази): ${checkPlayer.balance}")

    MongoClientFactory.close()
    println("\n✅ Тест пройшов успішно! Дані в test_db → players")
    println("Йди в MongoDB Atlas і дивись — все там є 🇺🇦🔥")
}
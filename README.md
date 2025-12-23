
MongoKotlinLib v4.0
Сучасна, чиста та універсальна бібліотека на Kotlin для роботи з MongoDB
Використовує офіційний синхронний драйвер MongoDB (mongodb-driver-sync:5.1.1) — надійний, стабільний та активно підтримуваний MongoDB Inc.

Бібліотека створена спеціально для Kotlin-проектів (Minecraft-плагіни, веб-сервіси на Ktor/Spring Boot, мікросервіси, CLI-додатки тощо), з акцентом на простоту, розширюваність та чистоту коду.

🇺🇦 Зроблено з любов'ю для української Kotlin-спільноти!

Особливості
Generic Repository Pattern — типобезпечна робота з будь-якими сутностями
Вбудований кеш на Caffeine — швидкий доступ до часто використовуваних документів (LRU, з часом життя)
Події життєвого циклу:
onBeforeCreate
onAfterLoad
onBeforeSave
Глобальна валідація документів перед збереженням
Локалізація (i18n) — повідомлення українською, англійською та російською через JSON-файли
Просте підключення — один рядок для ініціалізації
Автоматична підтримка UUID як _id (через @BsonId)
Повна сумісність з POJO-кодеками MongoDB
Встановлення
Додай залежності в свій build.gradle.kts:

Kotlin
dependencies {
implementation("org.mongodb:mongodb-driver-sync:5.1.1")
implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")
implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
}
Бібліотека не публікується в Maven Central (поки що), тому просто скопіюй код у свій проект або зроби локальний модуль.

Швидкий старт
1. Ініціалізація підключення
   Kotlin
   fun main() {
   // Зміни URI та назву бази за потребою
   MongoClientFactory.initialize("mongodb://localhost:27017", "my_game_db")
   }
2. Створення сутності (документа)
   Kotlin
   import ua.mkotlin.larr4k.BaseEntity
   import java.util.UUID
   import org.bson.codecs.pojo.annotations.BsonId

data class Player(
@BsonId override val id: UUID = UUID.randomUUID(),
val username: String,
var balance: Double = 0.0,
var level: Int = 1,
val roles: MutableSet<String> = mutableSetOf()
) : BaseEntity(id)
3. Робота з репозиторієм
   Kotlin
   val playerRepo = MongoRepository(Player::class.java, "players")

// Налаштування валідації
Validator.add { entity ->
if (entity is Player && entity.username.isBlank()) {
throw ValidationException("Ім'я гравця не може бути порожнім!")
}
if (entity is Player && entity.balance < 0) {
throw ValidationException("Баланс не може бути негативним!")
}
}

// Налаштування подій
MongoEvents.onBeforeSave { entity ->
if (entity is Player) {
println("Зберігаємо гравця ${entity.username} з балансом ${entity.balance}")
}
}

MongoEvents.onAfterLoad { entity ->
if (entity is Player) {
println("Завантажено гравця ${entity.username}")
}
}

// Використання
val playerId = UUID.randomUUID()

val player = playerRepo.findByIdOrCreate(playerId) {
Player(username = "Steve", balance = 100.0)
}

player.balance += 500
player.level += 1
player.roles.add("vip")

playerRepo.save(player)

// Видалення (за потребою)
playerRepo.delete(playerId)

// Закриття підключення (наприклад, при завершенні програми)
MongoClientFactory.close()
Розширені можливості
Кешування
Максимум 5000 об'єктів
Автоматичне видалення після 20 хвилин без доступу
Методи: evict(id), clearCache()
Локалізація
Підтримуються три мови. Змінити мову:

Kotlin
Localization.locale = Locale("en") // або "ru", "uk"
Додати нові повідомлення — просто відредагуй JSON-файли в src/main/resources/.

Блокуючий драйвер
Бібліотека використовує синхронний драйвер — операції блокують потік.
Якщо потрібна асинхронність (наприклад, в Minecraft-плагінах) — запускай операції в окремому потоці:

Kotlin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun loadPlayer(id: UUID) = withContext(Dispatchers.IO) {
playerRepo.findByIdOrCreate(id) { Player(username = "Newbie") }
}
Структура проекту
text
src/main/kotlin/ua/mkotlin/larr4k/
├── MongoClientFactory.kt      // Підключення до MongoDB
├── BaseEntity.kt              // Базовий клас для всіх документів
├── MongoRepository.kt         // Основний репозиторій
├── events/MongoEvents.kt      // Події життєвого циклу
├── validation/Validator.kt    // Глобальна валідація
└── i18n/Localization.kt       // Локалізація
src/main/resources/
├── messages_uk.json
├── messages_en.json
└── messages_ru.json
Внесок у розвиток
Проект відкритий для покращень!
Ідеї на майбутнє:

Версія з корутинами (mongodb-driver-kotlin-coroutine)
Підтримка kotlinx-serialization
Пагінація та складні запити
Інтеграція з DI (Koin, Dagger)
Ліцензія
MIT License — використовуй вільно, навіть у комерційних проектах.

Удачі в розробці! 🚀
Якщо маєш питання — пиши, допоможу розібратись! 🇺🇦
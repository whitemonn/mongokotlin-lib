# MongoKotlinLib v6.0

**Сучасна, безпечна та потужна Kotlin-бібліотека для роботи з MongoDB**

Офіційний драйвер MongoDB + чиста Kotlin-реалізація = швидкість, надійність та зручність.

Створено для будь-яких JVM-проектів:
- Minecraft-сервери (Prison, SkyBlock, Survival)
- Веб-сервіси (Ktor, Spring Boot)
- Мікросервіси
- CLI-додатки
- Ігри, боти, IoT

🇺🇦 З любов'ю до української спільноти розробників!

## Основні можливості

- **Fluent builder** для підключення (`MKotlinBuilder`)
- **Автоматичні індекси** через анотацію `@MongoIndex`
- **Вбудований кеш** на Caffeine (LRU, 10k елементів, 30 хв)
- **Події життєвого циклу** (`onBeforeCreate`, `onAfterLoad`, `onBeforeSave`)
- **Глобальна валідація** документів
- **Локалізація (i18n)** — українська, англійська, російська
- **Захист від помилок** (подвійна ініціалізація, null-safety)
- **Логування** через kotlin-logging
- **Автоматична підтримка UUID** як `_id`

## Встановлення


dependencies {
    implementation("org.mongodb:mongodb-driver-sync:5.1.1")
    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
}
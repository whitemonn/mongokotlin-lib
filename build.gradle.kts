plugins {
    kotlin("jvm") version "2.0.20"
    `maven-publish`
    signing
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
}

group = "ua.mkotlin"
version = "4.0.0"

repositories {
    mavenCentral()
}

dependencies {

    implementation("org.mongodb:mongodb-driver-sync:5.1.1")

    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
    implementation("org.mongodb:bson-kotlinx:5.1.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    testImplementation(kotlin("test"))
    testImplementation("io.mockk:mockk:1.13.12")
}

kotlin {
    jvmToolchain(21)
    explicitApi()
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
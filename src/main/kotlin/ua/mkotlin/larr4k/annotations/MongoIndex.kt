package ua.mkotlin.larr4k.annotations



@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
public annotation class MongoIndex(
    val fields: Array<String>,
    val unique: Boolean = false,
    val ascending: Boolean = true
)
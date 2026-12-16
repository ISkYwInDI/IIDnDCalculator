package ru.university.examproject.model

enum class RollMode(val title: String, val description: String) {
    NORMAL("Обычный", "Стандартный бросок"),
    ADVANTAGE("Преимущество", "Выбирается наибольший результат из двух d20"),
    DISADVANTAGE("Помеха", "Выбирается наименьший результат из двух d20")
}

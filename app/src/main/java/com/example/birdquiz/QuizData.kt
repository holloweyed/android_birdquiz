package com.example.birdquiz

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

object QuizData {
    val topics = listOf("Птицы леса", "Хищные птицы", "Певчие птицы")

    val questionsByTopic = mapOf(
        "Птицы леса" to listOf(
            QuizQuestion(
                question = "Какая птица леса питается семенами шишек и имеет крепкий клюв?",
                options = listOf("Дятел", "Синица", "Клест", "Сойка"),
                correctAnswerIndex = 2
            ),
            QuizQuestion(
                question = "Какая птица леса делает запасы желудей на зиму?",
                options = listOf("Воробей", "Сойка", "Сорока", "Снегирь"),
                correctAnswerIndex = 1
            ),
            QuizQuestion(
                question = "У какой лесной птицы хвост служит 'рулем' при лазании по стволу?",
                options = listOf("Синица", "Поползень", "Дятел", "Королек"),
                correctAnswerIndex = 2
            )
        ),
        "Хищные птицы" to listOf(
            QuizQuestion(
                question = "Какая хищная птица охотится ночью и видит в темноте?",
                options = listOf("Сова", "Орел", "Ястреб", "Сокол"),
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                question = "У какой хищной птицы самый острый слух?",
                options = listOf("Беркут", "Филин", "Коршун", "Лунь"),
                correctAnswerIndex = 1
            ),
            QuizQuestion(
                question = "Чем питаются стервятники?",
                options = listOf("Рыбой", "Падалью", "Грызунами", "Насекомыми"),
                correctAnswerIndex = 1
            )
        ),
        "Певчие птицы" to listOf(
            QuizQuestion(
                question = "Какая певчая птица считается символом весны и любви?",
                options = listOf("Соловей", "Дрозд", "Жаворонок", "Скворец"),
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                question = "У какой певчей птицы желтая грудка?",
                options = listOf("Снегирь", "Синица", "Свиристель", "Воробей"),
                correctAnswerIndex = 1
            ),
            QuizQuestion(
                question = "Какая птица умеет подражать звукам других птиц и даже механизмов?",
                options = listOf("Соловей", "Скворец", "Дрозд", "Славка"),
                correctAnswerIndex = 1
            )
        )
    )
}
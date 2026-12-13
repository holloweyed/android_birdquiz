package com.example.birdquiz

object BirdDataInitializer {
    val baseBirds = listOf(
        BirdEntity(id = 1, imageResId = R.drawable.bird_sparrow, englishName = "House Sparrow"),
        BirdEntity(id = 2, imageResId = R.drawable.bird_tit, englishName = "Great Tit"),
        BirdEntity(id = 3, imageResId = R.drawable.bird_bullfinch, englishName = "Eurasian Bullfinch"),
        BirdEntity(id = 4, imageResId = R.drawable.bird_magpie, englishName = "Eurasian Magpie"),
        BirdEntity(id = 5, imageResId = R.drawable.bird_woodpecker, englishName = "Great Spotted Woodpecker"),
        BirdEntity(id = 6, imageResId = R.drawable.bird_pigeon, englishName = "Rock Dove"),
        BirdEntity(id = 7, imageResId = R.drawable.bird_crow, englishName = "Hooded Crow"),
        BirdEntity(id = 8, imageResId = R.drawable.bird_nightingale, englishName = "Common Nightingale")
    )

    val birdTranslations = listOf(
        BirdTranslationEntity(1, "ru", "Воробей", "Маленькая городская птица. Живёт в городах и селах, питается семенами и крошками."),
        BirdTranslationEntity(1, "en", "House Sparrow", "A small urban bird. Lives in cities and villages, feeds on seeds and crumbs."),
        BirdTranslationEntity(2, "ru", "Синица", "Певчая птица с жёлтой грудкой. Зимой прилетает к кормушкам."),
        BirdTranslationEntity(2, "en", "Great Tit", "A songbird with a yellow breast. Flies to feeders in winter."),
        BirdTranslationEntity(3, "ru", "Снегирь", "Птица с красной грудкой, символ зимы. Питается ягодами рябины."),
        BirdTranslationEntity(3, "en", "Eurasian Bullfinch", "A bird with a red breast, a symbol of winter. Feeds on rowan berries."),
        BirdTranslationEntity(4, "ru", "Сорока", "Чёрно-белая птица с длинным хвостом. Известна любовью к блестящим предметам."),
        BirdTranslationEntity(4, "en", "Eurasian Magpie", "A black and white bird with a long tail. Known for its love of shiny objects."),
        BirdTranslationEntity(5, "ru", "Дятел", "Стучит по деревьям, добывая насекомых. Имеет крепкий клюв и яркое оперение."),
        BirdTranslationEntity(5, "en", "Great Spotted Woodpecker", "Knocks on trees to get insects. Has a strong beak and bright plumage."),
        BirdTranslationEntity(6, "ru", "Голубь", "Сизый голубь — житель городов. Символ мира."),
        BirdTranslationEntity(6, "en", "Rock Dove", "The rock dove is a city dweller. A symbol of peace."),
        BirdTranslationEntity(7, "ru", "Ворона", "Крупная умная птица. Умеет решать сложные задачи и подражать звукам."),
        BirdTranslationEntity(7, "en", "Hooded Crow", "A large intelligent bird. Can solve complex problems and mimic sounds."),
        BirdTranslationEntity(8, "ru", "Соловей", "Певчая птица, символ весны и любви. Песня соловья считается самой красивой."),
        BirdTranslationEntity(8, "en", "Common Nightingale", "A songbird, a symbol of spring and love. Its song is considered the most beautiful.")
    )

    val quizTopics = listOf(
        QuizTopicEntity(id = 1, titleKey = "topic_forest"),
        QuizTopicEntity(id = 2, titleKey = "topic_predators"),
        QuizTopicEntity(id = 3, titleKey = "topic_songbirds")
    )

    val quizQuestions = listOf(
        QuizQuestionEntity(1, 1, "q1", 1, "q1_opt1", "q1_opt2", "q1_opt3", "q1_opt4"),
        QuizQuestionEntity(2, 1, "q2", 2, "q2_opt1", "q2_opt2", "q2_opt3", "q2_opt4"),
        QuizQuestionEntity(3, 2, "q3", 0, "q3_opt1", "q3_opt2", "q3_opt3", "q3_opt4"),
        QuizQuestionEntity(4, 2, "q4", 1, "q4_opt1", "q4_opt2", "q4_opt3", "q4_opt4"),
        QuizQuestionEntity(5, 3, "q5", 0, "q5_opt1", "q5_opt2", "q5_opt3", "q5_opt4"),
        QuizQuestionEntity(6, 3, "q6", 1, "q6_opt1", "q6_opt2", "q6_opt3", "q6_opt4")
    )

    val quizTranslations = listOf(
        QuizTranslationEntity("topic_forest", "ru", "Птицы леса"),
        QuizTranslationEntity("topic_forest", "en", "Forest Birds"),
        QuizTranslationEntity("topic_predators", "ru", "Хищные птицы"),
        QuizTranslationEntity("topic_predators", "en", "Birds of Prey"),
        QuizTranslationEntity("topic_songbirds", "ru", "Певчие птицы"),
        QuizTranslationEntity("topic_songbirds", "en", "Songbirds"),

        QuizTranslationEntity("q1", "ru", "Какая птица питается семенами шишек?"),
        QuizTranslationEntity("q1", "en", "Which bird feeds on pine cone seeds?"),
        QuizTranslationEntity("q1_opt1", "ru", "Дятел"),
        QuizTranslationEntity("q1_opt1", "en", "Woodpecker"),
        QuizTranslationEntity("q1_opt2", "ru", "Клест"),
        QuizTranslationEntity("q1_opt2", "en", "Crossbill"),
        QuizTranslationEntity("q1_opt3", "ru", "Синица"),
        QuizTranslationEntity("q1_opt3", "en", "Tit"),
        QuizTranslationEntity("q1_opt4", "ru", "Сорока"),
        QuizTranslationEntity("q1_opt4", "en", "Magpie"),

        QuizTranslationEntity("q2", "ru", "У какой птицы хвост служит рулем?"),
        QuizTranslationEntity("q2", "en", "Which bird uses its tail as a rudder?"),
        QuizTranslationEntity("q2_opt1", "ru", "Синица"),
        QuizTranslationEntity("q2_opt1", "en", "Tit"),
        QuizTranslationEntity("q2_opt2", "ru", "Поползень"),
        QuizTranslationEntity("q2_opt2", "en", "Nuthatch"),
        QuizTranslationEntity("q2_opt3", "ru", "Дятел"),
        QuizTranslationEntity("q2_opt3", "en", "Woodpecker"),
        QuizTranslationEntity("q2_opt4", "ru", "Королек"),
        QuizTranslationEntity("q2_opt4", "en", "Kinglet"),

        QuizTranslationEntity("q3", "ru", "Какая птица охотится ночью?"),
        QuizTranslationEntity("q3", "en", "Which bird hunts at night?"),
        QuizTranslationEntity("q3_opt1", "ru", "Сова"),
        QuizTranslationEntity("q3_opt1", "en", "Owl"),
        QuizTranslationEntity("q3_opt2", "ru", "Орел"),
        QuizTranslationEntity("q3_opt2", "en", "Eagle"),
        QuizTranslationEntity("q3_opt3", "ru", "Ястреб"),
        QuizTranslationEntity("q3_opt3", "en", "Hawk"),
        QuizTranslationEntity("q3_opt4", "ru", "Сокол"),
        QuizTranslationEntity("q3_opt4", "en", "Falcon"),

        QuizTranslationEntity("q4", "ru", "Чем питаются стервятники?"),
        QuizTranslationEntity("q4", "en", "What do vultures feed on?"),
        QuizTranslationEntity("q4_opt1", "ru", "Рыбой"),
        QuizTranslationEntity("q4_opt1", "en", "Fish"),
        QuizTranslationEntity("q4_opt2", "ru", "Падалью"),
        QuizTranslationEntity("q4_opt2", "en", "Carrion"),
        QuizTranslationEntity("q4_opt3", "ru", "Грызунами"),
        QuizTranslationEntity("q4_opt3", "en", "Rodents"),
        QuizTranslationEntity("q4_opt4", "ru", "Насекомыми"),
        QuizTranslationEntity("q4_opt4", "en", "Insects"),

        QuizTranslationEntity("q5", "ru", "Какая певчая птица символизирует весну?"),
        QuizTranslationEntity("q5", "en", "Which songbird symbolizes spring?"),
        QuizTranslationEntity("q5_opt1", "ru", "Соловей"),
        QuizTranslationEntity("q5_opt1", "en", "Nightingale"),
        QuizTranslationEntity("q5_opt2", "ru", "Дрозд"),
        QuizTranslationEntity("q5_opt2", "en", "Thrush"),
        QuizTranslationEntity("q5_opt3", "ru", "Жаворонок"),
        QuizTranslationEntity("q5_opt3", "en", "Lark"),
        QuizTranslationEntity("q5_opt4", "ru", "Скворец"),
        QuizTranslationEntity("q5_opt4", "en", "Starling"),

        QuizTranslationEntity("q6", "ru", "У какой певчей птицы желтая грудка?"),
        QuizTranslationEntity("q6", "en", "Which songbird has a yellow breast?"),
        QuizTranslationEntity("q6_opt1", "ru", "Снегирь"),
        QuizTranslationEntity("q6_opt1", "en", "Bullfinch"),
        QuizTranslationEntity("q6_opt2", "ru", "Синица"),
        QuizTranslationEntity("q6_opt2", "en", "Tit"),
        QuizTranslationEntity("q6_opt3", "ru", "Свиристель"),
        QuizTranslationEntity("q6_opt3", "en", "Waxwing"),
        QuizTranslationEntity("q6_opt4", "ru", "Воробей"),
        QuizTranslationEntity("q6_opt4", "en", "Sparrow")
    )
}
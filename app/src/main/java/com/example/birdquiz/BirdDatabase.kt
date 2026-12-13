package com.example.birdquiz

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "birds")
data class BirdEntity(
    @PrimaryKey val id: Int,
    val imageResId: Int,
    val englishName: String
)

@Entity(
    tableName = "bird_translations",
    primaryKeys = ["birdId", "langCode"]
)
data class BirdTranslationEntity(
    val birdId: Int,
    val langCode: String,
    val name: String,
    val description: String
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val birdId: Int
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val birdId: Int,
    val text: String
)

data class LocalizedBird(
    val id: Int,
    val imageResId: Int,
    val englishName: String,
    val name: String,
    val description: String,
    val isFavorite: Boolean
)

@Entity(tableName = "quiz_topics")
data class QuizTopicEntity(
    @PrimaryKey val id: Int,
    val titleKey: String
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: Int,
    val topicId: Int,
    val questionKey: String,
    val correctAnswerIndex: Int,
    val opt1Key: String,
    val opt2Key: String,
    val opt3Key: String,
    val opt4Key: String
)

@Entity(tableName = "quiz_translations", primaryKeys = ["key", "langCode"])
data class QuizTranslationEntity(
    val key: String,
    val langCode: String,
    val text: String
)

data class LocalizedQuizQuestion(
    val id: Int,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

data class LocalizedQuizTopic(
    val id: Int,
    val title: String
)

@Dao
interface BirdDao {
    @Query("""
        SELECT b.id, b.imageResId, b.englishName, 
               COALESCE(t.name, b.englishName) as name, 
               COALESCE(t.description, '') as description,
               CASE WHEN f.birdId IS NOT NULL THEN 1 ELSE 0 END as isFavorite
        FROM birds b
        LEFT JOIN bird_translations t ON b.id = t.birdId AND t.langCode = :langCode
        LEFT JOIN favorites f ON b.id = f.birdId
    """)
    fun getLocalizedBirds(langCode: String): Flow<List<LocalizedBird>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirds(birds: List<BirdEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirdTranslations(translations: List<BirdTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToFavorites(favorite: FavoriteEntity)

    @Query("SELECT text FROM quiz_translations WHERE `key` = :key AND langCode = :langCode")
    suspend fun getTranslationByKey(key: String, langCode: String): String?

    @Query("DELETE FROM favorites WHERE birdId = :birdId")
    suspend fun removeFavoriteById(birdId: Int)

    @Query("SELECT COUNT(*) FROM birds")
    suspend fun getBirdCount(): Int

    @Query("SELECT * FROM notes WHERE birdId = :birdId")
    fun getNotesForBird(birdId: Int): Flow<List<NoteEntity>>

    @Insert
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("""
        SELECT t.id, COALESCE(tr.text, t.titleKey) as title
        FROM quiz_topics t
        LEFT JOIN quiz_translations tr ON t.titleKey = tr.`key` AND tr.langCode = :langCode
    """)
    fun getLocalizedTopics(langCode: String): Flow<List<LocalizedQuizTopic>>

    @Query("""
        SELECT q.id, 
               COALESCE(tr.text, 'Question') as questionText,
               q.correctAnswerIndex,
               q.opt1Key, q.opt2Key, q.opt3Key, q.opt4Key
        FROM quiz_questions q
        JOIN quiz_translations tr ON q.questionKey = tr.`key` AND tr.langCode = :langCode
        WHERE q.topicId = :topicId
    """)
    suspend fun getLocalizedQuestionsRaw(topicId: Int, langCode: String): List<LocalizedQuizQuestionRaw>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizTopics(topics: List<QuizTopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizTranslations(translations: List<QuizTranslationEntity>)

    @Query("SELECT COUNT(*) FROM quiz_topics")
    suspend fun getQuizTopicCount(): Int
}

data class LocalizedQuizQuestionRaw(
    val id: Int,
    val questionText: String,
    val correctAnswerIndex: Int,
    val opt1Key: String,
    val opt2Key: String,
    val opt3Key: String,
    val opt4Key: String
)

@Database(
    entities = [
        BirdEntity::class, BirdTranslationEntity::class, FavoriteEntity::class, NoteEntity::class,
        QuizTopicEntity::class, QuizQuestionEntity::class, QuizTranslationEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun birdDao(): BirdDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bird_database"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
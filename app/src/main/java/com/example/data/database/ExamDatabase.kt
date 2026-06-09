package com.example.data.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val school: String = "دبستان شاهد",
    val teacher: String = "مهدی سلمان پور",
    val subject: String = "علوم تجربی",
    val grade: String = "ششم ابتدایی",
    val date: String = "۱۴۰۳/۰۳/۱۲",
    val timeLimit: String = "۶۰ دقیقه",
    val templateType: String = "type2", // "type1" for 3 columns, "type2" for 2 columns
    val isFinalized: Boolean = false,
    val signatureText: String = "نظرات و امضای آموزگار:",
    val totalScore: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examId: Long,
    val questionIndex: Int, // Display order
    val text: String,
    val answer: String = "",
    val score: String = "1",
    val type: String = "custom", // "tf", "blank", "mc", "short", "long", "custom"
    val difficulty: String = "all", // "easy", "medium", "hard", "all"
    val isCustom: Boolean = true
)

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun getAllExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE id = :examId LIMIT 1")
    fun getExamByIdFlow(examId: Long): Flow<ExamEntity?>

    @Query("SELECT * FROM exams WHERE id = :examId LIMIT 1")
    suspend fun getExamById(examId: Long): ExamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Update
    suspend fun updateExam(exam: ExamEntity)

    @Query("DELETE FROM exams WHERE id = :examId")
    suspend fun deleteExamById(examId: Long)

    @Query("SELECT * FROM questions WHERE examId = :examId ORDER BY questionIndex ASC")
    fun getQuestionsByExamIdFlow(examId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE examId = :examId ORDER BY questionIndex ASC")
    suspend fun getQuestionsByExamId(examId: Long): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE examId = :examId")
    suspend fun deleteQuestionsByExamId(examId: Long)

    @Query("DELETE FROM questions WHERE id = :questionId")
    suspend fun deleteQuestionById(questionId: Long)

    @Transaction
    suspend fun duplicateExam(examId: Long, newTitle: String): Long {
        val originalExam = getExamById(examId) ?: return 0L
        val newExam = originalExam.copy(
            id = 0,
            title = newTitle,
            createdAt = System.currentTimeMillis()
        )
        val newExamId = insertExam(newExam)
        val questions = getQuestionsByExamId(examId)
        val newQuestions = questions.map { q ->
            q.copy(id = 0, examId = newExamId)
        }
        insertQuestions(newQuestions)
        return newExamId
    }
}

@Database(entities = [ExamEntity::class, QuestionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "exam_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

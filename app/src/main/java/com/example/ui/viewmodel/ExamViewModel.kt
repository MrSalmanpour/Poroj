package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.ExamEntity
import com.example.data.database.QuestionEntity
import com.example.data.repository.BankQuestion
import com.example.data.repository.ExamRepository
import com.example.data.repository.QuestionBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExamRepository

    val allExams: StateFlow<List<ExamEntity>>

    private val _selectedExamId = MutableStateFlow<Long?>(null)
    val selectedExamId = _selectedExamId.asStateFlow()

    val selectedExam: StateFlow<ExamEntity?>
    val selectedExamQuestions: StateFlow<List<QuestionEntity>>

    // Question Bank Filters
    val filterGrade = MutableStateFlow("grade6")
    val filterSubject = MutableStateFlow("science")
    val filterType = MutableStateFlow("tf")
    val filterDifficulty = MutableStateFlow("all")
    val filterPageFrom = MutableStateFlow("1")
    val filterPageTo = MutableStateFlow("200")
    val filterCount = MutableStateFlow("4")
    val filterScore = MutableStateFlow("1")
    val filterGrouping = MutableStateFlow("grouped") // "grouped" or "separate"

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ExamRepository(db.examDao())
        
        allExams = repository.allExams.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        selectedExam = _selectedExamId.flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getExamByIdFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        selectedExamQuestions = _selectedExamId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getQuestionsByExamIdFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectExam(id: Long?) {
        _selectedExamId.value = id
    }

    fun createExam(title: String, subjectText: String, gradeText: String) {
        viewModelScope.launch {
            val defaultSchool = "دستان شاهد"
            val defaultTeacher = "مهدی سلمان پور"
            val newId = repository.insertExam(
                ExamEntity(
                    title = title,
                    subject = subjectText,
                    grade = gradeText,
                    school = defaultSchool,
                    teacher = defaultTeacher
                )
            )
            // Immediately select
            selectExam(newId)
        }
    }

    fun deleteExam(id: Long) {
        viewModelScope.launch {
            repository.deleteExamById(id)
            if (_selectedExamId.value == id) {
                _selectedExamId.value = null
            }
        }
    }

    fun duplicateExam(id: Long, newTitle: String) {
        viewModelScope.launch {
            val dupId = repository.duplicateExam(id, newTitle)
            if (dupId != 0L) {
                selectExam(dupId)
            }
        }
    }

    fun updateExamHeader(
        school: String,
        teacher: String,
        subject: String,
        grade: String,
        date: String,
        timeLimit: String,
        templateType: String
    ) {
        val currentExam = selectedExam.value ?: return
        viewModelScope.launch {
            repository.updateExam(
                currentExam.copy(
                    school = school,
                    teacher = teacher,
                    subject = subject,
                    grade = grade,
                    date = date,
                    timeLimit = timeLimit,
                    templateType = templateType
                )
            )
        }
    }

    fun addBlankQuestion() {
        val examId = _selectedExamId.value ?: return
        val currentQuestions = selectedExamQuestions.value
        val index = currentQuestions.size + 1
        viewModelScope.launch {
            repository.insertQuestion(
                QuestionEntity(
                    examId = examId,
                    questionIndex = index,
                    text = "سوال عددی جدید...",
                    answer = "پاسخ جدید...",
                    score = "1",
                    type = "custom",
                    difficulty = "all",
                    isCustom = true
                )
            )
            recalculateTotalScore(examId)
        }
    }

    fun updateQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            repository.updateQuestion(question)
            recalculateTotalScore(question.examId)
        }
    }

    fun deleteQuestion(questionId: Long) {
        val examId = _selectedExamId.value ?: return
        viewModelScope.launch {
            repository.deleteQuestionById(questionId)
            // Re-order indices
            val remaining = repository.getQuestionsByExamId(examId)
            val updated = remaining.mapIndexed { i, q -> q.copy(questionIndex = i + 1) }
            repository.insertQuestions(updated)
            recalculateTotalScore(examId)
        }
    }

    fun importQuestionsFromBank() {
        val examId = _selectedExamId.value ?: return
        val grade = filterGrade.value
        val subject = filterSubject.value
        val type = filterType.value
        val pageFrom = filterPageFrom.value.toIntOrNull() ?: 1
        val pageTo = filterPageTo.value.toIntOrNull() ?: 200
        val diff = filterDifficulty.value
        val count = filterCount.value.toIntOrNull() ?: 4
        val scoreWeight = filterScore.value
        val grouping = filterGrouping.value

        viewModelScope.launch {
            val bankSubset = QuestionBank.filter(
                grade = grade,
                subject = subject,
                type = type,
                pageFrom = pageFrom,
                pageTo = pageTo,
                difficulty = diff,
                count = count
            )

            if (bankSubset.isEmpty()) return@launch

            val currentQuestions = repository.getQuestionsByExamId(examId)
            var startIndex = currentQuestions.size + 1

            if (grouping == "grouped") {
                // Combine into single row
                val prefix = when(type) {
                    "tf" -> "جملات صحیح و غلط زیر را مشخص کنید:"
                    "blank" -> "جاهای خالی را با کلمات مناسب در جدول پر کنید:"
                    "mc" -> "در سوالات گزینه‌ای زیر گزینه صحیح را برگزینید:"
                    "short" -> "به سوالات زیر پاسخ کوتاه دهید:"
                    else -> "به سوالات تشریحی پاسخ کامل دهید:"
                }
                val letters = listOf("الف", "ب", "ج", "د", "هـ", "و", "ز", "ح", "ط", "ی")
                val combinedText = StringBuilder("<b>$prefix</b><br><br>")
                val combinedAnswer = StringBuilder()

                bankSubset.forEachIndexed { i, q ->
                    val letter = letters.getOrElse(i) { "$i" }
                    combinedText.append("$letter) ${q.text}<br><br>")
                    combinedAnswer.append("<b>$letter)</b> ${q.answer}<br><br>")
                }

                repository.insertQuestion(
                    QuestionEntity(
                        examId = examId,
                        questionIndex = startIndex,
                        text = combinedText.toString(),
                        answer = combinedAnswer.toString(),
                        score = scoreWeight,
                        type = type,
                        difficulty = diff,
                        isCustom = false
                    )
                )
            } else {
                // Separate questions
                val entities = bankSubset.mapIndexed { i, q ->
                    QuestionEntity(
                        examId = examId,
                        questionIndex = startIndex + i,
                        text = q.text,
                        answer = q.answer,
                        score = scoreWeight,
                        type = type,
                        difficulty = diff,
                        isCustom = false
                    )
                }
                repository.insertQuestions(entities)
            }
            recalculateTotalScore(examId)
        }
    }

    /**
     * Swaps/replaces a specific bank question row with another random matching question from the bank
     */
    fun swapQuestionWithBank(question: QuestionEntity) {
        if (question.isCustom) return
        viewModelScope.launch {
            // Retrieve random replacement matching the criteria
            val bankSubset = QuestionBank.filter(
                grade = question.difficulty, // We stored grade or meta inside difficulty / type columns
                subject = "all", // Look broadly
                type = question.type,
                pageFrom = 1,
                pageTo = 200,
                difficulty = "all",
                count = 10
            )
            val filteredReplacements = bankSubset.filter { it.text != question.text }
            if (filteredReplacements.isNotEmpty()) {
                val replacement = filteredReplacements.random()
                repository.updateQuestion(
                    question.copy(
                        text = replacement.text,
                        answer = replacement.answer
                    )
                )
            }
        }
    }

    fun finalizeExam() {
        val exam = selectedExam.value ?: return
        viewModelScope.launch {
            val questions = repository.getQuestionsByExamId(exam.id)
            val sumOfScores = questions.sumOf { q ->
                // Remove Persian digits and parse double safely
                val normalizedStr = q.score
                    .replace("۰", "0")
                    .replace("۱", "1")
                    .replace("۲", "2")
                    .replace("۳", "3")
                    .replace("۴", "4")
                    .replace("۵", "5")
                    .replace("۶", "6")
                    .replace("۷", "7")
                    .replace("۸", "8")
                    .replace("۹", "9")
                    .trim()
                normalizedStr.toDoubleOrNull() ?: 1.0
            }
            repository.updateExam(
                exam.copy(
                    isFinalized = true,
                    totalScore = sumOfScores
                )
            )
        }
    }

    fun unfinalizeExam() {
        val exam = selectedExam.value ?: return
        viewModelScope.launch {
            repository.updateExam(exam.copy(isFinalized = false))
        }
    }

    private suspend fun recalculateTotalScore(examId: Long) {
        val exam = repository.getExamById(examId) ?: return
        if (exam.isFinalized) {
            val questions = repository.getQuestionsByExamId(examId)
            val sumOfScores = questions.sumOf { q ->
                val normalizedStr = q.score
                    .replace("۰", "0")
                    .replace("۱", "1")
                    .replace("۲", "2")
                    .replace("۳", "3")
                    .replace("۴", "4")
                    .replace("۵", "5")
                    .replace("۶", "6")
                    .replace("۷", "7")
                    .replace("۸", "8")
                    .replace("۹", "9")
                    .trim()
                normalizedStr.toDoubleOrNull() ?: 1.0
            }
            repository.updateExam(
                exam.copy(totalScore = sumOfScores)
            )
        }
    }

    suspend fun getPrintableHtml(isAnswerKey: Boolean): String {
        val id = _selectedExamId.value ?: return ""
        return repository.generatePrintableHtml(id, isAnswerKey)
    }
}

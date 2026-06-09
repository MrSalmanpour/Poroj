package com.example.data.repository

import com.example.data.database.ExamDao
import com.example.data.database.ExamEntity
import com.example.data.database.QuestionEntity
import kotlinx.coroutines.flow.Flow

class ExamRepository(private val examDao: ExamDao) {
    val allExams: Flow<List<ExamEntity>> = examDao.getAllExams()

    fun getExamByIdFlow(examId: Long): Flow<ExamEntity?> = examDao.getExamByIdFlow(examId)

    suspend fun getExamById(examId: Long): ExamEntity? = examDao.getExamById(examId)

    suspend fun insertExam(exam: ExamEntity): Long = examDao.insertExam(exam)

    suspend fun updateExam(exam: ExamEntity) = examDao.updateExam(exam)

    suspend fun deleteExamById(examId: Long) {
        examDao.deleteQuestionsByExamId(examId)
        examDao.deleteExamById(examId)
    }

    fun getQuestionsByExamIdFlow(examId: Long): Flow<List<QuestionEntity>> = 
        examDao.getQuestionsByExamIdFlow(examId)

    suspend fun getQuestionsByExamId(examId: Long): List<QuestionEntity> = 
        examDao.getQuestionsByExamId(examId)

    suspend fun insertQuestion(question: QuestionEntity): Long = examDao.insertQuestion(question)

    suspend fun insertQuestions(questions: List<QuestionEntity>) = examDao.insertQuestions(questions)

    suspend fun updateQuestion(question: QuestionEntity) = examDao.updateQuestion(question)

    suspend fun deleteQuestionsByExamId(examId: Long) = examDao.deleteQuestionsByExamId(examId)

    suspend fun deleteQuestionById(questionId: Long) = examDao.deleteQuestionById(questionId)

    suspend fun duplicateExam(examId: Long, newTitle: String): Long = 
        examDao.duplicateExam(examId, newTitle)

    /**
     * Generates HTML representing the exam sheet or answer key sheet for A4 printing
     */
    suspend fun generatePrintableHtml(examId: Long, isAnswerKey: Boolean = false): String {
        val exam = examDao.getExamById(examId) ?: return "<h1>امتحان پیدا نشد</h1>"
        val questions = examDao.getQuestionsByExamId(examId)
        
        val titleText = if (isAnswerKey) "پاسخنامه تشریحی: ${exam.title}" else exam.title
        val school = exam.school
        val teacher = exam.teacher
        val subject = exam.subject
        val grade = exam.grade
        val date = exam.date
        val timeLimit = exam.timeLimit
        val isType1 = exam.templateType == "type1"

        val stringBuilder = StringBuilder()
        stringBuilder.append("""
            <!DOCTYPE html>
            <html lang="fa" dir="rtl">
            <head>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: 'Tahoma', 'B Nazanin', Arial, sans-serif;
                        margin: 0;
                        padding: 0;
                        background: white;
                        color: black;
                        font-size: 11pt;
                        direction: rtl;
                    }
                    .a4-page {
                        width: 210mm;
                        box-sizing: border-box;
                        padding: 10mm;
                        margin: auto;
                        position: relative;
                        background: white;
                    }
                    .page-border {
                        border: 3px double #000;
                        padding: 5px;
                        height: 100%;
                        box-sizing: border-box;
                    }
                    .header-table {
                        width: 100%;
                        border-collapse: collapse;
                        border: 2px solid #000;
                        margin-bottom: 15px;
                    }
                    .header-table th {
                        border-bottom: 2px solid #000;
                        padding: 6px;
                        font-size: 13pt;
                        text-align: center;
                    }
                    .header-table td {
                        border: 1px solid #777;
                        padding: 6px;
                        font-size: 11pt;
                        width: 33.33%;
                    }
                    .header-type2 {
                        width: 100%;
                        border-collapse: collapse;
                        border: 2px solid #000;
                        margin-bottom: 15px;
                    }
                    .header-type2 th {
                        border-bottom: 2px solid #000;
                        padding: 6px;
                        font-size: 14pt;
                        text-align: center;
                    }
                    .header-type2 td {
                        padding: 4px 10px;
                        font-size: 11pt;
                        width: 50%;
                    }
                    .border-top-dashed {
                        border-top: 1px dashed #444;
                    }
                    .exam-table {
                        width: 100%;
                        border-collapse: collapse;
                        border: 2px solid #000;
                    }
                    .exam-table th {
                        border: 2px solid #000;
                        padding: 8px;
                        font-size: 11pt;
                        background-color: #f2f2f2;
                        font-weight: bold;
                        text-align: center;
                    }
                    .exam-table td {
                        border: 2px solid #000;
                        padding: 10px 8px;
                        vertical-align: top;
                        font-size: 11pt;
                        line-height: 1.8;
                    }
                    .center {
                        text-align: center;
                    }
                    .text-right {
                        text-align: right;
                    }
                    .total-row {
                        font-weight: bold;
                        font-size: 12pt;
                    }
                    .signature-box {
                        margin-top: 30px;
                        display: flex;
                        justify-content: flex-end;
                    }
                    .signature-border {
                        border: 1px dashed #000;
                        padding: 10px;
                        width: 250px;
                        min-height: 70px;
                    }
                    @media print {
                        @page {
                            size: A4 portrait;
                            margin: 0;
                        }
                        body {
                            margin: 0;
                            padding: 0;
                        }
                        .a4-page {
                            width: 210mm;
                            height: 297mm;
                            padding: 10mm;
                            page-break-after: always;
                            box-sizing: border-box;
                        }
                    }
                </style>
            </head>
            <body>
                <div class="a4-page">
                    <div class="page-border">
        """.trimIndent())

        // Header Structure
        if (isType1) {
            stringBuilder.append("""
                <table class="header-table">
                    <thead>
                        <tr>
                            <th colspan="3">به نام هستی بخش یکتا<br><span style="font-size:10pt; font-weight:normal;">{ ز گهواره تا گور دانش بجوی }</span></th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td><b>مدرسه:</b> $school<br><b>نام آموزگار:</b> $teacher</td>
                            <td><b>نام درس:</b> $subject<br><b>پایه:</b> $grade</td>
                            <td><b>مدت امتحان:</b> $timeLimit<br><b>تاریخ:</b> $date</td>
                        </tr>
                        <tr>
                            <td colspan="3" style="text-align:right;"><b>نام و نام خانوادگی دانش‌آموز:</b> ..............................................................</td>
                        </tr>
                    </tbody>
                </table>
            """.trimIndent())
        } else {
            stringBuilder.append("""
                <table class="header-type2">
                    <thead>
                        <tr>
                            <th colspan="2">به نام هستی بخش یکتا<br><span style="font-size: 9pt; font-weight:normal; position:absolute; left:20mm;">تاریخ: $date</span></th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td><b>مدرسه:</b> $school<br><b>نام درس:</b> $subject</td>
                            <td><b>آموزگار:</b> $teacher<br><b>پایه تحصیلی:</b> $grade</td>
                        </tr>
                        <tr class="border-top-dashed">
                            <td colspan="2"><b>نام و نام خانوادگی دانش‌آموز:</b> .............................................................. &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; <b>مدت آزمون:</b> $timeLimit</td>
                        </tr>
                    </tbody>
                </table>
            """.trimIndent())
        }

        // Exam Content Table
        stringBuilder.append("""
            <table class="exam-table">
                <thead>
                    <tr>
                        <th style="width: 8%;">ردیف</th>
                        <th style="width: 82%; text-align: right;">${if (isAnswerKey) "شرح سوال و پاسخ تشریحی" else "شرح سوال و پاسخ"}</th>
                        <th style="width: 10%;">بارم</th>
                    </tr>
                </thead>
                <tbody>
        """.trimIndent())

        questions.forEachIndexed { i, q ->
            val num = i + 1
            val content = if (isAnswerKey) {
                """
                    <div><b>${q.text}</b></div>
                    <div style="background-color: #f7f7f7; border: 1px dotted #ccc; padding: 6px; margin-top: 5px; font-style: italic; font-size: 10pt;">
                        <b>پاسخ صحیح:</b> ${q.answer.ifEmpty { "پاسخی در سیستم ثبت نشده است." }}
                    </div>
                """.trimIndent()
            } else {
                q.text.replace("\n", "<br>")
            }
            stringBuilder.append("""
                <tr>
                    <td class="center"><b>$num</b></td>
                    <td class="text-right">$content</td>
                    <td class="center">${q.score}</td>
                </tr>
            """.trimIndent())
        }

        if (exam.isFinalized) {
            stringBuilder.append("""
                <tr class="total-row">
                    <td colspan="2" class="center">موفق و پیروز باشید</td>
                    <td class="center">${exam.totalScore}</td>
                </tr>
            """.trimIndent())
        }

        stringBuilder.append("""
                </tbody>
            </table>
        """.trimIndent())

        if (exam.isFinalized) {
            stringBuilder.append("""
                <div class="signature-box">
                    <div class="signature-border">
                        <b>${exam.signatureText}</b>
                    </div>
                </div>
            """.trimIndent())
        }

        stringBuilder.append("""
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent())

        return stringBuilder.toString()
    }
}

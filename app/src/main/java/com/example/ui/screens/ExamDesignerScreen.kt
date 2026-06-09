package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.database.ExamEntity
import com.example.data.database.QuestionEntity
import com.example.ui.util.PrintUtils
import com.example.ui.viewmodel.ExamViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamDesignerScreen(
    viewModel: ExamViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val exam by viewModel.selectedExam.collectAsState()
    val questions by viewModel.selectedExamQuestions.collectAsState()

    var showHeaderDialog by remember { mutableStateOf(false) }
    var showBankDialog by remember { mutableStateOf(false) }
    var editQuestionTarget by remember { mutableStateOf<QuestionEntity?>(null) }
    var showPrintDialog by remember { mutableStateOf(false) }

    if (exam == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentExam = exam!!

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "ویرایش آزمون: ${currentExam.title}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { showHeaderDialog = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "تنظیمات سربرگ")
                        }
                        IconButton(onClick = { showPrintDialog = true }) {
                            Icon(Icons.Default.Print, contentDescription = "خروجی چاپی و PDF")
                        }
                    }
                )
            },
            bottomBar = {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showBankDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("بانک سوال", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.addBlankQuestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("سطر خالی", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (currentExam.isFinalized) {
                                    viewModel.unfinalizeExam()
                                    Toast.makeText(context, "آزمون مجدداً قابل ویرایش است", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.finalizeExam()
                                    Toast.makeText(context, "طرح امتحان نهایی شد و نمرات جمع گردید", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentExam.isFinalized) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                if (currentExam.isFinalized) Icons.Default.LockOpen else Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                if (currentExam.isFinalized) "بازنویسی" else "اتمام امتحان",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFE0E4E8)) // Cozy desktop workspace grey
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp, bottom = 120.dp, start = 12.dp, end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        // A4 Sheet Simulator Card
                        Card(
                            modifier = Modifier
                                .widthIn(max = 800.dp)
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            shape = RoundedCornerShape(2.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            // double borders
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .border(BorderStroke(3.dp, Color.Black), RectangleShape)
                                    .padding(3.dp)
                                    .border(BorderStroke(1.dp, Color.Black), RectangleShape)
                                    .padding(16.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Header Box
                                    ExamHeaderSection(
                                        exam = currentExam,
                                        onEditClick = { showHeaderDialog = true }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Questions Table Header
                                    QuestionsTableHeader()

                                    // Questions Items
                                    if (questions.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                                .border(BorderStroke(1.6.dp, Color.Black)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "هیچ سوالی یافت نشد.\nبرای افزودن ردیف از پایین دکمه «سطر خالی» یا «بانک سوال» را لمس کنید.",
                                                textAlign = TextAlign.Center,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    } else {
                                        questions.forEachIndexed { idx, q ->
                                            QuestionTableRowComponent(
                                                index = idx + 1,
                                                question = q,
                                                isFinalized = currentExam.isFinalized,
                                                onEdit = { editQuestionTarget = q },
                                                onDelete = { viewModel.deleteQuestion(q.id) },
                                                onSwap = { viewModel.swapQuestionWithBank(q) }
                                            )
                                        }
                                    }

                                    // Total score row and teacher comments (only if finalized)
                                    if (currentExam.isFinalized) {
                                        TotalScoreAndSignatureRow(exam = currentExam)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialogs ---

        // Header Settings Dialog
        if (showHeaderDialog) {
            HeaderSettingsDialog(
                exam = currentExam,
                onDismiss = { showHeaderDialog = false },
                onSave = { school, teacher, subject, grade, date, timeLimit, templateType ->
                    viewModel.updateExamHeader(school, teacher, subject, grade, date, timeLimit, templateType)
                    showHeaderDialog = false
                }
            )
        }

        // Smart Question Bank Dialog
        if (showBankDialog) {
            QuestionBankDialog(
                viewModel = viewModel,
                onDismiss = { showBankDialog = false },
                onConfirm = {
                    viewModel.importQuestionsFromBank()
                    showBankDialog = false
                }
            )
        }

        // Inline Question EditorDialog
        editQuestionTarget?.let { q ->
            var textState by remember { mutableStateOf(q.text) }
            var scoreState by remember { mutableStateOf(q.score) }
            var answerState by remember { mutableStateOf(q.answer) }

            Dialog(onDismissRequest = { editQuestionTarget = null }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("ویرایش ردیف سوال ${q.questionIndex}", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        OutlinedTextField(
                            value = textState,
                            onValueChange = { textState = it },
                            label = { Text("متن سوال") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = scoreState,
                                onValueChange = { scoreState = it },
                                label = { Text("بارم/نمره") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = answerState,
                            onValueChange = { answerState = it },
                            label = { Text("پاسخ تشریحی (جهت پاسخنامه)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(onClick = { editQuestionTarget = null }) {
                                Text("انصراف")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                viewModel.updateQuestion(
                                    q.copy(
                                        text = textState,
                                        score = scoreState,
                                        answer = answerState
                                    )
                                )
                                editQuestionTarget = null
                            }) {
                                Text("ثبت تغییرات")
                            }
                        }
                    }
                }
            }
        }

        // Export Print Sheet dialog
        if (showPrintDialog) {
            AlertDialog(
                onDismissRequest = { showPrintDialog = false },
                title = { Text("تهیه برگه چاپی و PDF", fontWeight = FontWeight.Bold) },
                text = { Text("نوع سندی که مایل به دریافت و چاپ آن هستید را مشخص نمایید:") },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val html = viewModel.getPrintableHtml(isAnswerKey = false)
                                PrintUtils.printHtml(context, html, "Exam-${currentExam.title}")
                                showPrintDialog = false
                            }
                        }
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("چاپ برگه سوالات")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                val html = viewModel.getPrintableHtml(isAnswerKey = true)
                                PrintUtils.printHtml(context, html, "AnswerKey-${currentExam.title}")
                                showPrintDialog = false
                            }
                        }
                    ) {
                        Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("چاپ پاسخنامه تشریحی")
                    }
                }
            )
        }
    }
}

@Composable
fun ExamHeaderSection(
    exam: ExamEntity,
    onEditClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditClick() }
            .border(BorderStroke(2.dp, Color.Black), RectangleShape)
    ) {
        if (exam.templateType == "type1") {
            // Three Column Design Header
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Text(
                    text = "به نام هستی بخش یکتا",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "« ز گهواره تا گور دانش بجوی »",
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                )
                
                Row(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, Color.Black))) {
                    Column(modifier = Modifier.weight(1f).border(BorderStroke(0.5.dp, Color.Black)).padding(6.dp)) {
                        Text("مدرسه: ${exam.school}", fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("دبیر: ${exam.teacher}", fontSize = 11.sp)
                    }
                    Column(modifier = Modifier.weight(1f).border(BorderStroke(0.5.dp, Color.Black)).padding(6.dp)) {
                        Text("نام درس: ${exam.subject}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("پایه تحصیلی: ${exam.grade}", fontSize = 11.sp)
                    }
                    Column(modifier = Modifier.weight(1f).border(BorderStroke(0.5.dp, Color.Black)).padding(6.dp)) {
                        Text("مدت زمان: ${exam.timeLimit}", fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("تاریخ: ${exam.date}", fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "نام و نام خانوادگی دانش‌آموز: ..............................................................",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            // Two Column Elementary Header
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تاریخ: ${exam.date}", fontSize = 10.sp)
                    Text("به نام هستی بخش یکتا", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("مدت آزمون: ${exam.timeLimit}", fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("<b>درس:</b> ${exam.subject}".toHtml(), fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("<b>مدرس:</b> ${exam.teacher}".toHtml(), fontSize = 11.sp, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("<b>مدرسه:</b> ${exam.school}".toHtml(), fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("<b>پایه تحصیلی:</b> ${exam.grade}".toHtml(), fontSize = 11.sp, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "نام و نام خانوادگی دانش‌آموز: ............................................................................ ",
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun QuestionsTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(2.dp, Color.Black), RectangleShape)
            .background(Color(0xFFF2F2F2))
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "ردیف",
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.width(50.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = "شــــــــرح ســــــــوال و پاســــــــخ",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
        Text(
            text = "بارم",
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.width(60.dp)
        )
    }
}

@Composable
fun QuestionTableRowComponent(
    index: Int,
    question: QuestionEntity,
    isFinalized: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSwap: () -> Unit
) {
    var expandedActions by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, Color.Black), RectangleShape)
            .clickable { if (!isFinalized) expandedActions = !expandedActions }
            .background(if (expandedActions) Color(0xFFF0F7FF) else Color.White)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Item No
        Column(
            modifier = Modifier.width(50.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$index",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        // Question Details
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = question.text.toHtml(),
                fontSize = 12.sp,
                lineHeight = 22.sp,
                color = Color.Black
            )

            if (expandedActions && !isFinalized) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("ویرایش", fontSize = 11.sp)
                    }

                    if (!question.isCustom) {
                        Button(
                            onClick = onSwap,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("جایگزینی", fontSize = 11.sp)
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف سوال", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Assigned score/weight
        Column(
            modifier = Modifier.width(60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = question.score,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TotalScoreAndSignatureRow(
    exam: ExamEntity
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, Color.Black), RectangleShape)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "جمع کل",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.width(50.dp)
            )
            Text(
                text = "موفـق و پیروز باشید",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${exam.totalScore}",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.width(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .border(BorderStroke(1.dp, Color.Black), RectangleShape)
                    .width(260.dp)
                    .padding(10.dp)
            ) {
                Text(
                    text = "${exam.signatureText}\n\n",
                    fontSize = 11.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun HeaderSettingsDialog(
    exam: ExamEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var school by remember { mutableStateOf(exam.school) }
    var teacher by remember { mutableStateOf(exam.teacher) }
    var subject by remember { mutableStateOf(exam.subject) }
    var grade by remember { mutableStateOf(exam.grade) }
    var date by remember { mutableStateOf(exam.date) }
    var timeLimit by remember { mutableStateOf(exam.timeLimit) }
    var templateType by remember { mutableStateOf(exam.templateType) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("تنظیمات سربرگ برگه A4", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(value = school, onValueChange = { school = it }, label = { Text("نام مدرسه") })
                OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("نام آموزگار/دبیر") })
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("نام درس") })
                OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("پایه مربوطه") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("تاریخ امتحان") })
                OutlinedTextField(value = timeLimit, onValueChange = { timeLimit = it }, label = { Text("مدت زمان امتحان") })

                Text("قالب سربرگ:")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { templateType = "type2" }
                    ) {
                        RadioButton(selected = templateType == "type2", onClick = { templateType = "type2" })
                        Text("قالب ۲ ستونه (ابتدایی)")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { templateType = "type1" }
                    ) {
                        RadioButton(selected = templateType == "type1", onClick = { templateType = "type1" })
                        Text("قالب ۳ ستونه (دبیرستان)")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    TextButton(onClick = onDismiss) { Text("انصراف") }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(onClick = { onSave(school, teacher, subject, grade, date, timeLimit, templateType) }) {
                        Text("ثبت تغییرات")
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionBankDialog(
    viewModel: ExamViewModel,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val filterGrade by viewModel.filterGrade.collectAsState()
    val filterSubject by viewModel.filterSubject.collectAsState()
    val filterType by viewModel.filterType.collectAsState()
    val filterDifficulty by viewModel.filterDifficulty.collectAsState()
    val filterPageFrom by viewModel.filterPageFrom.collectAsState()
    val filterPageTo by viewModel.filterPageTo.collectAsState()
    val filterCount by viewModel.filterCount.collectAsState()
    val filterScore by viewModel.filterScore.collectAsState()
    val filterGrouping by viewModel.filterGrouping.collectAsState()

    var gradeExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    val gradeKeys = listOf("grade1" to "پایه اول", "grade2" to "پایه دوم", "grade3" to "پایه سوم", "grade4" to "پایه چهارم", "grade5" to "پایه پنجم", "grade6" to "پایه ششم")
    val subjectKeys = listOf("science" to "علوم تجربی", "math" to "ریاضی", "farsi" to "فارسی", "dictation" to "املا و نگارش", "social" to "مطالعات اجتماعی", "gifts" to "هدیه‌های آسمان", "quran" to "آموزش قرآن")
    val typeKeys = listOf("tf" to "صحیح / غلط", "blank" to "جای خالی", "mc" to "چهار گزینه‌ای", "short" to "پاسخ کوتاه", "long" to "تشریحی (بلند)")
    val diffKeys = listOf("all" to "همه", "easy" to "آسان", "medium" to "متوسط", "hard" to "سخت")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("بانک سوالات هوشمند و درسنامه تحصیلی", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                // Grade Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = gradeKeys.find { it.first == filterGrade }?.second ?: filterGrade,
                        onValueChange = {},
                        label = { Text("پایه به عنوان منبع") },
                        readOnly = true,
                        trailingIcon = { IconButton(onClick = { gradeExpanded = !gradeExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }},
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(expanded = gradeExpanded, onDismissRequest = { gradeExpanded = false }) {
                        gradeKeys.forEach { (k, v) ->
                            DropdownMenuItem(text = { Text(v) }, onClick = {
                                viewModel.filterGrade.value = k
                                gradeExpanded = false
                            })
                        }
                    }
                }

                // Subject Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = subjectKeys.find { it.first == filterSubject }?.second ?: filterSubject,
                        onValueChange = {},
                        label = { Text("نام درس (سرفصل)") },
                        readOnly = true,
                        trailingIcon = { IconButton(onClick = { subjectExpanded = !subjectExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }},
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(expanded = subjectExpanded, onDismissRequest = { subjectExpanded = false }) {
                        subjectKeys.forEach { (k, v) ->
                            DropdownMenuItem(text = { Text(v) }, onClick = {
                                viewModel.filterSubject.value = k
                                subjectExpanded = false
                            })
                        }
                    }
                }

                // Page Span Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = filterPageFrom,
                        onValueChange = { viewModel.filterPageFrom.value = it },
                        label = { Text("از صفحه") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = filterPageTo,
                        onValueChange = { viewModel.filterPageTo.value = it },
                        label = { Text("تا صفحه") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Type & Difficulty Span Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = typeKeys.find { it.first == filterType }?.second ?: filterType,
                            onValueChange = {},
                            label = { Text("نوع سوال") },
                            readOnly = true,
                            trailingIcon = { IconButton(onClick = { typeExpanded = !typeExpanded }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }},
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            typeKeys.forEach { (k, v) ->
                                DropdownMenuItem(text = { Text(v) }, onClick = {
                                    viewModel.filterType.value = k
                                    typeExpanded = false
                                })
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = diffKeys.find { it.first == filterDifficulty }?.second ?: filterDifficulty,
                            onValueChange = {},
                            label = { Text("سطح دشواری") },
                            readOnly = true,
                            trailingIcon = { IconButton(onClick = { difficultyExpanded = !difficultyExpanded }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }},
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(expanded = difficultyExpanded, onDismissRequest = { difficultyExpanded = false }) {
                            diffKeys.forEach { (k, v) ->
                                DropdownMenuItem(text = { Text(v) }, onClick = {
                                    viewModel.filterDifficulty.value = k
                                    difficultyExpanded = false
                                })
                            }
                        }
                    }
                }

                // Count & Custom Score Block
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = filterCount,
                        onValueChange = { viewModel.filterCount.value = it },
                        label = { Text("تعداد سوال جهت استخراج") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = filterScore,
                        onValueChange = { viewModel.filterScore.value = it },
                        label = { Text("بارم نمره هر سوال") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // How to insert (group or separate)
                Text("نحوه درج سوالات استخراج شده:")
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.filterGrouping.value = "grouped" }
                    ) {
                        RadioButton(selected = filterGrouping == "grouped", onClick = { viewModel.filterGrouping.value = "grouped" })
                        Text("گروه بندی در یک ردیف", fontSize = 12.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.filterGrouping.value = "separate" }
                    ) {
                        RadioButton(selected = filterGrouping == "separate", onClick = { viewModel.filterGrouping.value = "separate" })
                        Text("تفکیک مستقل در ردیف های مجزا", fontSize = 12.sp)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    TextButton(onClick = onDismiss) { Text("انصراف") }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(onClick = onConfirm) {
                        Text("استخراج و درج در برگه")
                    }
                }
            }
        }
    }
}

// Support extension properties
fun String.toHtml(): String {
    // Basic formatting replacement
    return this.replace("<b>", "").replace("</b>", "").trim()
}

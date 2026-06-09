package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ExamEntity
import com.example.ui.viewmodel.ExamViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExamsHomeScreen(
    viewModel: ExamViewModel,
    onOpenExam: (Long) -> Unit
) {
    val exams by viewModel.allExams.collectAsState()
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmId by remember { mutableStateOf<Long?>(null) }
    var showDuplicateDialogId by remember { mutableStateOf<Long?>(null) }
    
    var searchKeyword by remember { mutableStateOf("") }

    val filteredExams = remember(exams, searchKeyword) {
        if (searchKeyword.isBlank()) {
            exams
        } else {
            exams.filter { 
                it.title.contains(searchKeyword, ignoreCase = true) ||
                it.subject.contains(searchKeyword, ignoreCase = true) ||
                it.school.contains(searchKeyword, ignoreCase = true)
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "طراح آزمون هوشمند",
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "ایجاد آزمون جدید")
                        }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("آزمون جدید", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                // Search bar
                OutlinedTextField(
                    value = searchKeyword,
                    onValueChange = { searchKeyword = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("جستجو در بین آزمون‌ها...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchKeyword.isNotEmpty()) {
                            IconButton(onClick = { searchKeyword = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                if (filteredExams.isEmpty()) {
                    // Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryBooks,
                            contentDescription = null,
                            modifier = Modifier.size(96.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchKeyword.isEmpty()) "هیچ آزمونی طراحی نکرده‌اید" else "موردی یافت نشد",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchKeyword.isEmpty()) "برای شروع، دکمه «آزمون جدید» را لمس کنید" else "عبارت دیگری را جستجو کنید",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(filteredExams, key = { it.id }) { exam ->
                            ExamCard(
                                exam = exam,
                                onOpen = { onOpenExam(exam.id) },
                                onDelete = { showDeleteConfirmId = exam.id },
                                onDuplicate = { showDuplicateDialogId = exam.id }
                            )
                        }
                    }
                }
            }
        }

        // Dialogs
        if (showCreateDialog) {
            CreateExamDialog(
                onDismiss = { showCreateDialog = false },
                onConfirm = { title, course, grade ->
                    viewModel.createExam(title, course, grade)
                    showCreateDialog = false
                }
            )
        }

        showDeleteConfirmId?.let { examId ->
            val exam = exams.find { it.id == examId }
            AlertDialog(
                onDismissRequest = { showDeleteConfirmId = null },
                icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("حذف آزمون", fontWeight = FontWeight.Bold) },
                text = { Text("آیا مطمئن هستید که آزمون «${exam?.title ?: ""}» و تمامی سوالات آن برای همیشه حذف گردند؟ این عمل غیرقابل بازگشت است.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteExam(examId)
                            showDeleteConfirmId = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("بله، حذف شود", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmId = null }) {
                        Text("انصراف")
                    }
                }
            )
        }

        showDuplicateDialogId?.let { examId ->
            val exam = exams.find { it.id == examId }
            var dupTitle by remember { mutableStateOf("${exam?.title ?: ""} - کپی") }
            AlertDialog(
                onDismissRequest = { showDuplicateDialogId = null },
                title = { Text("کپی‌برداری از آزمون", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("یک عنوان برای نسخه کپی شده وارد کنید:")
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = dupTitle,
                            onValueChange = { dupTitle = it },
                            placeholder = { Text("مثال: آزمون نوبت دوم عربی") }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.duplicateExam(examId, dupTitle)
                            showDuplicateDialogId = null
                        }
                    ) {
                        Text("ایجاد نسخه کپی", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDuplicateDialogId = null }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExamCard(
    exam: ExamEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onOpen,
                onLongClick = onDuplicate
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exam.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${exam.grade} • ${exam.subject}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
                
                if (exam.isFinalized) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("نهایی شده") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "تاریخ: ${exam.date}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "مدرسه: ${exam.school}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onDuplicate, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "کپی برداری")
                    }
                    IconButton(onClick = onDelete, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف")
                    }
                    IconButton(onClick = onOpen, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
                        Icon(Icons.Default.Edit, contentDescription = "ویرایش")
                    }
                }
            }
        }
    }
}

@Composable
fun CreateExamDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subjectText by remember { mutableStateOf("علوم تجربی") }
    var gradeText by remember { mutableStateOf("ششم ابتدایی") }

    val gradingList = listOf("اول ابتدایی", "دوم ابتدایی", "سوم ابتدایی", "چهارم ابتدایی", "پنجم ابتدایی", "ششم ابتدایی")
    val subjectList = listOf("علوم تجربی", "ریاضی", "فارسی بخوانیم", "املا و نگارش", "مطالعات اجتماعی", "هدیه‌های آسمان", "آموزش قرآن")

    var gradeExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ایجاد طرح امتحان جدید", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان آزمون") },
                    placeholder = { Text("مثال: آزمون مستمر فروردین") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Grade Input
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = gradeText,
                        onValueChange = {},
                        label = { Text("پایه مربوطه") },
                        readOnly = true,
                        trailingIcon = { IconButton(onClick = { gradeExpanded = !gradeExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }},
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = gradeExpanded,
                        onDismissRequest = { gradeExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        gradingList.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g) },
                                onClick = {
                                    gradeText = g
                                    gradeExpanded = false
                                }
                            )
                        }
                    }
                }

                // Subject Input
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = subjectText,
                        onValueChange = { subjectText = it },
                        label = { Text("درس") },
                        trailingIcon = { IconButton(onClick = { subjectExpanded = !subjectExpanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }},
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        subjectList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    subjectText = s
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, subjectText, gradeText)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("ایجاد آزمون", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

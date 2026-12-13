package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.DepartmentCatalog
import com.example.domain.NuGradingEngine
import com.example.i18n.UiStrings
import com.example.model.AppLanguage
import com.example.model.CourseEntry
import com.example.model.NuDepartment
import com.example.model.NuGrade
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("language_toggle_pill"),
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Translate,
                contentDescription = "Language",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(start = 8.dp, end = 4.dp)
                    .size(16.dp)
            )
            LanguageChipItem(
                label = "বাংলা",
                selected = language == AppLanguage.BANGLA,
                onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                testTag = "lang_bangla_btn"
            )
            LanguageChipItem(
                label = "EN",
                selected = language == AppLanguage.ENGLISH,
                onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                testTag = "lang_english_btn"
            )
        }
    }
}

@Composable
private fun LanguageChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradePillSelector(
    selectedGradeCode: String,
    onSelectGrade: (NuGrade?) -> Unit,
    clearLabel: String,
    showClear: Boolean = true
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NuGrade.entries.forEach { grade ->
            val isSelected = selectedGradeCode.equals(grade.code, ignoreCase = true)
            val containerColor = when {
                isSelected && grade.isFail -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                grade.isFail -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val contentColor = when {
                isSelected && grade.isFail -> MaterialTheme.colorScheme.onError
                isSelected -> MaterialTheme.colorScheme.onPrimary
                grade.isFail -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("grade_pill_${grade.code}")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectGrade(grade) },
                shape = RoundedCornerShape(12.dp),
                color = containerColor,
                border = if (isSelected) null else BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = grade.code,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = NuGradingEngine.formatDecimal(grade.point),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = contentColor.copy(alpha = 0.85f)
                    )
                }
            }
        }
        if (showClear && selectedGradeCode.isNotBlank()) {
            OutlinedButton(
                onClick = { onSelectGrade(null) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("clear_grade_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(clearLabel)
            }
        }
    }
}

@Composable
fun DepartmentPickerDialog(
    strings: UiStrings,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirmDepartment: (department: NuDepartment, profileName: String, sessionLabel: String) -> Unit
) {
    var selectedFacultyId by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf<NuDepartment?>(null) }
    var profileName by remember { mutableStateOf("") }
    var sessionLabel by remember { mutableStateOf("") }

    val filteredDepts = remember(selectedFacultyId, searchQuery) {
        DepartmentCatalog.departments.filter { dept ->
            val matchesFaculty = selectedFacultyId == "all" || dept.facultyId == selectedFacultyId
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                dept.nameEn.contains(q, ignoreCase = true) ||
                dept.nameBn.contains(q, ignoreCase = true) ||
                dept.degreeCode.contains(q, ignoreCase = true)
            matchesFaculty && matchesQuery
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.selectDepartmentTitle,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel)
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchDepartmentHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("department_search_input")
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFacultyId == "all",
                            onClick = { selectedFacultyId = "all" },
                            label = { Text(strings.allFaculties) }
                        )
                    }
                    items(DepartmentCatalog.faculties) { faculty ->
                        FilterChip(
                            selected = selectedFacultyId == faculty.id,
                            onClick = { selectedFacultyId = faculty.id },
                            label = {
                                Text(if (language == AppLanguage.BANGLA) faculty.nameBn else faculty.nameEn)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(min = 180.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredDepts, key = { it.id }) { dept ->
                        val isChosen = selectedDept?.id == dept.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dept_item_${dept.id}")
                                .clickable {
                                    selectedDept = dept
                                    if (profileName.isBlank()) {
                                        profileName = "${dept.degreeCode} • ${
                                            if (language == AppLanguage.BANGLA) dept.nameBn else dept.nameEn
                                        }"
                                    }
                                },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            ),
                            border = if (isChosen) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (language == AppLanguage.BANGLA) dept.nameBn else dept.nameEn,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${dept.degreeCode} • ${dept.yearCredits.sum()} Cr (${dept.yearCredits.joinToString("/")})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedDept != null) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = profileName,
                        onValueChange = { profileName = it.take(80) },
                        label = { Text(strings.profileNameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sessionLabel,
                        onValueChange = { sessionLabel = it.take(40) },
                        label = { Text(strings.sessionLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_label_input")
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            selectedDept?.let { dept ->
                                onConfirmDepartment(dept, profileName, sessionLabel)
                            }
                        },
                        enabled = selectedDept != null,
                        modifier = Modifier.testTag("confirm_department_button")
                    ) {
                        Text(strings.createProfileAction)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseEditorDialog(
    strings: UiStrings,
    language: AppLanguage,
    initialCourse: CourseEntry?,
    yearNumber: Int,
    onDismiss: () -> Unit,
    onSaveCourse: (CourseEntry) -> Unit,
    onDeleteCourse: (() -> Unit)? = null
) {
    var paperCode by remember { mutableStateOf(initialCourse?.paperCode ?: "") }
    var title by remember {
        mutableStateOf(
            if (initialCourse == null) ""
            else if (language == AppLanguage.BANGLA && initialCourse.titleBn.isNotBlank()) initialCourse.titleBn
            else initialCourse.titleEn
        )
    }
    var creditText by remember {
        mutableStateOf(NuGradingEngine.formatCompactNumber(initialCourse?.credit ?: 4.0))
    }
    var selectedGradeCode by remember { mutableStateOf(initialCourse?.letterGrade ?: "") }
    var marksText by remember { mutableStateOf(initialCourse?.marksPercent?.toString() ?: "") }

    val creditPresets = listOf(1.0, 1.5, 2.0, 3.0, 4.0, 6.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialCourse == null) strings.addCourse else strings.editCourse)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = paperCode,
                    onValueChange = { paperCode = it.take(20) },
                    label = { Text(strings.paperCodeLabel) },
                    placeholder = { Text("2${yearNumber}1001") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_code_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(strings.courseTitleLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_title_input")
                )

                Text(strings.creditLabel, style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    creditPresets.forEach { preset ->
                        val presetStr = NuGradingEngine.formatCompactNumber(preset)
                        FilterChip(
                            selected = creditText == presetStr,
                            onClick = { creditText = presetStr },
                            label = { Text(presetStr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = creditText,
                    onValueChange = { creditText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text(strings.creditLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_credit_input")
                )

                Text(strings.gradeOrMarksLabel, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = marksText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        marksText = digits
                        val num = digits.toIntOrNull()
                        if (num != null) {
                            selectedGradeCode = NuGrade.fromMarksPercent(num).code
                        }
                    },
                    label = { Text(strings.marksHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_marks_input")
                )

                GradePillSelector(
                    selectedGradeCode = selectedGradeCode,
                    onSelectGrade = { grade ->
                        selectedGradeCode = grade?.code ?: ""
                        marksText = ""
                    },
                    clearLabel = strings.clearGrade
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val credit = creditText.toDoubleOrNull()?.coerceIn(0.5, 20.0) ?: 4.0
                    val cleanTitle = title.trim().ifBlank {
                        if (paperCode.isNotBlank()) "Paper ${paperCode.trim()}" else "Course"
                    }
                    val course = CourseEntry(
                        courseId = initialCourse?.courseId?.ifBlank { null }
                            ?: "c_${System.currentTimeMillis()}",
                        paperCode = paperCode.trim().ifBlank { "NU-${yearNumber}00" },
                        titleEn = if (language == AppLanguage.ENGLISH || initialCourse == null) cleanTitle else initialCourse.titleEn.ifBlank { cleanTitle },
                        titleBn = if (language == AppLanguage.BANGLA || initialCourse == null) cleanTitle else initialCourse.titleBn.ifBlank { cleanTitle },
                        credit = credit,
                        letterGrade = selectedGradeCode,
                        marksPercent = marksText.toIntOrNull()?.coerceIn(0, 100)
                    )
                    onSaveCourse(course)
                },
                modifier = Modifier.testTag("save_course_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            Row {
                if (onDeleteCourse != null) {
                    TextButton(
                        onClick = onDeleteCourse,
                        modifier = Modifier.testTag("delete_course_button")
                    ) {
                        Text(strings.delete, color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel)
                }
            }
        }
    )
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.NuGradingEngine
import com.example.i18n.UiStrings
import com.example.model.AcademicYearEntry
import com.example.model.AppLanguage
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import com.example.model.NuGrade
import com.example.ui.components.CourseEditorDialog
import com.example.ui.components.GradePillSelector
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearDetailScreen(
    yearEntry: AcademicYearEntry,
    strings: UiStrings,
    language: AppLanguage,
    onBack: () -> Unit,
    onQuickGradeCourse: (courseId: String, letterGrade: String) -> Unit,
    onUpsertCourse: (CourseEntry) -> Unit,
    onDeleteCourse: (courseId: String) -> Unit,
    onSaveYearResult: () -> Unit
) {
    BackHandler { onBack() }

    val yearSummary = remember(yearEntry) {
        NuGradingEngine.computeYearSummary(yearEntry, CalculationMode.PAPER_WISE)
    }

    var quickGradingCourse by remember { mutableStateOf<CourseEntry?>(null) }
    var editingCourse by remember { mutableStateOf<CourseEntry?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.yearLabel(yearEntry.yearNumber)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("year_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(strings.addCourse) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_paper_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "year_summary_banner") {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (yearSummary.hasFail) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${strings.pointsLabel}: ${NuGradingEngine.formatCompactNumber(yearSummary.earnedPoints)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${strings.gradedCredits}: ${NuGradingEngine.formatCompactNumber(yearSummary.gradedCredits)} / ${NuGradingEngine.formatCompactNumber(yearSummary.totalCredits)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.gpaLabel, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = NuGradingEngine.formatDecimal(yearSummary.gpa),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = if (yearSummary.hasFail) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }

                        Button(
                            onClick = onSaveYearResult,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_year_result_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.saveYearResult)
                        }
                    }
                }
            }

            items(yearEntry.courses, key = { it.courseId }) { course ->
                val grade = NuGrade.fromCode(course.letterGrade)
                val eps = NuGradingEngine.courseEarnedPoints(course)
                val title = if (language == AppLanguage.BANGLA && course.titleBn.isNotBlank()) {
                    course.titleBn
                } else {
                    course.titleEn
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("course_row_${course.courseId}")
                        .clickable { quickGradingCourse = course },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (grade?.isFail == true) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = course.paperCode,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${NuGradingEngine.formatCompactNumber(course.credit)} Cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (grade != null) {
                                    Text(
                                        text = "• EPS ${NuGradingEngine.formatCompactNumber(eps)}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    grade == null -> MaterialTheme.colorScheme.surfaceVariant
                                    grade.isFail -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = grade?.code ?: strings.ungraded,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        grade == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                        grade.isFail -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = { editingCourse = course },
                                modifier = Modifier.testTag("edit_course_${course.courseId}")
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = strings.editCourse,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    quickGradingCourse?.let { course ->
        ModalBottomSheet(onDismissRequest = { quickGradingCourse = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${course.paperCode} • ${
                        if (language == AppLanguage.BANGLA && course.titleBn.isNotBlank()) course.titleBn else course.titleEn
                    }",
                    style = MaterialTheme.typography.titleMedium
                )
                GradePillSelector(
                    selectedGradeCode = course.letterGrade,
                    onSelectGrade = { grade ->
                        onQuickGradeCourse(course.courseId, grade?.code ?: "")
                        quickGradingCourse = null
                    },
                    clearLabel = strings.clearGrade
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAddDialog) {
        CourseEditorDialog(
            strings = strings,
            language = language,
            initialCourse = null,
            yearNumber = yearEntry.yearNumber,
            onDismiss = { showAddDialog = false },
            onSaveCourse = { newCourse ->
                onUpsertCourse(newCourse)
                showAddDialog = false
            }
        )
    }

    editingCourse?.let { course ->
        CourseEditorDialog(
            strings = strings,
            language = language,
            initialCourse = course,
            yearNumber = yearEntry.yearNumber,
            onDismiss = { editingCourse = null },
            onSaveCourse = { updated ->
                onUpsertCourse(updated)
                editingCourse = null
            },
            onDeleteCourse = {
                onDeleteCourse(course.courseId)
                editingCourse = null
            }
        )
    }
}

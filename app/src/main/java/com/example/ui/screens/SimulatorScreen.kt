package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.AcademicRecord
import com.example.model.AppLanguage
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import com.example.model.NuGrade
import com.example.ui.components.GradePillSelector
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorScreen(
    savedRecord: AcademicRecord?,
    simulatedRecord: AcademicRecord?,
    strings: UiStrings,
    language: AppLanguage,
    onEnsureDraft: () -> Unit,
    onUpdateSimGrade: (yearNumber: Int, courseId: String, grade: NuGrade?) -> Unit,
    onReset: () -> Unit,
    onApplyToSaved: () -> Unit
) {
    LaunchedEffect(savedRecord?.id) {
        onEnsureDraft()
    }

    val activeDraft = simulatedRecord ?: savedRecord
    if (savedRecord == null || activeDraft == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(strings.noCoursesToSimulate, style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val savedSummary = remember(savedRecord) {
        NuGradingEngine.computeConsolidated(savedRecord, CalculationMode.PAPER_WISE)
    }
    val simSummary = remember(activeDraft) {
        NuGradingEngine.computeConsolidated(activeDraft, CalculationMode.PAPER_WISE)
    }

    var selectedYear by remember { mutableIntStateOf(1) }
    var editingSimCourse by remember { mutableStateOf<Pair<Int, CourseEntry>?>(null) }

    val yearEntry = activeDraft.years.firstOrNull { it.yearNumber == selectedYear } ?: activeDraft.years.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "sim_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.simulatorTitle, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.simulatorSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "sim_compare_card") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(strings.currentSavedCgpa, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = if (savedSummary.isWithheldDueToFail) {
                                        strings.resultWithheld
                                    } else {
                                        NuGradingEngine.formatDecimal(savedSummary.rawCgpa)
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(strings.projectedCgpa, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = if (simSummary.isWithheldDueToFail) {
                                        strings.resultWithheld
                                    } else {
                                        NuGradingEngine.formatDecimal(simSummary.rawCgpa)
                                    },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReset,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sim_reset_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.resetSimulation)
                        }
                        Button(
                            onClick = onApplyToSaved,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sim_apply_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.applySimulation)
                        }
                    }
                }
            }
        }

        item(key = "year_tabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeDraft.years.sortedBy { it.yearNumber }) { yr ->
                    FilterChip(
                        selected = yr.yearNumber == (yearEntry?.yearNumber ?: 1),
                        onClick = { selectedYear = yr.yearNumber },
                        label = { Text(strings.yearLabel(yr.yearNumber)) }
                    )
                }
            }
        }

        if (yearEntry != null) {
            items(yearEntry.courses, key = { "${yearEntry.yearNumber}_${it.courseId}" }) { course ->
                val grade = NuGrade.fromCode(course.letterGrade)
                val title = if (language == AppLanguage.BANGLA && course.titleBn.isNotBlank()) {
                    course.titleBn
                } else {
                    course.titleEn
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sim_course_${course.courseId}")
                        .clickable { editingSimCourse = yearEntry.yearNumber to course },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${course.paperCode} • ${NuGradingEngine.formatCompactNumber(course.credit)} Cr",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (grade?.isFail == true) {
                                MaterialTheme.colorScheme.errorContainer
                            } else if (grade != null) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = grade?.code ?: strings.ungraded,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    editingSimCourse?.let { (yrNum, course) ->
        ModalBottomSheet(onDismissRequest = { editingSimCourse = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("${course.paperCode} • ${course.titleEn}", style = MaterialTheme.typography.titleMedium)
                GradePillSelector(
                    selectedGradeCode = course.letterGrade,
                    onSelectGrade = { g ->
                        onUpdateSimGrade(yrNum, course.courseId, g)
                        editingSimCourse = null
                    },
                    clearLabel = strings.clearGrade
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

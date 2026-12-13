package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ConsolidatedSummary
import com.example.domain.NuGradingEngine
import com.example.domain.YearSummary
import com.example.i18n.UiStrings
import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.AppLanguage
import com.example.model.CalculationMode
import com.example.ui.RecordsUiState
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DashboardScreen(
    uiState: RecordsUiState,
    strings: UiStrings,
    language: AppLanguage,
    isMutating: Boolean,
    onOpenDepartmentPicker: () -> Unit,
    onLoadOfficialSample: () -> Unit,
    onSwitchMode: (CalculationMode) -> Unit,
    onOpenYear: (Int) -> Unit,
    onUpdateQuickYear: (yearNumber: Int, credits: Double, earnedPoints: Double) -> Unit
) {
    var previewEstimateOnFail by remember { mutableStateOf(false) }
    var editingQuickYear by remember { mutableStateOf<AcademicYearEntry?>(null) }

    when (uiState) {
        RecordsUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text(strings.loadingRecords, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is RecordsUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        is RecordsUiState.Success -> {
            val activeRecord = uiState.activeRecord
            val summary = uiState.summary

            if (activeRecord == null || summary == null) {
                EmptyDashboardState(
                    strings = strings,
                    isMutating = isMutating,
                    onChooseDepartment = onOpenDepartmentPicker,
                    onLoadOfficialSample = onLoadOfficialSample
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "hero") {
                        ConsolidatedHeroCard(
                            record = activeRecord,
                            summary = summary,
                            strings = strings,
                            language = language,
                            previewEstimate = previewEstimateOnFail,
                            onTogglePreviewEstimate = { previewEstimateOnFail = it },
                            onChangeDepartment = onOpenDepartmentPicker
                        )
                    }

                    item(key = "mode_controls") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                                val modes = listOf(
                                    CalculationMode.PAPER_WISE to strings.paperWiseMode,
                                    CalculationMode.YEAR_WISE to strings.yearWiseMode
                                )
                                modes.forEachIndexed { index, (mode, label) ->
                                    SegmentedButton(
                                        selected = activeRecord.modeEnum == mode,
                                        onClick = { onSwitchMode(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                        modifier = Modifier.testTag("mode_btn_${mode.name}")
                                    ) {
                                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            FilledTonalButton(
                                onClick = onOpenDepartmentPicker,
                                modifier = Modifier.testTag("new_record_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.newProfile, maxLines = 1)
                            }
                        }
                    }

                    items(summary.yearSummaries, key = { it.yearNumber }) { yearSummary ->
                        val rawYear = activeRecord.years.firstOrNull { it.yearNumber == yearSummary.yearNumber }
                            ?: AcademicYearEntry(yearNumber = yearSummary.yearNumber)

                        YearSummaryCard(
                            yearSummary = yearSummary,
                            mode = activeRecord.modeEnum,
                            strings = strings,
                            onClick = {
                                if (activeRecord.modeEnum == CalculationMode.PAPER_WISE) {
                                    onOpenYear(yearSummary.yearNumber)
                                } else {
                                    editingQuickYear = rawYear
                                }
                            }
                        )
                    }

                    item(key = "consolidated_table") {
                        ConsolidatedYearsTableCard(
                            summary = summary,
                            strings = strings,
                            previewEstimate = previewEstimateOnFail
                        )
                    }

                    item(key = "bottom_spacer") {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    editingQuickYear?.let { yearEntry ->
        QuickYearDialog(
            yearEntry = yearEntry,
            strings = strings,
            onDismiss = { editingQuickYear = null },
            onSave = { credits, eps ->
                onUpdateQuickYear(yearEntry.yearNumber, credits, eps)
                editingQuickYear = null
            }
        )
    }
}

@Composable
private fun EmptyDashboardState(
    strings: UiStrings,
    isMutating: Boolean,
    onChooseDepartment: () -> Unit,
    onLoadOfficialSample: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = strings.emptyProfilesTitle,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = strings.emptyProfilesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onChooseDepartment,
                    enabled = !isMutating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("empty_choose_department_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.selectDepartmentTitle)
                }
                OutlinedButton(
                    onClick = onLoadOfficialSample,
                    enabled = !isMutating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("load_nu_example_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.loadOfficialExample)
                }
            }
        }
    }
}

@Composable
private fun ConsolidatedHeroCard(
    record: AcademicRecord,
    summary: ConsolidatedSummary,
    strings: UiStrings,
    language: AppLanguage,
    previewEstimate: Boolean,
    onTogglePreviewEstimate: (Boolean) -> Unit,
    onChangeDepartment: () -> Unit
) {
    val deptName = if (language == AppLanguage.BANGLA) record.departmentNameBn else record.departmentNameEn
    val classLabel = if (language == AppLanguage.BANGLA) summary.classificationBn else summary.classificationEn

    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary)
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deptName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitleParts = buildList {
                            if (record.profileName.isNotBlank()) add(record.profileName)
                            if (record.sessionLabel.isNotBlank()) add(record.sessionLabel)
                        }.joinToString(" • ")
                        if (subtitleParts.isNotBlank()) {
                            Text(
                                text = subtitleParts,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onChangeDepartment)
                            .testTag("switch_dept_chip"),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.SwapHoriz,
                                contentDescription = strings.switchDepartment,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.switchDepartment,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = strings.consolidatedCgpa,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        val displayCgpa = when {
                            summary.gradedCredits <= 0.0 -> "0.00"
                            summary.isWithheldDueToFail && !previewEstimate -> strings.resultWithheld
                            else -> NuGradingEngine.formatDecimal(summary.rawCgpa)
                        }
                        Text(
                            text = displayCgpa,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = if (summary.isWithheldDueToFail && !previewEstimate) {
                                    MaterialTheme.typography.displayLarge.fontFamily
                                } else {
                                    JetBrainsMonoFontFamily
                                },
                                fontSize = if (summary.isWithheldDueToFail && !previewEstimate) 32.sp else 44.sp
                            ),
                            color = if (summary.isWithheldDueToFail && !previewEstimate) {
                                Color(0xFFFFD6D3)
                            } else {
                                Color.White
                            },
                            modifier = Modifier.testTag("hero_cgpa_value")
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (summary.isWithheldDueToFail) {
                            Color(0xFF93000A)
                        } else {
                            Color(0xFFC88A1E)
                        }
                    ) {
                        Text(
                            text = classLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = summary.isWithheldDueToFail) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFFFDAD6),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.failWarningMessage,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFDAD6)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.previewEstimateToggle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                                Switch(
                                    checked = previewEstimate,
                                    onCheckedChange = onTogglePreviewEstimate,
                                    modifier = Modifier.testTag("preview_estimate_switch")
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChip(
                        label = strings.earnedPoints,
                        value = NuGradingEngine.formatCompactNumber(summary.totalEarnedPoints),
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        label = strings.gradedCredits,
                        value = NuGradingEngine.formatCompactNumber(summary.gradedCredits),
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        label = strings.totalCredits,
                        value = NuGradingEngine.formatCompactNumber(summary.totalCredits),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun YearSummaryCard(
    yearSummary: YearSummary,
    mode: CalculationMode,
    strings: UiStrings,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("year_card_${yearSummary.yearNumber}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (yearSummary.hasFail) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.yearLabel(yearSummary.yearNumber),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (yearSummary.hasFail) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${strings.failBadge} (${yearSummary.failedCourses.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (yearSummary.gradedCredits > 0.0 && yearSummary.earnedPoints > 0.0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = strings.yearSavedStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                val subline = if (mode == CalculationMode.PAPER_WISE) {
                    "${strings.papersCountLabel(yearSummary.gradedCourseCount, yearSummary.totalCourseCount)} • " +
                        "${NuGradingEngine.formatCompactNumber(yearSummary.earnedPoints)} / " +
                        "${NuGradingEngine.formatCompactNumber(yearSummary.gradedCredits)} Cr"
                } else {
                    "${strings.creditsLabel}: ${NuGradingEngine.formatCompactNumber(yearSummary.totalCredits)} • " +
                        "${strings.pointsLabel}: ${NuGradingEngine.formatCompactNumber(yearSummary.earnedPoints)}"
                }
                Text(
                    text = subline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (yearSummary.hasFail) {
                        MaterialTheme.colorScheme.errorContainer
                    } else if (yearSummary.gradedCredits > 0.0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.gpaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = NuGradingEngine.formatDecimal(yearSummary.gpa),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = if (yearSummary.hasFail) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (mode == CalculationMode.PAPER_WISE) {
                        Icons.AutoMirrored.Filled.KeyboardArrowRight
                    } else {
                        Icons.Default.Edit
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ConsolidatedYearsTableCard(
    summary: ConsolidatedSummary,
    strings: UiStrings,
    previewEstimate: Boolean
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = strings.consolidatedBreakdownTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            summary.yearSummaries.forEach { yr ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.yearLabel(yr.yearNumber),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1.3f)
                    )
                    Text(
                        text = "${NuGradingEngine.formatCompactNumber(yr.gradedCredits)} Cr",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.weight(0.8f)
                    )
                    Text(
                        text = "${NuGradingEngine.formatCompactNumber(yr.earnedPoints)} EPS",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = NuGradingEngine.formatDecimal(yr.gpa),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        fontWeight = FontWeight.Bold,
                        color = if (yr.hasFail) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.consolidatedCgpa,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.3f)
                )
                Text(
                    text = "${NuGradingEngine.formatCompactNumber(summary.gradedCredits)} Cr",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    modifier = Modifier.weight(0.8f)
                )
                Text(
                    text = "${NuGradingEngine.formatCompactNumber(summary.totalEarnedPoints)} EPS",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (summary.isWithheldDueToFail && !previewEstimate) {
                        strings.resultWithheld
                    } else {
                        NuGradingEngine.formatDecimal(summary.rawCgpa)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    fontWeight = FontWeight.Bold,
                    color = if (summary.isWithheldDueToFail && !previewEstimate) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickYearDialog(
    yearEntry: AcademicYearEntry,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (credits: Double, earnedPoints: Double) -> Unit
) {
    var creditsText by remember {
        mutableStateOf(NuGradingEngine.formatCompactNumber(yearEntry.quickTotalCredits))
    }
    var epsText by remember {
        mutableStateOf(
            if (yearEntry.quickEarnedPoints > 0.0) {
                NuGradingEngine.formatCompactNumber(yearEntry.quickEarnedPoints)
            } else {
                ""
            }
        )
    }
    var gpaText by remember {
        val g = if (yearEntry.quickTotalCredits > 0.0 && yearEntry.quickEarnedPoints > 0.0) {
            NuGradingEngine.formatDecimal(yearEntry.quickEarnedPoints / yearEntry.quickTotalCredits)
        } else {
            ""
        }
        mutableStateOf(g)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.yearLabel(yearEntry.yearNumber)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = creditsText,
                    onValueChange = { raw ->
                        creditsText = raw.filter { it.isDigit() || it == '.' }.take(6)
                    },
                    label = { Text(strings.quickYearCreditHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = epsText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(7)
                        epsText = cleaned
                        val c = creditsText.toDoubleOrNull() ?: 0.0
                        val e = cleaned.toDoubleOrNull()
                        if (c > 0.0 && e != null) {
                            gpaText = NuGradingEngine.formatDecimal((e / c).coerceAtMost(4.0))
                        }
                    },
                    label = { Text(strings.quickYearPointsHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gpaText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(4)
                        gpaText = cleaned
                        val c = creditsText.toDoubleOrNull() ?: 0.0
                        val g = cleaned.toDoubleOrNull()
                        if (c > 0.0 && g != null) {
                            epsText = NuGradingEngine.formatCompactNumber(c * g.coerceIn(0.0, 4.0))
                        }
                    },
                    label = { Text(strings.quickYearGpaHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val credits = creditsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val eps = epsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    onSave(credits, eps)
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

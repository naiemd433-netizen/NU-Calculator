package com.example.domain

import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import com.example.model.NuGrade
import java.math.BigDecimal
import java.math.RoundingMode

data class YearSummary(
    val yearNumber: Int,
    val totalCredits: Double,
    val gradedCredits: Double,
    val earnedPoints: Double,
    val gpa: Double,
    val hasFail: Boolean,
    val failedCourses: List<CourseEntry>,
    val gradedCourseCount: Int,
    val totalCourseCount: Int
)

data class ConsolidatedSummary(
    val totalCredits: Double,
    val gradedCredits: Double,
    val totalEarnedPoints: Double,
    val rawCgpa: Double,
    val isWithheldDueToFail: Boolean,
    val failedCoursesByYear: Map<Int, List<CourseEntry>>,
    val yearSummaries: List<YearSummary>,
    val classificationEn: String,
    val classificationBn: String
) {
    val totalFailedCount: Int
        get() = failedCoursesByYear.values.sumOf { it.size }
}

object NuGradingEngine {

    fun roundTo2(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return 0.0
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    fun formatDecimal(value: Double, decimals: Int = 2): String {
        val bd = BigDecimal.valueOf(if (value.isNaN() || value.isInfinite()) 0.0 else value)
        return bd.setScale(decimals, RoundingMode.HALF_UP).toPlainString()
    }

    fun formatCompactNumber(value: Double): String {
        val rounded = roundTo2(value)
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            BigDecimal.valueOf(rounded).stripTrailingZeros().toPlainString()
        }
    }

    fun courseEarnedPoints(course: CourseEntry): Double {
        val grade = NuGrade.fromCode(course.letterGrade) ?: return 0.0
        return course.credit.coerceAtLeast(0.0) * grade.point
    }

    fun computeYearSummary(
        year: AcademicYearEntry,
        mode: CalculationMode
    ): YearSummary {
        return when (mode) {
            CalculationMode.PAPER_WISE -> {
                val totalCredits = year.courses.sumOf { it.credit.coerceAtLeast(0.0) }
                val gradedCourses = year.courses.filter { NuGrade.fromCode(it.letterGrade) != null }
                val gradedCredits = gradedCourses.sumOf { it.credit.coerceAtLeast(0.0) }
                val earnedPoints = gradedCourses.sumOf { courseEarnedPoints(it) }
                val failedCourses = gradedCourses.filter { NuGrade.fromCode(it.letterGrade)?.isFail == true }
                val gpa = if (gradedCredits > 0.0) roundTo2(earnedPoints / gradedCredits) else 0.0
                YearSummary(
                    yearNumber = year.yearNumber,
                    totalCredits = totalCredits,
                    gradedCredits = gradedCredits,
                    earnedPoints = earnedPoints,
                    gpa = gpa,
                    hasFail = failedCourses.isNotEmpty(),
                    failedCourses = failedCourses,
                    gradedCourseCount = gradedCourses.size,
                    totalCourseCount = year.courses.size
                )
            }

            CalculationMode.YEAR_WISE -> {
                val credits = year.quickTotalCredits.coerceAtLeast(0.0)
                val eps = year.quickEarnedPoints.coerceAtLeast(0.0)
                val gpa = if (credits > 0.0) roundTo2(eps / credits) else 0.0
                YearSummary(
                    yearNumber = year.yearNumber,
                    totalCredits = credits,
                    gradedCredits = credits,
                    earnedPoints = eps,
                    gpa = gpa.coerceAtMost(4.00),
                    hasFail = false,
                    failedCourses = emptyList(),
                    gradedCourseCount = if (credits > 0.0) 1 else 0,
                    totalCourseCount = 1
                )
            }
        }
    }

    fun computeConsolidated(
        record: AcademicRecord,
        modeOverride: CalculationMode? = null
    ): ConsolidatedSummary {
        val mode = modeOverride ?: record.modeEnum
        val yearSummaries = record.years
            .sortedBy { it.yearNumber }
            .map { computeYearSummary(it, mode) }

        val totalCredits = yearSummaries.sumOf { it.totalCredits }
        val gradedCredits = yearSummaries.sumOf { it.gradedCredits }
        val totalEarnedPoints = yearSummaries.sumOf { it.earnedPoints }
        val rawCgpa = if (gradedCredits > 0.0) roundTo2(totalEarnedPoints / gradedCredits) else 0.0

        val failedMap = yearSummaries
            .filter { it.failedCourses.isNotEmpty() }
            .associate { it.yearNumber to it.failedCourses }

        val isWithheld = failedMap.isNotEmpty()
        val (classEn, classBn) = classifyCgpa(rawCgpa, gradedCredits, isWithheld)

        return ConsolidatedSummary(
            totalCredits = totalCredits,
            gradedCredits = gradedCredits,
            totalEarnedPoints = totalEarnedPoints,
            rawCgpa = rawCgpa.coerceAtMost(4.00),
            isWithheldDueToFail = isWithheld,
            failedCoursesByYear = failedMap,
            yearSummaries = yearSummaries,
            classificationEn = classEn,
            classificationBn = classBn
        )
    }

    private fun classifyCgpa(
        cgpa: Double,
        gradedCredits: Double,
        isWithheld: Boolean
    ): Pair<String, String> {
        if (gradedCredits <= 0.0) {
            return "No Grades Entered" to "গ্রেড যোগ করা হয়নি"
        }
        if (isWithheld) {
            return "Result Withheld (Fail)" to "ফলাফল স্থগিত (ফেল)"
        }
        return when {
            cgpa >= 3.00 -> "First Class (Honours)" to "প্রথম শ্রেণি (অনার্স)"
            cgpa >= 2.25 -> "Second Class (Honours)" to "দ্বিতীয় শ্রেণি (অনার্স)"
            cgpa >= 2.00 -> "Third Class (Honours)" to "তৃতীয় শ্রেণি (অনার্স)"
            else -> "Below Pass Standard" to "পাস মানের নিচে"
        }
    }
}

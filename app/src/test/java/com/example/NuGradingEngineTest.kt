package com.example

import com.example.domain.DepartmentCatalog
import com.example.domain.NuGradingEngine
import com.example.model.NuGrade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NuGradingEngineTest {

    @Test
    fun officialNuPdfExample_computesExactYearGpasAndConsolidatedCgpa() {
        val sample = DepartmentCatalog.createOfficialNuExampleRecord("test_uid")
        val summary = NuGradingEngine.computeConsolidated(sample)

        assertFalse(summary.isWithheldDueToFail)
        assertEquals(128.0, summary.totalCredits, 0.001)
        assertEquals(464.5, summary.totalEarnedPoints, 0.001)
        assertEquals(3.63, summary.rawCgpa, 0.001)

        assertEquals(4, summary.yearSummaries.size)
        assertEquals(3.32, summary.yearSummaries[0].gpa, 0.001)
        assertEquals(93.0, summary.yearSummaries[0].earnedPoints, 0.001)
        assertEquals(3.59, summary.yearSummaries[1].gpa, 0.001)
        assertEquals(100.5, summary.yearSummaries[1].earnedPoints, 0.001)
        assertEquals(3.66, summary.yearSummaries[2].gpa, 0.001)
        assertEquals(117.0, summary.yearSummaries[2].earnedPoints, 0.001)
        assertEquals(3.85, summary.yearSummaries[3].gpa, 0.001)
        assertEquals(154.0, summary.yearSummaries[3].earnedPoints, 0.001)
    }

    @Test
    fun failGradeInAnyCourse_marksConsolidatedResultAsWithheld() {
        val sample = DepartmentCatalog.createOfficialNuExampleRecord("test_uid")
        val modifiedYears = sample.years.mapIndexed { idx, yr ->
            if (idx == 0) {
                yr.copy(
                    courses = yr.courses.mapIndexed { cIdx, c ->
                        if (cIdx == 0) c.copy(letterGrade = "F") else c
                    }
                )
            } else yr
        }
        val summary = NuGradingEngine.computeConsolidated(sample.copy(years = modifiedYears))
        assertTrue(summary.isWithheldDueToFail)
        assertEquals(1, summary.totalFailedCount)
    }

    @Test
    fun marksPercentConversion_matchesOfficialNuGradingScale() {
        assertEquals(NuGrade.A_PLUS, NuGrade.fromMarksPercent(80))
        assertEquals(NuGrade.A, NuGrade.fromMarksPercent(79))
        assertEquals(NuGrade.A_MINUS, NuGrade.fromMarksPercent(70))
        assertEquals(NuGrade.B_PLUS, NuGrade.fromMarksPercent(65))
        assertEquals(NuGrade.B, NuGrade.fromMarksPercent(60))
        assertEquals(NuGrade.B_MINUS, NuGrade.fromMarksPercent(55))
        assertEquals(NuGrade.C_PLUS, NuGrade.fromMarksPercent(50))
        assertEquals(NuGrade.C, NuGrade.fromMarksPercent(45))
        assertEquals(NuGrade.D, NuGrade.fromMarksPercent(40))
        assertEquals(NuGrade.F, NuGrade.fromMarksPercent(39))
    }

    @Test
    fun allFacultiesAndDepartments_buildValidYearTemplates() {
        assertTrue(DepartmentCatalog.departments.size >= 30)
        DepartmentCatalog.departments.forEach { dept ->
            val years = DepartmentCatalog.buildDefaultYears(dept)
            assertEquals(4, years.size)
            years.forEachIndexed { idx, yr ->
                val sumCredits = yr.courses.sumOf { it.credit }
                assertEquals(dept.yearCredits[idx].toDouble(), sumCredits, 0.001)
            }
        }
    }
}

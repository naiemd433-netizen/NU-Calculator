package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppLanguage {
    ENGLISH,
    BANGLA
}

enum class CalculationMode {
    PAPER_WISE,
    YEAR_WISE;

    companion object {
        fun fromRaw(raw: String?): CalculationMode =
            entries.firstOrNull { it.name == raw } ?: PAPER_WISE
    }
}

@Keep
@IgnoreExtraProperties
data class CourseEntry(
    val courseId: String = "",
    val paperCode: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val credit: Double = 4.0,
    val letterGrade: String = "",
    val marksPercent: Int? = null
) {
    fun toFirestoreMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "courseId" to courseId,
            "paperCode" to paperCode,
            "titleEn" to titleEn,
            "titleBn" to titleBn,
            "credit" to credit,
            "letterGrade" to letterGrade
        )
        if (marksPercent != null) {
            map["marksPercent"] = marksPercent
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class AcademicYearEntry(
    val yearNumber: Int = 1,
    val courses: List<CourseEntry> = emptyList(),
    val quickTotalCredits: Double = 0.0,
    val quickEarnedPoints: Double = 0.0
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "yearNumber" to yearNumber,
        "quickTotalCredits" to quickTotalCredits,
        "quickEarnedPoints" to quickEarnedPoints,
        "courses" to courses.map { it.toFirestoreMap() }
    )
}

@Keep
@IgnoreExtraProperties
data class AcademicRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileName: String = "",
    val facultyId: String = "",
    val departmentId: String = "",
    val departmentNameEn: String = "",
    val departmentNameBn: String = "",
    val sessionLabel: String = "",
    val calculationMode: String = CalculationMode.PAPER_WISE.name,
    val years: List<AcademicYearEntry> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val modeEnum: CalculationMode
        get() = CalculationMode.fromRaw(calculationMode)

    fun toCreatePayload(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "profileName" to profileName.take(80).ifBlank { departmentNameEn.take(80) },
        "facultyId" to facultyId.take(40).ifBlank { "custom" },
        "departmentId" to departmentId.take(50).ifBlank { "custom" },
        "departmentNameEn" to departmentNameEn.take(100).ifBlank { "Custom Department" },
        "departmentNameBn" to departmentNameBn.take(150).ifBlank { "কাস্টম বিভাগ" },
        "sessionLabel" to sessionLabel.take(40),
        "calculationMode" to CalculationMode.fromRaw(calculationMode).name,
        "years" to years.take(6).ifEmpty { listOf(AcademicYearEntry(yearNumber = 1)) }.map { it.toFirestoreMap() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdatePayload(): Map<String, Any> = mapOf(
        "profileName" to profileName.take(80).ifBlank { departmentNameEn.take(80) },
        "facultyId" to facultyId.take(40).ifBlank { "custom" },
        "departmentId" to departmentId.take(50).ifBlank { "custom" },
        "departmentNameEn" to departmentNameEn.take(100).ifBlank { "Custom Department" },
        "departmentNameBn" to departmentNameBn.take(150).ifBlank { "কাস্টম বিভাগ" },
        "sessionLabel" to sessionLabel.take(40),
        "calculationMode" to CalculationMode.fromRaw(calculationMode).name,
        "years" to years.take(6).ifEmpty { listOf(AcademicYearEntry(yearNumber = 1)) }.map { it.toFirestoreMap() },
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class NuFaculty(
    val id: String,
    val nameEn: String,
    val nameBn: String
)

data class NuDepartment(
    val id: String,
    val facultyId: String,
    val nameEn: String,
    val nameBn: String,
    val degreeCode: String,
    val yearCredits: List<Int> = listOf(28, 28, 32, 40),
    val hasPracticalLabs: Boolean = false
)

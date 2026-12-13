package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.CourseEntry
import com.google.firebase.Timestamp

@Entity(tableName = "academic_profiles")
data class LocalProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val profileName: String,
    val facultyId: String,
    val departmentId: String,
    val departmentNameEn: String,
    val departmentNameBn: String,
    val sessionLabel: String,
    val calculationMode: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "year_results",
    foreignKeys = [
        ForeignKey(
            entity = LocalProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["profileId"]),
        Index(value = ["profileId", "yearNumber"], unique = true)
    ]
)
data class LocalYearResultEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val yearNumber: Int,
    val quickTotalCredits: Double,
    val quickEarnedPoints: Double,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "course_results",
    foreignKeys = [
        ForeignKey(
            entity = LocalYearResultEntity::class,
            parentColumns = ["id"],
            childColumns = ["yearResultId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["yearResultId"]),
        Index(value = ["profileId"])
    ]
)
data class LocalCourseResultEntity(
    @PrimaryKey val id: String,
    val yearResultId: String,
    val profileId: String,
    val yearNumber: Int,
    val courseId: String,
    val paperCode: String,
    val titleEn: String,
    val titleBn: String,
    val credit: Double,
    val letterGrade: String,
    val marksPercent: Int?,
    val sortOrder: Int
)

data class YearWithCourses(
    @Embedded val year: LocalYearResultEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "yearResultId"
    )
    val courses: List<LocalCourseResultEntity>
)

data class ProfileWithYears(
    @Embedded val profile: LocalProfileEntity,
    @Relation(
        entity = LocalYearResultEntity::class,
        parentColumn = "id",
        entityColumn = "profileId"
    )
    val years: List<YearWithCourses>
)

fun ProfileWithYears.toDomainRecord(): AcademicRecord {
    val domainYears = years
        .sortedBy { it.year.yearNumber }
        .map { ywc ->
            AcademicYearEntry(
                yearNumber = ywc.year.yearNumber,
                quickTotalCredits = ywc.year.quickTotalCredits,
                quickEarnedPoints = ywc.year.quickEarnedPoints,
                courses = ywc.courses
                    .sortedBy { it.sortOrder }
                    .map { c ->
                        CourseEntry(
                            courseId = c.courseId,
                            paperCode = c.paperCode,
                            titleEn = c.titleEn,
                            titleBn = c.titleBn,
                            credit = c.credit,
                            letterGrade = c.letterGrade,
                            marksPercent = c.marksPercent
                        )
                    }
            )
        }

    return AcademicRecord(
        id = profile.id,
        userId = profile.userId,
        profileName = profile.profileName,
        facultyId = profile.facultyId,
        departmentId = profile.departmentId,
        departmentNameEn = profile.departmentNameEn,
        departmentNameBn = profile.departmentNameBn,
        sessionLabel = profile.sessionLabel,
        calculationMode = profile.calculationMode,
        years = domainYears,
        createdAt = Timestamp(profile.createdAtMillis / 1000L, 0),
        updatedAt = Timestamp(profile.updatedAtMillis / 1000L, 0)
    )
}

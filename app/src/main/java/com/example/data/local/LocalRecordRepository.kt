package com.example.data.local

import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

class LocalRecordRepository(private val dao: NuCgpaDao) {

    fun observeRecords(ownerId: String): Flow<List<AcademicRecord>> {
        val owners = if (ownerId == LOCAL_OWNER_ID) {
            listOf(LOCAL_OWNER_ID)
        } else {
            listOf(ownerId, LOCAL_OWNER_ID)
        }
        return dao.observeProfilesByOwners(owners).map { list ->
            list.map { it.toDomainRecord() }
        }
    }

    suspend fun saveRecord(record: AcademicRecord, ownerId: String): Result<String> {
        return try {
            val now = System.currentTimeMillis()
            val profileId = record.id.ifBlank {
                "loc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            }
            val existing = dao.getProfileById(profileId)
            val createdMillis = existing?.profile?.createdAtMillis
                ?: record.createdAt?.toDate()?.time
                ?: now

            val profileEntity = LocalProfileEntity(
                id = profileId,
                userId = ownerId,
                profileName = record.profileName.ifBlank { record.departmentNameEn },
                facultyId = record.facultyId.ifBlank { "custom" },
                departmentId = record.departmentId.ifBlank { "custom" },
                departmentNameEn = record.departmentNameEn.ifBlank { "Custom Department" },
                departmentNameBn = record.departmentNameBn.ifBlank { "কাস্টম বিভাগ" },
                sessionLabel = record.sessionLabel,
                calculationMode = record.calculationMode,
                createdAtMillis = createdMillis,
                updatedAtMillis = now
            )

            val yearEntities = record.years.map { year ->
                LocalYearResultEntity(
                    id = "${profileId}_y${year.yearNumber}",
                    profileId = profileId,
                    yearNumber = year.yearNumber,
                    quickTotalCredits = year.quickTotalCredits,
                    quickEarnedPoints = year.quickEarnedPoints,
                    updatedAtMillis = now
                )
            }

            val courseEntities = record.years.flatMap { year ->
                val yearId = "${profileId}_y${year.yearNumber}"
                year.courses.mapIndexed { idx, course ->
                    val cid = course.courseId.ifBlank { "c_${year.yearNumber}_$idx" }
                    LocalCourseResultEntity(
                        id = "${yearId}_$cid",
                        yearResultId = yearId,
                        profileId = profileId,
                        yearNumber = year.yearNumber,
                        courseId = cid,
                        paperCode = course.paperCode,
                        titleEn = course.titleEn,
                        titleBn = course.titleBn,
                        credit = course.credit,
                        letterGrade = course.letterGrade,
                        marksPercent = course.marksPercent,
                        sortOrder = idx
                    )
                }
            }

            dao.saveFullProfile(profileEntity, yearEntities, courseEntities)
            Result.success(profileId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveYearResult(profileId: String, year: AcademicYearEntry): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val yearId = "${profileId}_y${year.yearNumber}"
            val yearEntity = LocalYearResultEntity(
                id = yearId,
                profileId = profileId,
                yearNumber = year.yearNumber,
                quickTotalCredits = year.quickTotalCredits,
                quickEarnedPoints = year.quickEarnedPoints,
                updatedAtMillis = now
            )
            val courseEntities = year.courses.mapIndexed { idx, course ->
                val cid = course.courseId.ifBlank { "c_${year.yearNumber}_$idx" }
                LocalCourseResultEntity(
                    id = "${yearId}_$cid",
                    yearResultId = yearId,
                    profileId = profileId,
                    yearNumber = year.yearNumber,
                    courseId = cid,
                    paperCode = course.paperCode,
                    titleEn = course.titleEn,
                    titleBn = course.titleBn,
                    credit = course.credit,
                    letterGrade = course.letterGrade,
                    marksPercent = course.marksPercent,
                    sortOrder = idx
                )
            }
            dao.saveSingleYearResult(profileId, yearEntity, courseEntities, now)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(recordId: String): Result<Unit> {
        return try {
            dao.deleteProfileById(recordId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLocalOnlyRecords(): List<AcademicRecord> {
        return dao.getLocalOnlyProfiles().map { it.toDomainRecord() }
    }

    companion object {
        const val LOCAL_OWNER_ID = "local"
    }
}

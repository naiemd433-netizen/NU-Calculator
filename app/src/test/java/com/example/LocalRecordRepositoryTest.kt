package com.example

import com.example.data.local.LocalCourseResultEntity
import com.example.data.local.LocalProfileEntity
import com.example.data.local.LocalRecordRepository
import com.example.data.local.LocalYearResultEntity
import com.example.data.local.NuCgpaDao
import com.example.data.local.ProfileWithYears
import com.example.data.local.YearWithCourses
import com.example.domain.DepartmentCatalog
import com.example.domain.NuGradingEngine
import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class InMemoryNuCgpaDao : NuCgpaDao {
    private val profiles = linkedMapOf<String, LocalProfileEntity>()
    private val years = linkedMapOf<String, LocalYearResultEntity>()
    private val courses = linkedMapOf<String, LocalCourseResultEntity>()
    private val revision = MutableStateFlow(0)

    private fun buildProfileWithYears(profile: LocalProfileEntity): ProfileWithYears {
        val profileYears = years.values
            .filter { it.profileId == profile.id }
            .sortedBy { it.yearNumber }
            .map { yr ->
                YearWithCourses(
                    year = yr,
                    courses = courses.values
                        .filter { it.yearResultId == yr.id }
                        .sortedBy { it.sortOrder }
                )
            }
        return ProfileWithYears(profile = profile, years = profileYears)
    }

    override fun observeProfilesByOwner(ownerId: String): Flow<List<ProfileWithYears>> =
        observeProfilesByOwners(listOf(ownerId))

    override fun observeProfilesByOwners(ownerIds: List<String>): Flow<List<ProfileWithYears>> =
        revision.map {
            profiles.values
                .filter { it.userId in ownerIds }
                .sortedByDescending { it.updatedAtMillis }
                .map(::buildProfileWithYears)
        }

    override suspend fun getProfileById(profileId: String): ProfileWithYears? =
        profiles[profileId]?.let(::buildProfileWithYears)

    override suspend fun getLocalOnlyProfiles(): List<ProfileWithYears> =
        profiles.values
            .filter { it.userId == LocalRecordRepository.LOCAL_OWNER_ID }
            .map(::buildProfileWithYears)

    override suspend fun upsertProfile(profile: LocalProfileEntity) {
        profiles[profile.id] = profile
        revision.value++
    }

    override suspend fun upsertYearResults(years: List<LocalYearResultEntity>) {
        years.forEach { this.years[it.id] = it }
        revision.value++
    }

    override suspend fun upsertYearResult(year: LocalYearResultEntity) {
        years[year.id] = year
        revision.value++
    }

    override suspend fun upsertCourses(courses: List<LocalCourseResultEntity>) {
        courses.forEach { this.courses[it.id] = it }
        revision.value++
    }

    override suspend fun deleteYearsForProfile(profileId: String) {
        val removedYearIds = years.values.filter { it.profileId == profileId }.map { it.id }
        removedYearIds.forEach { years.remove(it) }
        courses.entries.removeIf { it.value.profileId == profileId || it.value.yearResultId in removedYearIds }
        revision.value++
    }

    override suspend fun deleteCoursesForYear(yearResultId: String) {
        courses.entries.removeIf { it.value.yearResultId == yearResultId }
        revision.value++
    }

    override suspend fun touchProfileUpdatedAt(profileId: String, updatedAtMillis: Long) {
        profiles[profileId]?.let { profiles[profileId] = it.copy(updatedAtMillis = updatedAtMillis) }
        revision.value++
    }

    override suspend fun deleteProfileById(profileId: String) {
        profiles.remove(profileId)
        deleteYearsForProfile(profileId)
        revision.value++
    }
}

class LocalRecordRepositoryTest {

    private lateinit var dao: InMemoryNuCgpaDao
    private lateinit var repository: LocalRecordRepository

    @Before
    fun setup() {
        dao = InMemoryNuCgpaDao()
        repository = LocalRecordRepository(dao)
    }

    @Test
    fun `save 1st to 4th year results separately in local repository and compute final CGPA`() = runTest {
        val dept = DepartmentCatalog.departments.firstOrNull { it.id == "english" }
            ?: DepartmentCatalog.departments.first()
        val initialYears = DepartmentCatalog.buildDefaultYears(dept)
        val profile = AcademicRecord(
            userId = LocalRecordRepository.LOCAL_OWNER_ID,
            profileName = "B.A. Honours in English",
            facultyId = dept.facultyId,
            departmentId = dept.id,
            departmentNameEn = dept.nameEn,
            departmentNameBn = dept.nameBn,
            sessionLabel = "2020-21",
            calculationMode = CalculationMode.PAPER_WISE.name,
            years = initialYears
        )

        val profileId = repository.saveRecord(profile, LocalRecordRepository.LOCAL_OWNER_ID).getOrThrow()
        assertTrue(profileId.isNotBlank())

        // Save 1st Year result separately (all A = 3.75)
        val year1Courses = initialYears[0].courses.map { it.copy(letterGrade = "A") }
        repository.saveYearResult(profileId, initialYears[0].copy(courses = year1Courses)).getOrThrow()

        // Save 2nd Year result separately (all B+ = 3.25)
        val year2Courses = initialYears[1].courses.map { it.copy(letterGrade = "B+") }
        repository.saveYearResult(profileId, initialYears[1].copy(courses = year2Courses)).getOrThrow()

        // Save 3rd Year result separately (all A- = 3.50)
        val year3Courses = initialYears[2].courses.map { it.copy(letterGrade = "A-") }
        repository.saveYearResult(profileId, initialYears[2].copy(courses = year3Courses)).getOrThrow()

        // Save 4th Year result separately (all A+ = 4.00)
        val year4Courses = initialYears[3].courses.map { it.copy(letterGrade = "A+") }
        repository.saveYearResult(profileId, initialYears[3].copy(courses = year4Courses)).getOrThrow()

        val savedRecords = repository.observeRecords(LocalRecordRepository.LOCAL_OWNER_ID).first()
        assertEquals(1, savedRecords.size)
        val loaded = savedRecords.first()
        assertEquals(4, loaded.years.size)

        val consolidated = NuGradingEngine.computeConsolidated(loaded)
        assertFalse(consolidated.isWithheldDueToFail)
        assertEquals(3.75, consolidated.yearSummaries[0].gpa, 0.001)
        assertEquals(3.25, consolidated.yearSummaries[1].gpa, 0.001)
        assertEquals(3.50, consolidated.yearSummaries[2].gpa, 0.001)
        assertEquals(4.00, consolidated.yearSummaries[3].gpa, 0.001)
        assertTrue(consolidated.rawCgpa in 3.50..3.80)
        assertEquals(1, repository.getLocalOnlyRecords().size)
    }

    @Test
    fun `year-wise mode persists quick credits and earned points per year and computes consolidated CGPA`() = runTest {
        val record = AcademicRecord(
            userId = LocalRecordRepository.LOCAL_OWNER_ID,
            profileName = "Official 4-Year Quick Entry",
            facultyId = "science",
            departmentId = "physics",
            departmentNameEn = "Physics",
            departmentNameBn = "পদার্থবিজ্ঞান",
            calculationMode = CalculationMode.YEAR_WISE.name,
            years = listOf(
                AcademicYearEntry(yearNumber = 1, quickTotalCredits = 28.0, quickEarnedPoints = 98.0),
                AcademicYearEntry(yearNumber = 2, quickTotalCredits = 28.0, quickEarnedPoints = 91.0),
                AcademicYearEntry(yearNumber = 3, quickTotalCredits = 32.0, quickEarnedPoints = 112.0),
                AcademicYearEntry(yearNumber = 4, quickTotalCredits = 40.0, quickEarnedPoints = 150.0)
            )
        )

        val id = repository.saveRecord(record, LocalRecordRepository.LOCAL_OWNER_ID).getOrThrow()

        // Update 4th year only separately
        repository.saveYearResult(
            id,
            AcademicYearEntry(
                yearNumber = 4,
                courses = listOf(CourseEntry(courseId = "y4_p1", paperCode = "242701", titleEn = "Quantum", credit = 4.0, letterGrade = "A+")),
                quickTotalCredits = 40.0,
                quickEarnedPoints = 160.0
            )
        ).getOrThrow()

        val loaded = repository.observeRecords(LocalRecordRepository.LOCAL_OWNER_ID).first().first()
        val consolidated = NuGradingEngine.computeConsolidated(loaded)
        // Total credits = 28+28+32+40 = 128; Total EPS = 98+91+112+160 = 461; CGPA = 461/128 = 3.60
        assertEquals(128.0, consolidated.totalCredits, 0.001)
        assertEquals(461.0, consolidated.totalEarnedPoints, 0.001)
        assertEquals(3.60, consolidated.rawCgpa, 0.001)

        repository.deleteRecord(id).getOrThrow()
        assertTrue(repository.observeRecords(LocalRecordRepository.LOCAL_OWNER_ID).first().isEmpty())
    }
}

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NuCgpaDao {

    @Transaction
    @Query("SELECT * FROM academic_profiles WHERE userId = :ownerId ORDER BY updatedAtMillis DESC")
    fun observeProfilesByOwner(ownerId: String): Flow<List<ProfileWithYears>>

    @Transaction
    @Query("SELECT * FROM academic_profiles WHERE userId IN (:ownerIds) ORDER BY updatedAtMillis DESC")
    fun observeProfilesByOwners(ownerIds: List<String>): Flow<List<ProfileWithYears>>

    @Transaction
    @Query("SELECT * FROM academic_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: String): ProfileWithYears?

    @Transaction
    @Query("SELECT * FROM academic_profiles WHERE userId = 'local'")
    suspend fun getLocalOnlyProfiles(): List<ProfileWithYears>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertYearResults(years: List<LocalYearResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertYearResult(year: LocalYearResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourses(courses: List<LocalCourseResultEntity>)

    @Query("DELETE FROM year_results WHERE profileId = :profileId")
    suspend fun deleteYearsForProfile(profileId: String)

    @Query("DELETE FROM course_results WHERE yearResultId = :yearResultId")
    suspend fun deleteCoursesForYear(yearResultId: String)

    @Query("UPDATE academic_profiles SET updatedAtMillis = :updatedAtMillis WHERE id = :profileId")
    suspend fun touchProfileUpdatedAt(profileId: String, updatedAtMillis: Long)

    @Query("DELETE FROM academic_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: String)

    @Transaction
    suspend fun saveFullProfile(
        profile: LocalProfileEntity,
        years: List<LocalYearResultEntity>,
        courses: List<LocalCourseResultEntity>
    ) {
        upsertProfile(profile)
        deleteYearsForProfile(profile.id)
        if (years.isNotEmpty()) {
            upsertYearResults(years)
        }
        if (courses.isNotEmpty()) {
            upsertCourses(courses)
        }
    }

    @Transaction
    suspend fun saveSingleYearResult(
        profileId: String,
        year: LocalYearResultEntity,
        courses: List<LocalCourseResultEntity>,
        updatedAtMillis: Long
    ) {
        upsertYearResult(year)
        deleteCoursesForYear(year.id)
        if (courses.isNotEmpty()) {
            upsertCourses(courses)
        }
        touchProfileUpdatedAt(profileId, updatedAtMillis)
    }
}

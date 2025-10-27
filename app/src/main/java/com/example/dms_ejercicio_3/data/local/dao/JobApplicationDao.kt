package com.example.dms_ejercicio_3.data.local.dao

import androidx.room.*
import com.example.dms_ejercicio_3.data.local.entities.JobApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobApplicationDao {
    @Query("SELECT * FROM job_applications WHERE candidateId = :candidateId")
    fun getApplicationsByCandidate(candidateId: String): Flow<List<JobApplicationEntity>>

    @Query("SELECT ja.*, u.name, u.email FROM job_applications ja LEFT JOIN users u ON ja.candidateId = u.id")
    fun getAllApplicationsWithUserInfo(): Flow<List<ApplicationWithUser>>

    @Query("SELECT * FROM job_applications")
    fun getAllApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE offerId = :offerId")
    fun getApplicationsByOffer(offerId: String): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE id = :id")
    fun getApplicationById(id: Long): Flow<JobApplicationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplicationEntity): Long

    @Update
    suspend fun updateApplication(application: JobApplicationEntity)

    @Delete
    suspend fun deleteApplication(application: JobApplicationEntity)

    @Query("DELETE FROM job_applications")
    suspend fun clearApplications()
}

data class ApplicationWithUser(
    val id: Long,
    val candidateId: String,
    val offerId: String,
    val result: String,
    val applicationDate: String,
    val observations: String?,
    val name: String?,
    val email: String?
) {
    val candidateName: String?
        get() = name
    val candidateEmail: String?
        get() = email
}


package com.example.dms_ejercicio_3.data.repository

import com.example.dms_ejercicio_3.data.local.dao.ApplicationWithUser
import com.example.dms_ejercicio_3.data.local.dao.JobApplicationDao
import com.example.dms_ejercicio_3.domain.models.ApplicationResult
import com.example.dms_ejercicio_3.domain.models.ApplicationWithCandidate
import com.example.dms_ejercicio_3.domain.models.JobApplication
import com.example.dms_ejercicio_3.utils.toEntity
import com.example.dms_ejercicio_3.utils.toJobApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ApplicationRepository(private val jobApplicationDao: JobApplicationDao) {
    fun getApplicationsByCandidate(candidateId: String): Flow<List<JobApplication>> {
        return jobApplicationDao.getApplicationsByCandidate(candidateId)
            .map { applications -> applications.map { it.toJobApplication() } }
    }

    fun getAllApplications(): Flow<List<ApplicationWithCandidate>> {
        return jobApplicationDao.getAllApplicationsWithUserInfo()
            .map { applications -> 
                applications.map { 
                    ApplicationWithCandidate(
                        id = it.id.toString(),
                        candidateId = it.candidateId,
                        candidateName = it.candidateName,
                        candidateEmail = it.candidateEmail,
                        offerId = it.offerId,
                        result = ApplicationResult.valueOf(it.result),
                        applicationDate = it.applicationDate,
                        observations = it.observations
                    )
                }
            }
    }

    fun getApplicationsByOffer(offerId: String): Flow<List<JobApplication>> {
        return jobApplicationDao.getApplicationsByOffer(offerId)
            .map { applications -> applications.map { it.toJobApplication() } }
    }

    suspend fun insertApplication(application: JobApplication): Long {
        return jobApplicationDao.insertApplication(application.toEntity())
    }

    suspend fun updateApplication(application: JobApplication) {
        jobApplicationDao.updateApplication(application.toEntity())
    }

    suspend fun deleteApplication(application: JobApplication) {
        jobApplicationDao.deleteApplication(application.toEntity())
    }

    suspend fun clearApplications() {
        jobApplicationDao.clearApplications()
    }
    
    fun getApplicationsByCandidateId(candidateId: String): Flow<List<JobApplication>> {
        return jobApplicationDao.getApplicationsByCandidate(candidateId)
            .map { applications -> applications.map { it.toJobApplication() } }
    }
}

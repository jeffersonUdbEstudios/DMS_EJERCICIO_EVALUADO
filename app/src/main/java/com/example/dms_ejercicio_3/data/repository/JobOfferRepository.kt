package com.example.dms_ejercicio_3.data.repository

import com.example.dms_ejercicio_3.data.remote.JobOfferService
import com.example.dms_ejercicio_3.utils.toDomain

class JobOfferRepository(private val jobOfferService: JobOfferService) {
    suspend fun getJobOffers(): Result<List<com.example.dms_ejercicio_3.domain.models.JobOffer>> {
        return try {
            val response = jobOfferService.getJobOffers()
            if (response.isSuccessful && response.body() != null) {
                val jobOffers = response.body()!!.map { it.toDomain() }
                Result.success(jobOffers)
            } else {
                Result.failure(Exception("Failed to fetch job offers: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


package com.example.dms_ejercicio_3.data.remote

import com.example.dms_ejercicio_3.data.remote.models.JobOffer
import retrofit2.Response
import retrofit2.http.GET

interface JobOfferService {
    @GET("jobs")
    suspend fun getJobOffers(): Response<List<JobOffer>>
}


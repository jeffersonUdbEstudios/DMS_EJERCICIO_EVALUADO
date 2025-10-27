package com.example.dms_ejercicio_3.domain.models

data class ApplicationWithCandidate(
    val id: String,
    val candidateId: String,
    val candidateName: String?,
    val candidateEmail: String?,
    val offerId: String,
    val result: ApplicationResult,
    val applicationDate: String,
    val observations: String?
)


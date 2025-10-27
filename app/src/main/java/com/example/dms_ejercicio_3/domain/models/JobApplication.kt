package com.example.dms_ejercicio_3.domain.models

data class JobApplication(
    val id: String? = null,
    val candidateId: String,
    val offerId: String,
    val result: ApplicationResult,
    val applicationDate: String,
    val observations: String? = null
)

enum class ApplicationResult {
    PENDING,
    APPROVED,
    REJECTED
}


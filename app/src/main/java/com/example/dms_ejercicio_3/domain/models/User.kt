package com.example.dms_ejercicio_3.domain.models

data class User(
    val id: String,
    val name: String,
    val lastName: String,
    val email: String,
    val role: UserRole,
    val yearsExperience: Int,
    val academicDegree: String
)


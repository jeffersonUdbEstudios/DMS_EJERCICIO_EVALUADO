package com.example.dms_ejercicio_3.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val lastName: String,
    val email: String,
    val role: String,
    val yearsExperience: Int,
    val academicDegree: String
)


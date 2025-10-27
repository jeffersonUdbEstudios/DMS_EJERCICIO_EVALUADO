package com.example.dms_ejercicio_3.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val candidateId: String,
    val offerId: String,
    val result: String,
    val applicationDate: String,
    val observations: String?
)


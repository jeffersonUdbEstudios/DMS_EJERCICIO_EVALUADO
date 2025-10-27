package com.example.dms_ejercicio_3.utils

import com.example.dms_ejercicio_3.data.local.entities.JobApplicationEntity
import com.example.dms_ejercicio_3.data.local.entities.UserEntity
import com.example.dms_ejercicio_3.data.remote.models.JobOffer
import com.example.dms_ejercicio_3.domain.models.ApplicationResult
import com.example.dms_ejercicio_3.domain.models.JobApplication
import com.example.dms_ejercicio_3.domain.models.User
import com.example.dms_ejercicio_3.domain.models.UserRole

fun UserEntity.toUser(): User {
    return User(
        id = id,
        name = name,
        lastName = lastName,
        email = email,
        role = UserRole.valueOf(role),
        yearsExperience = yearsExperience,
        academicDegree = academicDegree
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        lastName = lastName,
        email = email,
        role = role.name,
        yearsExperience = yearsExperience,
        academicDegree = academicDegree
    )
}

fun JobApplicationEntity.toJobApplication(): JobApplication {
    return JobApplication(
        id = id.toString(),
        candidateId = candidateId,
        offerId = offerId,
        result = ApplicationResult.valueOf(result),
        applicationDate = applicationDate,
        observations = observations
    )
}

fun JobApplication.toEntity(): JobApplicationEntity {
    return JobApplicationEntity(
        id = id?.toLongOrNull() ?: 0L,
        candidateId = candidateId,
        offerId = offerId,
        result = result.name,
        applicationDate = applicationDate,
        observations = observations
    )
}

fun JobOffer.toDomain(): com.example.dms_ejercicio_3.domain.models.JobOffer {
    return com.example.dms_ejercicio_3.domain.models.JobOffer(
        id = id?.toString() ?: "",
        empresa = empresa,
        puesto = puesto,
        descripcion = descripcion,
        salario = salario
    )
}

fun String.toApplicationResult(): ApplicationResult {
    return when {
        this.equals("PENDING", ignoreCase = true) -> ApplicationResult.PENDING
        this.equals("APPROVED", ignoreCase = true) -> ApplicationResult.APPROVED
        this.equals("REJECTED", ignoreCase = true) -> ApplicationResult.REJECTED
        else -> ApplicationResult.PENDING
    }
}

fun ApplicationResult.toStringValue(): String {
    return when (this) {
        ApplicationResult.PENDING -> "PENDING"
        ApplicationResult.APPROVED -> "APPROVED"
        ApplicationResult.REJECTED -> "REJECTED"
    }
}


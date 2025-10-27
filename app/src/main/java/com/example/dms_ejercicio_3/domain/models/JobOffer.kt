package com.example.dms_ejercicio_3.domain.models

data class JobOffer(
    val id: String,
    val empresa: String,
    val puesto: String,
    val descripcion: String,
    val salario: Int
)

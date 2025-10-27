package com.example.dms_ejercicio_3.data.remote.models

import com.google.gson.annotations.SerializedName

data class JobOffer(
    val id: Int?,
    val empresa: String,
    val puesto: String,
    val descripcion: String,
    val salario: Int
)

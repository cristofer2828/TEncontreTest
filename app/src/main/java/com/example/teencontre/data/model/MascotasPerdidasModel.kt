package com.example.teencontre.data.model

import com.google.gson.annotations.SerializedName

data class MascotasPerdidasModel(
    @SerializedName("Id") val id: Int = 0,
    @SerializedName("IdUsuario") val idUsuario: Int = 0,

    @SerializedName("NombreM") val nombreM: String = "",
    @SerializedName("Especie") val especie: String = "",
    @SerializedName("Genero") val genero: String = "",
    @SerializedName("Raza") val raza: String = "",

    @SerializedName("Foto")
    val foto: Any? = null,

    @SerializedName("Fecha") val fecha: String = "",
    @SerializedName("Lugar") val lugar: String = "",
    @SerializedName("Descripcion") val descripcion: String = "",
    @SerializedName("Contacto") val contacto: String = "",
    @SerializedName("Telefono") val telefono: String = "",

    @SerializedName("Estado") val estado: String? = "Perdido",
    @SerializedName("FechaEncontrado") val fechaEncontrado: String? = null
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as MascotasPerdidasModel
        return id != 0 && id == other.id
    }

    override fun hashCode(): Int {
        return id
    }
}

data class ApiResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null
)

data class EliminarRequest(
    val id: Int
)
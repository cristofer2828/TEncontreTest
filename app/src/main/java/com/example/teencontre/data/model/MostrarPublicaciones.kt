package com.example.teencontre.data.model

import com.google.gson.annotations.SerializedName

data class MostrarPublicaciones(

    @SerializedName("Id")
    val id: Int? = null,

    @SerializedName("IdUsuario")
    val idUsuario: Int? = null,

    // 'tipo' en minúscula tal cual tu base de datos ("Adopción", "Avistamiento", "Perdido", etc.)
    @SerializedName("tipo")
    val tipo: String? = null,

    // Estado proveniente de vw_Publicaciones (ej. "Perdido", "Encontrado", "Avistamiento", "Adopcion")
    @SerializedName("Estado")
    val estado: String? = null,

    // 'nombreMascota' con 'n' minúscula tal cual tu base de datos
    @SerializedName("nombreMascota")
    val nombreMascota: String? = null,

    @SerializedName("Especie")
    val especie: String? = null,

    @SerializedName("Genero")
    val genero: String? = null,

    @SerializedName("Raza")
    val raza: String? = null,

    @SerializedName("Foto")
    val foto: String? = null,

    @SerializedName("Lugar")
    val lugar: String? = null,

    @SerializedName("Descripcion")
    val descripcion: String? = null,

    @SerializedName("Fecha")
    val fecha: String? = null,

    @SerializedName("FechaRegistro")
    val fechaRegistro: String? = null,

    @SerializedName("FechaEncontrado")
    val fechaEncontrado: String? = null,

    @SerializedName("vacunado")
    val vacunado: Any? = null,

    @SerializedName("esterilizado")
    val esterilizado: Any? = null,

    @SerializedName("desparasitado")
    val desparasitado: Any? = null,

    @SerializedName("tamano")
    val tamano: String? = null,

    @SerializedName("temperamento")
    val temperamento: String? = null,

    @SerializedName("NombreOrganizacion")
    val nombreOrganizacion: String? = null,

    @SerializedName("Telefono")
    val telefono: String? = null,
)
package com.example.teencontre.data.remote

import com.example.teencontre.data.model.ApiResponse
import com.example.teencontre.data.model.AvistamientoModel
import com.example.teencontre.data.model.Comentario
import com.example.teencontre.data.model.EliminarRequest
import com.example.teencontre.data.model.LoginRequest
import com.example.teencontre.data.model.LoginResponse
import com.example.teencontre.data.model.MascotasAdopcionModel
import com.example.teencontre.data.model.MascotasPerdidasModel
import com.example.teencontre.data.model.MostrarPublicaciones
import com.example.teencontre.data.model.RegisterRequest
import com.example.teencontre.data.model.RegisterResponse
import com.example.teencontre.data.model.UpdateUserRequest
import com.example.teencontre.data.model.UpdateUserResponse
import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

data class CambiarEstadoPerdidoRequest(
    @SerializedName("id") val id: Int,
    @SerializedName("estado") val estado: String
)

interface AzureApiService {
    @POST("api/Usuarios/update_profile.php")
    suspend fun updateUser(
        @Body request: UpdateUserRequest
    ): Response<UpdateUserResponse>

    @POST("api/Usuarios/register.php")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/Usuarios/login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @Multipart
    @POST("api/Publicaciones/guardar_perdido.php")
    suspend fun subirPerdido(
        @Part("idUsuario") idUsuario: RequestBody,
        @Part("nombreM") nombreM: RequestBody,
        @Part("especie") especie: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part("raza") raza: RequestBody,
        @Part foto: MultipartBody.Part?,
        @Part("fecha") fecha: RequestBody,
        @Part("lugar") lugar: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("contacto") contacto: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part("correo") correo: RequestBody
    ): Response<ApiResponse>

    @GET("api/Publicaciones/obtener_perdidos_usuario.php")
    suspend fun getPerdidosUsuario(
        @Query("idUsuario") id: Int
    ): Response<List<MascotasPerdidasModel>>

    @POST("api/Publicaciones/editar_perdido.php")
    suspend fun editarPerdido(
        @Body mascota: MascotasPerdidasModel
    ): Response<ApiResponse>

    @POST("api/Publicaciones/cambiar_estado_perdido.php")
    suspend fun cambiarEstadoPerdido(
        @Body request: CambiarEstadoPerdidoRequest
    ): Response<ApiResponse>

    @POST("api/Publicaciones/eliminar_perdido.php")
    suspend fun eliminarPerdido(
        @Body request: EliminarRequest
    ): Response<ApiResponse>

    // --- AVISTAMIENTOS ---
    @POST("api/Publicaciones/eliminar_avistamiento.php")
    suspend fun eliminarAvistamiento(
        @Query("id") id: Int
    ): Response<ApiResponse>

    @Multipart
    @POST("api/Publicaciones/insertar_avistamiento.php")
    suspend fun registrarAvistamiento(
        @Part("idUsuario") idUsuario: RequestBody,
        @Part("especie") especie: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part foto: MultipartBody.Part?,
        @Part("fecha") fecha: RequestBody,
        @Part("lugar") lugar: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("contacto") contacto: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part("correo") correo: RequestBody
    ): Response<ApiResponse>

    @POST("api/Publicaciones/editar_avistamiento.php")
    suspend fun editarAvistamiento(
        @Body mascota: AvistamientoModel
    ): Response<ApiResponse>

    @GET("api/Publicaciones/obtener_avistamientos_usuario.php")
    suspend fun getAvistamientosUsuario(
        @Query("idUsuario") id: Int
    ): Response<List<AvistamientoModel>>

    // Aliases temporales por si aún hay llamadas antiguas sin renombrar
    @Deprecated("Usa eliminarAvistamiento", ReplaceWith("eliminarAvistamiento(id)"))
    @POST("api/Publicaciones/eliminar_avistamiento.php")
    suspend fun eliminarEncontrado(
        @Query("id") id: Int
    ): Response<ApiResponse>

    @Deprecated("Usa registrarAvistamiento", ReplaceWith("registrarAvistamiento(idUsuario, especie, genero, foto, fecha, lugar, descripcion, contacto, telefono, correo)"))
    @Multipart
    @POST("api/Publicaciones/insertar_avistamiento.php")
    suspend fun registrarMascotaEncontrada(
        @Part("idUsuario") idUsuario: RequestBody,
        @Part("especie") especie: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part foto: MultipartBody.Part?,
        @Part("fecha") fecha: RequestBody,
        @Part("lugar") lugar: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("contacto") contacto: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part("correo") correo: RequestBody
    ): Response<ApiResponse>

    @Deprecated("Usa editarAvistamiento", ReplaceWith("editarAvistamiento(mascota)"))
    @POST("api/Publicaciones/editar_avistamiento.php")
    suspend fun editarEncontrado(
        @Body mascota: AvistamientoModel
    ): Response<ApiResponse>

    @Deprecated("Usa getAvistamientosUsuario", ReplaceWith("getAvistamientosUsuario(id)"))
    @GET("api/Publicaciones/obtener_avistamientos_usuario.php")
    suspend fun getEncontradosUsuario(
        @Query("idUsuario") id: Int
    ): Response<List<AvistamientoModel>>

    // --- ADOPCIÓN ---
    @POST("api/Publicaciones/eliminar_adopcion.php")
    suspend fun eliminarAdopcion(
        @Query("id") id: Int
    ): Response<ApiResponse>

    @Multipart
    @POST("api/Publicaciones/insertar_adopcion.php")
    suspend fun registrarMascotaAdopcion(
        @Part("idUsuario") idUsuario: RequestBody,
        @Part("nombreMascota") nombreMascota: RequestBody?,
        @Part("especie") especie: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part("raza") raza: RequestBody?,
        @Part("vacunado") vacunado: RequestBody,
        @Part("esterilizado") esterilizado: RequestBody,
        @Part("desparasitado") desparasitado: RequestBody,
        @Part("tamano") tamano: RequestBody,
        @Part("temperamento") temperamento: RequestBody,
        @Part foto: MultipartBody.Part?,
        @Part("descripcion") descripcion: RequestBody,
        @Part("nombreOrganizacion") nombreOrganizacion: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part("correo") correo: RequestBody,
        @Part("ubicacion") ubicacion: RequestBody
    ): Response<ApiResponse>

    @GET("api/Publicaciones/obtener_adopciones_usuario.php")
    suspend fun obtenerAdopcionesPorUsuario(
        @Query("idUsuario") id: Int
    ): Response<List<MascotasAdopcionModel>>

    @POST("api/Publicaciones/editar_adopcion.php")
    suspend fun editarAdopcion(
        @Body mascota: MascotasAdopcionModel
    ): Response<ApiResponse>

    @GET("api/Publicaciones/listarPublicaciones.php")
    suspend fun obtenerPublicaciones(): Response<List<MostrarPublicaciones>>

    @GET("api/Publicaciones/comentarios.php")
    suspend fun obtenerComentarios(
        @Query("id_publicacion") idPublicacion: Int,
        @Query("tipo_publicacion") tipoPublicacion: String
    ): Response<List<Comentario>>

    @POST("api/Publicaciones/comentarios.php")
    suspend fun enviarComentario(
        @Body comentario: Comentario
    ): Response<ApiResponse>
}
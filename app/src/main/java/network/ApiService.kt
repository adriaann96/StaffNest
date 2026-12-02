package com.example.staffnest.network

import com.example.staffnest.model.InicioSesion
import com.example.staffnest.model.Permiso
import com.example.staffnest.model.TokenSesion
import com.example.staffnest.model.UsuarioSesion
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import com.example.staffnest.model.EstanciaApi
import com.example.staffnest.model.SalaApi

interface ApiService {

    @GET("api/v1/ping")
    suspend fun ping(): Response<ResponseBody>

    @POST("api/v1/sesiones")
    suspend fun iniciarSesion(
        @Body datos: InicioSesion
    ): Response<TokenSesion>

    @GET("api/v1/sesiones/actual")
    suspend fun obtenerSesion(
        @Header("Authorization") token: String
    ): Response<UsuarioSesion>

    @DELETE("api/v1/sesiones/actual")
    suspend fun cerrarSesion(
        @Header("Authorization") token: String
    ): Response<Unit>

    @GET("api/v1/usuarios/{usuario_id}/permisos")
    suspend fun obtenerPermisos(
        @Header("Authorization") token: String,
        @Path("usuario_id") usuarioId: Int
    ): Response<List<Permiso>>

    @GET("api/v1/estancias/{estancia_id}")
    suspend fun obtenerEstancia(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int
    ): Response<EstanciaApi>

    @GET("api/v1/estancias/{estancia_id}/salas")
    suspend fun obtenerSalas(
        @Header("Authorization") token: String,
        @Path("estancia_id") estanciaId: Int
    ): Response<List<SalaApi>>

}
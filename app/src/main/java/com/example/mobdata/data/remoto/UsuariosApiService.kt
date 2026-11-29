package com.example.mobdata.data.remoto

import retrofit2.http.GET

// ApiService: contrato de los endpoints REST de la funcionalidad.
interface UsuariosApiService {

    // Lista todos los usuarios disponibles en el servidor.

    //pruebas
    //https://www.npoint.io/docs/c1480ce944701fd679fc

    @GET("c1480ce944701fd679fc")
    suspend fun listarUsuarios(): RespuestaUsuariosApi

    //@GET("usuarios")
    //suspend fun listarUsuarios(): RespuestaUsuariosApi
}
package com.example.mobdata.data.remoto

import com.google.gson.annotations.SerializedName

// DATA CLASS remota (DTO) para la funcionalidad "lista de usuarios".
data class UsuarioApi(
    @SerializedName("id") val id: Int,
    @SerializedName("alias") val alias: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("email") val email: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("activo") val activo: Boolean,
    @SerializedName("fechaRegistro") val fechaRegistro: String
)

// ENVOLVENTE de la respuesta.
data class RespuestaUsuariosApi(
    @SerializedName("data") val data: List<UsuarioApi>,
    @SerializedName("total") val total: Int
)
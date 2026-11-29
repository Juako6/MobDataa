package com.example.mobdata.data.remoto

// REPOSITORY remoto (Retrofit) para la funcionalidad "lista de usuarios".
class UsuariosRemotosRepository(
    private val api: UsuariosApiService = RetrofitClient.usuariosApiService
) {

    // Obtiene la lista desde la API
    suspend fun obtenerUsuarios(): List<UsuarioApi> =
        api.listarUsuarios().data
}
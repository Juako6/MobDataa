package com.example.mobdata.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobdata.data.remoto.UsuariosRemotosRepository
import com.example.mobdata.model.EstadoListaUsuarios
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// VIEWMODEL de la funcionalidad "lista de usuarios" (API REST).
class UsuariosApiViewModel(
    private val repositorio: UsuariosRemotosRepository = UsuariosRemotosRepository()
) : ViewModel() {

    // Estado observable para la UI
    private val _estado = MutableStateFlow<EstadoListaUsuarios>(EstadoListaUsuarios.Cargando)
    val estado: StateFlow<EstadoListaUsuarios> = _estado.asStateFlow()

    init {
        // Nada más crear el ViewModel, disparamos la primera carga.
        cargarUsuarios()
    }

    // Carga los datos desde la API y maneja los estados
    fun cargarUsuarios() {
        _estado.value = EstadoListaUsuarios.Cargando
        viewModelScope.launch {
            _estado.value = try {
                EstadoListaUsuarios.Exito(repositorio.obtenerUsuarios())
            } catch (e: Exception) {
                EstadoListaUsuarios.Error(mensajeError(e))
            }
        }
    }

    // Mensaje de error amigable
    private fun mensajeError(e: Exception): String = when (e) {
        is UnknownHostException ->
            "Sin conexión al servidor. Revisa tu red e inténtalo de nuevo."
        is SocketTimeoutException ->
            "El servidor tardó demasiado en responder. Inténtalo de nuevo."
        else ->
            "No se pudo cargar la lista de usuarios: ${e.message ?: "error desconocido"}"
    }
}
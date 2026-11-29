package com.example.mobdata.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobdata.data.AppDatabase
import com.example.mobdata.data.Usuario
import com.example.mobdata.data.UsuarioRepository
import com.example.mobdata.data.remoto.UsuariosRemotosRepository
import com.example.mobdata.model.Credenciales
import com.example.mobdata.model.EstadoLogin
import com.example.mobdata.model.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray

// Login y registro con alias + contraseña local .
class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = UsuarioRepository(AppDatabase.obtener(app))
    private val usuariosRemotosRepo = UsuariosRemotosRepository()

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado.asStateFlow()

    fun actualizarAlias(texto: String) {
        _estado.value = _estado.value.copy(alias = texto, mensajeError = null)
    }

    fun actualizarPassword(texto: String) {
        _estado.value = _estado.value.copy(password = texto, mensajeError = null)
    }

    fun actualizarConfirmacionPassword(texto: String) {
        _estado.value = _estado.value.copy(confirmacionPassword = texto, mensajeError = null)
    }

    // Cambia entre login y registro
    fun cambiarModo(esRegistro: Boolean) {
        _estado.value = _estado.value.copy(
            esRegistro = esRegistro,
            password = "",
            confirmacionPassword = "",
            mensajeError = null
        )
    }

    // Procesa login o registro
    fun enviar(onExito: (Usuario) -> Unit) {
        val e = _estado.value
        if (e.cargando) return

        // Autenticación en Room
        _estado.value = e.copy(cargando = true, mensajeError = null)
        viewModelScope.launch {
            try {
                // Valida credenciales de personal (API o local)
                if (!e.esRegistro) {
                    val cuentaPersonal = autenticarCuentaPersonal(e.alias, e.password)
                    if (cuentaPersonal != null) {
                        _estado.value = _estado.value.copy(cargando = false)
                        onExito(cuentaPersonal)
                        return@launch
                    }
                }

                if (e.esRegistro) {
                    val errorRegistro = repositorio.registrar(e.alias, e.password)
                    if (errorRegistro != null) {
                        mostrarError(errorRegistro)
                        return@launch
                    }
                    val usuario = repositorio.autenticar(e.alias, e.password)
                    if (usuario == null) {
                        mostrarError("La cuenta se creó, pero no se pudo iniciar sesión. Intenta nuevamente.")
                        return@launch
                    }
                    _estado.value = _estado.value.copy(cargando = false)
                    onExito(usuario)
                } else {
                    val usuario = repositorio.autenticar(e.alias, e.password)
                    if (usuario == null) {
                        mostrarError(Credenciales.MSG_CREDENCIALES_INVALIDAS)
                        return@launch
                    }
                    _estado.value = _estado.value.copy(cargando = false)
                    onExito(usuario)
                }
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                mostrarError("Ocurrió un error inesperado. Inténtalo nuevamente.")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _estado.value = _estado.value.copy(mensajeError = mensaje, cargando = false)
    }

    private suspend fun autenticarCuentaPersonal(correoIngresado: String, passwordIngresada: String): Usuario? {
        val correoNormalizado = correoIngresado.trim().lowercase().let {
            if (it == "tombernal@mobdata.healt") "tombernal@mobdata.health" else it
        }

        // Consulta a la API REST
        try {
            val remotos = usuariosRemotosRepo.obtenerUsuarios()
            val coincidencia = remotos.find {
                it.email.trim().lowercase() == correoNormalizado || it.alias.trim().lowercase() == correoNormalizado
            }
            if (coincidencia != null && passwordIngresada == "clave123") {
                return Usuario(id = coincidencia.id.toLong(), alias = coincidencia.email, passwordHash = "")
            }
        } catch (_: Exception) {
            // Si no hay red, continuamos al fallback local en assets
        }

        // Fallback offline si no hay red
        return try {
            val jsonText = getApplication<Application>().assets
                .open("cuentas_personal.json")
                .bufferedReader()
                .use { it.readText() }
            val array = JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val correo = obj.getString("correo").trim().lowercase()
                val pass = obj.getString("password")
                if (correo == correoNormalizado && pass == passwordIngresada) {
                    return Usuario(id = 0L, alias = correo, passwordHash = "")
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }
}

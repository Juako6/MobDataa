package com.example.mobdata.util

import at.favre.lib.crypto.bcrypt.BCrypt

// SEGURIDAD : hash de contraseñas con BCrypt.
object Seguridad {

    // Costo del algoritmo (2^12 iteraciones): equilibrio razonable
    // entre resistencia a fuerza bruta y tiempos breves en móvil (RNF02).
    private const val COSTO = 12

    // Genera el hash BCrypt (con sal aleatoria incorporada) de una contraseña.
    fun hashPassword(password: String): String =
        BCrypt.withDefaults().hashToString(COSTO, password.toCharArray())

    // Verifica una contraseña contra un hash almacenado.
    // Devuelve true solo si coincide; nunca lanza excepción por hash corrupto.
    fun verificarPassword(password: String, hash: String): Boolean =
        BCrypt.verifyer().verify(password.toCharArray(), hash).verified
}

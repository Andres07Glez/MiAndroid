package mx.edu.unpa.miandroid.model

import java.util.Date

data class Usuario(
    var id:Int?=null,
    var nombre: String,
    var apellidoPaterno: String,
    var apellidoMaterno: String?=null,
    var email: String,
    var telefono: String?=null,
    var contrasena: String?=null,
    var activo: Boolean=true,
    var fechaRegistro: Date?=null
)

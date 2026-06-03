package mx.edu.unpa.miandroid.model

import java.io.Serializable

data class UploadFile(
    var nombre:String,
    var ruta:String,
    var tipo:String,
    var size: Long
): Serializable

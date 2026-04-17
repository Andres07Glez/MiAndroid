package mx.edu.unpa.miandroid.service

import mx.edu.unpa.miandroid.model.Usuario
import retrofit2.Call
import retrofit2.http.*
interface UsuarioService {
    @GET("api/usuarios")
    fun getUsuario(): Call<List<Usuario>>

    @POST("api/usuarios")
    fun crearUsuario(@Body usuario:Usuario):Call<Usuario>
}
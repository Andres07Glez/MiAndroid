package mx.edu.unpa.miandroid

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import mx.edu.unpa.miandroid.client.RetrofitClient
import mx.edu.unpa.miandroid.model.Usuario
import retrofit2.Call
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    lateinit var prefs: SharedPreferences
    private var listaUsuarios : List<Usuario> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs=getSharedPreferences("sesion",MODE_PRIVATE)
        val usuario=prefs.getString("usuario",null)
        if(usuario!=null){
            val intent= Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //Se inicializa variables, se carga los elementos del XML (Botones, caja de texto,etc...)
        Log.d("MAIN_ACTIVITY","Metod OnCreate")

    }

    override fun onStart() {
        super.onStart()
        // Se cargan los recursos visuales,el layout ya es visible.Pero el usuario no puede interactuar con la pantalla
        Log.d("MAIN_ACTIVITY","Metod OnStart")
    }

    override fun onResume() {
        super.onResume()
        //Ya se cargo el layout, el usuario puede interactuar en los elementos en la pantalla
        Log.d("MAIN_ACTIVITY","Metod OnResume")
//        RetrofitClient.instance.getUsuarios().enqueue(object :retrofit2.Callback<List<Usuario>>{
//            override fun onResponse(
//                call: Call<List<Usuario>?>,
//                response: Response<List<Usuario>?>) {
//                if (response.isSuccessful){
//                    Log.d("RETROFIT","Conexion exitosa!!!")
//                    //val lista=response.body()
//                    listaUsuarios=response.body()?:emptyList()
//                    listaUsuarios?.forEach {
//                        Log.d("DB_ANDROID",it.nombre)
//                    }
//                }
//            }
//
//            override fun onFailure(call: Call<List<Usuario>?>, t: Throwable) {
//                Log.e("RETROFIT","Fallo:${t.message}")
//                t.printStackTrace()
//            }
//        })

    }

    override fun onPause() {
        super.onPause()
        // El layout pierde foco, pero se puede ver en pantalla
        // Entra un mensaje externo o notificacion push
        // Se abre otra actividad (Alarma)
        Log.d("MAIN_ACTIVITY","Metod OnPause")

    }

    override fun onStop() {
        super.onStop()
        // Se cambia a otro layout (pantalla)
        // Se minimiza el layout
        Log.d("MAIN_ACTIVITY","Metod OnStop")

    }

    override fun onRestart() {
        super.onRestart()
        // Se ejecuta cuando se regresa al layout (Pantalla(Actividad))
        Log.d("MAIN_ACTIVITY","Metod OnRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        // El layout se destruye
        Log.d("MAIN_ACTIVITY","Metod OnDestroy")

    }
    fun login(view: View){
        val usuario=findViewById<EditText>(R.id.txtEmail).text.toString()
        val password=findViewById<EditText>(R.id.txtPassword).text.toString()

//        val intent= Intent(this, Dashboard::class.java)
//        intent.putExtra("usuario",usuario.toString())
//        intent.putExtra("password",password.toString())
//        startActivity(intent)
        if (usuario.isNotEmpty() && password.isNotEmpty()){

            RetrofitClient.instance.getUsuarioByEmail(usuario).enqueue(object: retrofit2.Callback<Usuario>{
                override fun onResponse(p0: Call<Usuario>, response: Response<Usuario>) {
                    if (response.isSuccessful) {
                        Log.d("RETROFIT", "Conexion exitosa!!")
                        val usuarioByEmail = response.body()
                        Log.d("DB_ANDROID", "Usuario Creado" + usuarioByEmail?.nombre.toString())
                        val editar=prefs.edit()
                        editar.putString("usuario",usuario)
                        editar.putString("password",password)
                        editar.apply()

                        val intent= Intent(this@MainActivity, Dashboard::class.java)
                        startActivity(intent)
                    }else if(response.code()==404){
                        Log.e("RETROFIT","Usuario no encontrado")

                    }
                }

                override fun onFailure(call: Call<Usuario>, t: Throwable) {
                    Log.e("RETROFIT","Fallo:${t.message}")
                    t.printStackTrace()
                }
            }
            )

        }


    }
    fun create(view: View){
        val intent= Intent(this, Account::class.java)
        startActivity(intent)
    }
}
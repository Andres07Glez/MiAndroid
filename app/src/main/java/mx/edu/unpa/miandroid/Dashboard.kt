package mx.edu.unpa.miandroid

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import mx.edu.unpa.miandroid.adapter.UsuarioAdapter
import mx.edu.unpa.miandroid.client.RetrofitClient
import mx.edu.unpa.miandroid.model.Usuario
import retrofit2.Call
import retrofit2.Response

class Dashboard : AppCompatActivity() {
    lateinit var prefs: SharedPreferences
    private var listaUsuarios : List<Usuario> = emptyList()
    lateinit var recycler: RecyclerView
    lateinit var adapter: UsuarioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        prefs=getSharedPreferences("sesion",MODE_PRIVATE)



        //Toast.makeText(this,"Bienvenido: "+usuario, Toast.LENGTH_LONG).show()
        recycler=findViewById(R.id.recyclerUsers)
        adapter = UsuarioAdapter(emptyList()) { usuario -> //Click
            //Toast.makeText(this, "Seleccionado: ${usuario.nombre}", Toast.LENGTH_LONG).show()

            // Enviar a layout
            val intent = Intent(this, DetalleUsuario::class.java)
//            intent.putExtra("foto",usuario.foto)
//            intent.putExtra("nombre", usuario.nombre)
//            intent.putExtra("email", usuario.email)
//            intent.putExtra("telefono", usuario.telefono)
            intent.putExtra("usuario",usuario)
            Log.d("ENVIO","enviando a detalle usuario")
            startActivity(intent)
        }
        recycler.layoutManager= LinearLayoutManager(this)
        recycler.adapter=adapter
        cargarUsuario()
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
//        val usuario=prefs.getString("usuario",null)
//        Toast.makeText(this, "Hi: ${usuario}", Toast.LENGTH_SHORT).show()
        cargarUsuario()

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        //return super.onCreateOptionsMenu(menu)

        menuInflater.inflate(R.menu.menu_main,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when(item.itemId){
            R.id.action_config->{
                //Toast.makeText(this,"Configuracion", Toast.LENGTH_LONG).show()
                true
            }
            R.id.action_logout->{
                //Toast.makeText(this,"Cerrar Sesion", Toast.LENGTH_LONG).show()
                prefs=getSharedPreferences("sesion",MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent= Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else-> super.onOptionsItemSelected(item)

        }
        //return super.onOptionsItemSelected(item)
    }
    fun cargarUsuario(){
        RetrofitClient.instance.getUsuarios().enqueue(object :retrofit2.Callback<List<Usuario>>{
            override fun onResponse(
                call: Call<List<Usuario>?>,
                response: Response<List<Usuario>?>) {
                if (response.isSuccessful){
                    Log.d("RETROFIT","Conexion exitosa!!!")
                    //val lista=response.body()
                    listaUsuarios=response.body()?:emptyList()

//                    listaUsuarios?.forEach {
//                        //Log.d("DB_ANDROID",it.nombre)
//                        Toast.makeText(this,"DB_ANDROID"+it.nombre, Toast.LENGTH_LONG).show()
//
//                    }
                    adapter.actualizarListaUsuarios(listaUsuarios)
                    Toast.makeText(this@Dashboard,
                                    "Total usuarios:${listaUsuarios.size}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Usuario>?>, t: Throwable) {
                Toast.makeText(this@Dashboard, "Fallo:${t.message}", Toast.LENGTH_SHORT).show()
                //Log.e("RETROFIT","Fallo:${t.message}")
                t.printStackTrace()
            }
        })

    }
}
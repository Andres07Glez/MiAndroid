package mx.edu.unpa.miandroid

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import mx.edu.unpa.miandroid.client.RetrofitClient
import mx.edu.unpa.miandroid.permissions.PermissionManager
import mx.edu.unpa.miandroid.permissions.PermissionState
import mx.edu.unpa.miandroid.permissions.PermissionType
import mx.edu.unpa.miandroid.permissions.PermissionUtils
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class DetalleUsuario : AppCompatActivity() {
    private var bitmap: Bitmap?=null
    private lateinit var permissionManager: PermissionManager
    private val cameraLauncher =registerForActivityResult(ActivityResultContracts.TakePicturePreview()){
        imageBitmap->
        if(imageBitmap!=null){
            bitmap=imageBitmap
            val imageView=findViewById<ImageView>(R.id.imageViewFoto)
            imageView.setImageBitmap(bitmap)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_usuario)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        permissionManager= PermissionManager(this)
        val imageView=findViewById<ImageView>(R.id.imageViewFoto)
        Glide.with(this)
            .load(intent.getStringExtra("foto").toString())
            .into(imageView)

        val txtNombre=findViewById<TextView>(R.id.txtNombre)
        txtNombre.text=intent.getStringExtra("nombre")
    }
    fun tomarFoto(view : View){
        solicitarPermisoCamara()
    }

    private fun solicitarPermisoCamara() {

        permissionManager.requestPermission(PermissionType.CAMERA) {
                state ->
            when(state) {

                PermissionState.GRANTED -> {

                    cameraLauncher.launch(null)
                }

                PermissionState.DENIED -> {

                    Toast.makeText(this, "Permiso de cámara denegado",Toast.LENGTH_SHORT).show()
                }

                PermissionState.PERMANENTLY_DENIED -> {

                    Toast.makeText(this,"Habilita el permiso en configuración",Toast.LENGTH_LONG).show()

                    PermissionUtils.openAppSettings(this)
                }
            }
        }
    }

    private fun subirImagen() {

        val file = File(cacheDir, "foto.jpg")

        val fos = FileOutputStream(file)

        bitmap?.compress(
            Bitmap.CompressFormat.JPEG,
            100,
            fos
        )

        fos.flush()
        fos.close()

        val requestFile = file.asRequestBody("image/*".toMediaType())

        val body =
            MultipartBody.Part.createFormData(
                "file",
                file.name,
                requestFile
            )

        val api = RetrofitClient.instance

        api.uploadImage(body)
            .enqueue(object : retrofit2.Callback<String> {

                override fun onResponse(call: Call<String>, response: Response<String>) {

                    if (response.isSuccessful) {
                        val ruta = response.body()

                        Toast.makeText(this@DetalleUsuario, "Ruta: ${ruta}", Toast.LENGTH_SHORT).show()

                    }
                }

                override fun onFailure(call: Call<String>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }
}
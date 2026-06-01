package mx.unam

import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import mx.unam.databinding.ActivityMainBinding
import mx.unam.http.ServiceAPI
import mx.unam.model.DogAdapter
import mx.unam.model.ModeloDog
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: DogAdapter
    private val dogImages = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initReclyView()

        // 1. Búsqueda al hacer clic en el botón "Cambio de imagen"
        binding.btnSearch.setOnClickListener {
            realizarBusqueda()
        }

        // 2. Búsqueda al presionar "Enter" o "Buscar" en el teclado del celular
        binding.etSearch.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                realizarBusqueda()
                true // Retornamos true para indicar que ya manejamos la acción
            } else {
                false
            }
        }
    }

    // Función auxiliar para no repetir el código de validación
    private fun realizarBusqueda() {
        val query = binding.etSearch.text.toString().trim()
        if (query.isNotEmpty()) {
            search(query.lowercase())
        } else {
            Toast.makeText(this, "Por favor escribe una raza", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initReclyView() {
        adapter = DogAdapter(dogImages)
        binding.recycleView.layoutManager = LinearLayoutManager(this)
        binding.recycleView.adapter = adapter
    }

    private fun getRedrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://dog.ceo/api/breed/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun search(type: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val call = getRedrofit().create(ServiceAPI::class.java).getBreedbyDogs("$type/images/random")
            val pug: ModeloDog? = call.body()

            runOnUiThread {
                if (call.isSuccessful) {
                    val imageUrl = pug?.images.toString()
                    dogImages.clear()
                    dogImages.add(imageUrl)
                    adapter.notifyDataSetChanged()
                } else {
                    msgError()
                }
            }
        }
    }

    private fun msgError() {
        Toast.makeText(this, "Error en Conexion", Toast.LENGTH_SHORT).show()
    }
}
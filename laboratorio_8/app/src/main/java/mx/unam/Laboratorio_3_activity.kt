package mx.unam

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import mx.unam.databinding.ActivityLaboratorio3Binding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Laboratorio_3_activity : AppCompatActivity() {
    private lateinit var binding: ActivityLaboratorio3Binding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityLaboratorio3Binding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)

        val boton: FloatingActionButton =  binding.floatingCompra
        boton.setOnClickListener {
            Toast.makeText(this, "Evento", Toast.LENGTH_SHORT).show()
        }
        val formato = SimpleDateFormat("d MMM yyyy", Locale("mx", "es"))
        val fecha = formato.format(Date())

        val textoFecha: TextView = binding.fecha
        textoFecha.text = fecha

    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return super.onSupportNavigateUp()


    }
}
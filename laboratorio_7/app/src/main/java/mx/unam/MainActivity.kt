package mx.unam.movil.video

import android.os.Bundle
import android.widget.MediaController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import mx.unam.databinding.ActivityVideoBinding
import mx.unam.R


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoBinding
    private lateinit var model: ArrayList<Modelo>
    private lateinit var adap: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val controller = MediaController(this)
        binding.surface.setMediaController(controller)
        controller.setAnchorView(binding.surface)

        fillList()

        binding.list.setOnItemClickListener { _, _, position, _ ->

            val data = model[position]
            var ruta = ""

            when (data.type) {
                1 -> {
                    ruta = "android.resource://$packageName/raw/" +
                            data.nameFile.substringBefore(".")
                }
                2 -> {
                    ruta = data.nameFile
                }
            }

            val uri = ruta.toUri()
            binding.surface.setVideoURI(uri)
            binding.surface.start()

            Toast.makeText(this, data.nameFile, Toast.LENGTH_SHORT).show()
        }
    }

    private fun fillList() {
        model = ArrayList()

        model.add(Modelo("video.3gp", R.drawable.video_uno, 1))
        model.add(
            Modelo(
                "https://archive.org/download/ElephantsDream/ed_hd.mp4",
                R.drawable.video_dos,
                2
            )
        )

        adap = RecipeAdapter(this, model)
        binding.list.adapter = adap
    }
}
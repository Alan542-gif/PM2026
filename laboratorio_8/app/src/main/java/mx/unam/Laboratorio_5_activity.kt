package mx.unam

import android.app.Activity
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import mx.unam.databinding.ActivityLaboratorio5Binding


class Laboratorio_5_activity : AppCompatActivity() {
    private lateinit var binding: ActivityLaboratorio5Binding
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        binding= ActivityLaboratorio5Binding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return super.onSupportNavigateUp()

    }
}
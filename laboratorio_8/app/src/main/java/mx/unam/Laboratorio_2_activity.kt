package mx.unam

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class Laboratorio_2_activity : AppCompatActivity(), TextToSpeech.OnInitListener {
    var texto: TextToSpeech?=null;
    override fun onCreate(saveInstanceState: Bundle?) {
        super.onCreate(saveInstanceState)
        setContentView(R.layout.activity_laboratorio2)
        texto= TextToSpeech(this, this)
        findViewById<Button>(R.id.btnEjecutar).setOnClickListener {
            hablar()
        }
    }
    override fun onInit(p0: Int){
    if(p0== TextToSpeech.SUCCESS){
        findViewById<TextView>(R.id.textView_1).text="Si puedo hablar"
        val localSpanish= Locale("spa", "MEX")
        texto!!.setLanguage(localSpanish)
    }else{
        findViewById<TextView>(R.id.textView_1).text="No puedo hablar"

    }
    }
    private fun hablar(){
        var mensaje:String=findViewById<TextView>(R.id.textView_1).text.toString();
        texto!!.speak(mensaje, TextToSpeech.QUEUE_FLUSH, null, "")



    }
}
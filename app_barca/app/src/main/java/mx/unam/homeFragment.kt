package mx.unam

import android.R.attr.description
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.unam.databinding.FragmentHomeBinding
import okhttp3.Dispatcher
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Duration
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.Inflater
import kotlin.jvm.java
import kotlin.time.Instant


class homeFragment : Fragment() {
    private var_binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    //variables de la plantilla
    private var adapter:MaterialAdapter? = null
    private var listaTarjetas = ArrayList<Card>()

    // variables del contador
    private val MI_API_KEY = "45jkml32qedb535pm245zs"
    private var temporizadorJob: Job? = null
    private val CANAL_ID = "partidos_barca_canal"

    //lanzador para pedir el permiso de notificaciones
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ){isGranted:Boolean->
       if(isGranted){
           Log.d("PERMISOS","Notificaciones permitidas por el usuario")
       }else{
           Log.w("PERMISOS","Notificaciones deneganadas.No sonara la alarma del partido.")
       }
    }

    override fun onCreateView(inflater: LayoutInflater, container:ViewGrop?,
                              savedInstanceState: Bundle?): View{
        _binding = FragmentHomeBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.alpha =0f
        binding.cardProximoPartido.alpha = 0f

        // 1.Iniciar logica de plantilla
        if(listaTarjetas.isEmpty()){
            descargarPlantillaReal()
        }
        if(adapter == null){
            adapter=MaterialAdapter(requireContext(),listaTarjetas))
        }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext(),
            linearLayoutManager.Horizontal,false)
        binding.recyclerView.setItemViewCacheSize(30)

        //2.iniciar wallpapers
        configurarBotonesWallpapers()

        //3.iniciar contador y notificaciones
        solicitarPermisosNotificaciones()
        crearCanalNotificaciones()


        //4.estado de carga para el nuevo diseño
        binding.tvLocalNombre.text = "Cargando..."
        binding.tvVisitanteNombre.text = "Cargando..."
        binding.ivLocalCrest.setImageResource(R.drawable.escudo)
        binding.ivVisitanteCrest.setImageResource(R.drawable.escudo)


        //5.configurar el pull-to-refresh
        //le ponemos los colores del barca al circulo de carga
        binding.swipeRefreshLayout.setColorSchemaColors(
            android.graphics.Color.parseColor("#004d98"),
            android.graphics.Color.parseColor("#A50044")
        )

        //que pasa cuando el usuario arrastra hacia abajo
        binding.swipeRefreshLayout.setOnRefreshListener{
            //volvemos a ejecutar las peticiones de red
            buscarProximoPartido()
            descargarPlatillaReal()
        }
        buscarProximoPartido()
    }

    //logica del contador (api+reloj)

    private fun buscarProximoPartido(){
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.football-data.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(FootballDataApi::class.java)

        lifecycleScope.launch(Dispatcher.IO) {
            try {
                val respuesta = api.obtenerPartidosBarcelona(MI_API_KEY)
                val ahora = Instant.now()

                withContext(Dispatchers.Main) {
                    val partidos = respuesta.matches ?:return@withContext

                    //1.revisar si hay partido en vivo o en pausa(mediotiempo)
                    val partidoEnVivo = partidos.find {it.status == "IN_PLAY" || it.status == "PAUSED"
                    }if (partidoEnVivo != null) {
                        mostrarMarcador(partidoEnVivo, esEnVivo=true)
                        return@withContext
                    }
                    //2.revisar si hay un partido terminado hace menos de 24 horas
                    //filtramos los terminados y buscamos el mas reciente

                    val partidoTerminado = partidos.filter{it.status == "FINISHED"}
                        .maxByOrNull{Instant.parse(it.utcDate!!)}

                    if(partidoTerminado !=null){
                        val inicioPartido = Instant.parse(partidoTerminado.utcDate)
                        //calculamos si han pasado menos de 26 horas desde el inicio (2h de partido + 24h de margen)
                        val horasDesdeInicio = Duration.between(inicioPartido,ahora).toHours()

                        if(horasDesdeInicio <=26){
                            mostrarMarcador(partidoTerminado, esEnVivo=false)
                            return@withContext
                        }
                    }

                    //3. si no hay vivo ni reciente, mostramos el proximo partido (contador)

                    val proximoPartido = partidos.find{
                        (it.status == "TIMED" || it.status == "SCHEDULED") && Instant.parse(it.utcDate).isAfter(ahora)
                    }if(proximoPartido != null){
                        mostrarContadorProximo(proximoPartido)
                    }
                }
            }catch(e: Exception){
                Log.e("HOME_API", "Error al cargar proximo partido: ${e.message}")
                withContext(Dispatchers.Main){
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            }
        }
    }

    //funcion para mostrar marcador en vivo o finalizado
    private fun mostrarMarcador(match:MatchApi,esEnVivo:Boolean){
        binding.swipeRefreshLayaout.isRefreshing = false
        temporizadorJob?.cancel()  //apagamos el reloj

        //alternar visibilidad de contenedores
        binding.layoutContador.visibility = View.GONE
        binding.layoutMarcador.visibility = View.VISIBLE
        binding.cardProximoPartido.visibility = View.VISIBLE

        //escudos y nombres
        binding.tvLocalNombre.text = match.homeTeam?.name
        binding.ivLocalCrest.load(match.homeTeam?.crest){
            placeholder(R.drawable.escudo)}
        //estado amarillo parpadeante si es en vivo, blanco si termino
        if(esEnVivo){
            binding.tvEstadoPartido.text = "\uD83D\uDD34 EN VIVO"
            binding.tvEstadoPartido.setTextColor(android.graphics.Color.parseColor("#FFFF00"))
        }else{
            binding.tvEstadoPartido.text = "FINALIZADO"
            binding.tcEstadoPartido.setTextColor(android.graphics.Color,WHITE)
        }
        //marcador (goles local- goles visitante)
        val golesLocal = match.score?.fullTime?.home ?: 0
        val golesVisitante = match.score?.fullTime?.away ?: 0
        binding.tvResultado.text = "$golesLocal - $golesVisitante"

        Log.d("DEBUG_API_GOLES","Marcador recibido: $golesLocal - $golesVisitante")
        Log.d("DEBUG_API_GOLES", "Lista de goleadores enviada por API:${match.goals}")

        //lista de goleadores
        var textoGoleadores = ""
        match.goals?.forEach{gol->
            val nomrbreJugador = gol.scorer?.name ?:"Jugador"
            val minuto = gol.minute ?:0
            textoGoleadores += "$nombreJugador ($minuto')\n"
        }
        if(textoGoleadores.isEmpty()){
            binding.tvGoleadores.text=""
        }else{
            binding.tvGoleadores.text = textoGoleadores.trim()
        }

        //footer fecha
        val instantePartido = Instant.parse(match.utcDAte)
        actualizarFooterFecha(instantePartido)
        binding.cardProximoPartido.animate().alpha(1f).setDuration(600).start

    }

    //funcion para mostrar contador
    private fun mostrarContadorProximo(match:MatchApi) {
        binding.swipeRefreshLayout.isRefreshing = false

        //alternar visibilidad
        binding.layoutMarcador.visibility = View.GONE
        binding.layoutContador.visibility = View.VISIBLE
        binding.cardProximoPartido.visibility = View.VISIBLE

        binding.tvLocalNombre.text = match.homeTeam?.name
        binding.ivLocalCrest.load(match.homeTeam?.crest){
            placeholder(R.drawable.escudo)}

        binding.tvVisitanteNombre.text = match.awayTeam?.name
        binding.ivVisitanteCrest.load(match.awayTeam?.crest){
            placeholder(R.drawable.escudo)}

        val instantePartido = Instant.parse(match.utcDate)
        actualizarFooterFecha(instantePartido)

        iniciarContador(instantePartido, match.homeTeam?.name, match.awayTeam?.name)
        binding.cardProximoPartido.animate().alpha(1f).setDuration(600).start()
    }

    //funcion auxiliar para no repetir el codigo de footer
    private fun actualizarFooterFecha(instante: Instant){
        val fechaLocal = instante.atZone(ZoneId.systemDefault())
        val formatoDia = DateTimeFormatter.ofPattern("dd")
        val formatoMes = DateTimeFormatter.ofPattern("MMMM", Locale("es", "ES"))
        val formatoHora = DateTimeFormatter.ofPattern("HH:mm")

        binding.tvDiaNumero.text = fechaLocal.format(formatoDia)
        binding.tvDiaMes.text = fechaLocal.format(formatoMes).uppercase()
        binding.tvHoraNumero.text = fechaLocal.format(formatoHora)
    }

    private fun iniciarContador(matchTime: Instant,local:String?, visitante:String?){
        temporizadorJob?.cancel()

        temporizadorJob = lifecycleScope.launch{
            while(isActive){
                val ahora = Instant.now()
                val duracion = Duration.between(ahora, matchTime)
                val totalSegundos = duracion.seconds

                if(totalSegundos <=0){
                    //si ya empezo, ocultamos todo el layout de los cuadritos

                    binding.layoutContador.visibility = View.GONE
                    break
                }

            //calculo de tiempos
            val dias = duracion.toDays()
            val horas = duracion.toHours() %24
            val minutos = duracion.toMinutes() %60
            val segundos = duracion.seconds %60


            //asignacion a las cajas del nuevo diseño (con 2 digitos siempre)

            binding.tvDias.text = String.format("%02d", dias)
            binding.tvHoras.text = String.format("%02d", horas)
            binding.tvMinutos.text = String.format("%02d", minutos)
            binding.tvSegundos.text = String.format("%02d", segundos)


            //logica de  notificacion a los 5 minutos(300 segundos)
            if(totalSegundos==300L){
                enviarNotificacion("¡El partido esta por empezar!", "$local vs $visitante comienza en 5 minutos.")
            }
                delay(1000)
            }
        }

    }

    private fun crearCanalNotificaciones(){
        if(Build.VERSION.SDK_INT>= Build.VERSION_CODES.O){
            val channel = NotificationChannel(CANAL_ID,"Partidos", NotificationManager.IMPORTANCE_HIGH)).apply{
                description = "Avisos de inicio de partido"
            }
            val notificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE)as NotificationManager
                notificationManager.createNotificationChannel(channel)

        }
    }


    private fun enviarNotificacion(titulo: String, mensaje: String){
        val builder =  NotificationCompat.Builder(requireContext(),CANAL_ID)
            .setSmallIcon(R.drawable.escudo)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager =
            requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(101, builder.build())
    }

    //logica de plantilla y wallpapers

    private fun descargarPlantillaReal(){
        val retrofit = Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(FootballApiService::class.java)

        lifecycleScope.launch(Dispatcher.IO){

        }
    }







}
}
}
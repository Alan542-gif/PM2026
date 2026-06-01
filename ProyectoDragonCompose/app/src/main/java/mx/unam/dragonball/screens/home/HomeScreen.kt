package mx.unam.dragonball.screens.home

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import mx.unam.dragonball.data.api.RetrofitClient
import mx.unam.dragonball.data.model.Character
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {

    var nombreBusqueda by remember {
        mutableStateOf("")
    }

    var personaje by remember {
        mutableStateOf<Character?>(null)
    }

    var mensajeError by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()



        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = nombreBusqueda,
                onValueChange = {
                    nombreBusqueda = it
                },
                label = {
                    Text("Nombre del personaje")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {

                    scope.launch {

                        try {

                            personaje = null
                            mensajeError = ""

                            val nombreLimpio = nombreBusqueda.trim()

                            if (nombreLimpio.isEmpty()){
                                mensajeError = "Ingrese un nombre"
                                return@launch
                            }

                            val response =
                                RetrofitClient.api.searchCharacter(
                                    nombreLimpio
                                )

                            if (response.isSuccessful) {

                                personaje =
                                    response.body()?.firstOrNull()

                                if(personaje == null){
                                    mensajeError =
                                        "Personaje no encontrado"

                                }
                            }

                        } catch (e: Exception) {

                            mensajeError =
                                "Error al buscar el personaje"

                            e.printStackTrace()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if(mensajeError.isNotEmpty()){
                Text(
                    text = mensajeError,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            personaje?.let { personajeActual ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        AsyncImage(
                            model = personajeActual.image,
                            contentDescription = personajeActual.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = personajeActual.name,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Raza: ${personajeActual.race}")

                        Text("Género: ${personajeActual.gender}")

                        Text("Base KI: ${personajeActual.ki}")

                        Text("Total KI: ${personajeActual.maxKi}")

                        Text("Afiliación: ${personajeActual.affiliation}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar Sesión")
            }
        }
}
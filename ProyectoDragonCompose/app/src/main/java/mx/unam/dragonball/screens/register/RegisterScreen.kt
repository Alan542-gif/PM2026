package mx.unam.dragonball.screens.register

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton


@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit
){

    var nombre by remember {mutableStateOf("")}
    var apellidoP by remember {mutableStateOf("")}
    var apellidoM by remember {mutableStateOf("")}
    var usuario by remember {mutableStateOf("")}
    var correo by remember {mutableStateOf("")}
    var password by remember {mutableStateOf("")}

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Registro",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = {nombre = it},
            label = {Text("Nombre")}
        )

        OutlinedTextField(
            value = apellidoP,
            onValueChange = {apellidoP = it},
            label = {Text("Apellido Paterno")}
        )

        OutlinedTextField(
            value = apellidoM,
            onValueChange = {apellidoM = it},
            label = {Text("Apellido Materno")}
        )

        OutlinedTextField(
            value = usuario,
            onValueChange = {usuario = it},
            label = {Text("Usuario")}
        )

        OutlinedTextField(
            value = correo,
            onValueChange = {correo = it},
            label = {Text("Correo")}
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            trailingIcon = {

                val image = if (passwordVisible)
                    Icons.Filled.Visibility
                else
                    Icons.Filled.VisibilityOff

                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        imageVector = image,
                        contentDescription = "Mostrar contraseña"
                    )
                }
            }
        )

        Button(
            onClick = {

                if(correo.isNotEmpty() && password.isNotEmpty()){

                    auth.createUserWithEmailAndPassword(
                        correo.trim(),
                        password.trim()
                    ).addOnSuccessListener {

                        val  datosUsuario = hashMapOf(
                            "nombre" to nombre.trim(),
                            "apellidoP" to apellidoP.trim(),
                            "apellidoM" to apellidoM.trim(),
                            "usuario" to usuario.trim(),
                            "correo" to correo.trim()
                        )

                        firestore.collection("usuarios")
                            .document(auth.currentUser!!.uid)
                            .set(datosUsuario)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    "Registro exitoso",
                                    Toast.LENGTH_SHORT
                                ).show()
                                auth.signOut()
                                onRegisterSuccess()
                            }
                    }.addOnFailureListener {

                        Toast.makeText(
                            context,
                            it.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear Cuenta")
        }


    }
}
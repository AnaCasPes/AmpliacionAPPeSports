package com.example.practica3


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaPrincipal()
                }
            }
        }
    }
}

data class Jugador(
    val id: Int,
    val nombre: String,
    val nickname: String,
    val rol: String,
    val edad: String,
    val nivel: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal() {
    val jugadores = remember {
        mutableStateListOf<Jugador>(
            Jugador(1, "Alejandro", "AlexPro", "Atacante", "21", "87"),
            Jugador(2, "Carlos", "ShadowX", "Defensor", "24", "91"),
            Jugador(3, "Marta", "MartaGG", "Soporte", "20", "84"),
            Jugador(4, "Martín", "Destroyer", "Atacante", "23", "89"),
            Jugador(5, "Patricia", "PatriYh", "Soporte", "30", "90")
        )
    }

    var nombreInput by rememberSaveable { mutableStateOf("") }
    var nicknameInput by rememberSaveable { mutableStateOf("") }
    var rolInput by rememberSaveable { mutableStateOf("") }
    var edadInput by rememberSaveable { mutableStateOf("") }
    var nivelInput by rememberSaveable { mutableStateOf("") }


    var mensajeError by rememberSaveable { mutableStateOf("") }

    var siguienteId by rememberSaveable { mutableStateOf(6) }

    var editNombre by rememberSaveable { mutableStateOf("") }
    var editNickname by rememberSaveable { mutableStateOf("") }
    var editRol by rememberSaveable { mutableStateOf("") }
    var editEdad by rememberSaveable { mutableStateOf("") }
    var editNivel by rememberSaveable { mutableStateOf("") }
    var jugadorAEditar by rememberSaveable { mutableStateOf<Jugador?>(null) }
    var jugadorAEliminar by rememberSaveable { mutableStateOf<Jugador?>(null) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TEAM TITANS",
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = nombreInput,
            onValueChange = { nombreInput = it },
            label = { Text("Nombre del jugador") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = nicknameInput,
            onValueChange = { nicknameInput = it },
            label = { Text("Nickname del jugador") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = rolInput,
            onValueChange = { rolInput = it },
            label = { Text("Rol del jugador") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        )
        {
            OutlinedTextField(
                value = edadInput,
                onValueChange = { edadInput = it },
                label = { Text("Edad del jugador") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = nivelInput,
                onValueChange = { nivelInput = it },
                label = { Text("Nivel del jugador") },
                modifier = Modifier.weight(1f)
            )

        }
        Spacer(modifier = Modifier.height(10.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mensajeError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                if (nombreInput.isBlank()) {
                    mensajeError = "Escribe el nombre"
                }else if (nicknameInput.isBlank()) {
                    mensajeError = "Escriibe el nickname"
                }else if (rolInput.isBlank()) {
                    mensajeError = "Escribe el rol"
                }else if(edadInput.isBlank()) {
                    mensajeError = "Escribe la edad"
                }else if (nivelInput.isBlank()){
                    mensajeError="Escribe el nivel"
                } else {
                    jugadores.add(
                        Jugador(
                            id = siguienteId,
                            nombre = nombreInput,
                            nickname = nicknameInput,
                            rol = rolInput,
                            edad = edadInput,
                            nivel = nivelInput
                        )
                    )
                    siguienteId++
                    nombreInput = ""
                    nicknameInput = ""
                    rolInput = ""
                    edadInput = ""
                    nivelInput = ""
                    mensajeError=""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Añadir jugador")
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Cantidad de jugadores: ${jugadores.size}"
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = jugadores,
                key = { it.id }
            ) { jugador ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(10.dp)
                        ) {

                            Text(
                                text = "${jugador.id}",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = jugador.nombre,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = jugador.nickname,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = jugador.rol,
                                fontWeight = FontWeight.Bold
                            )

                        }
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(onClick = {
                                jugadorAEditar = jugador
                                editNombre = jugador.nombre
                                editNickname = jugador.nickname
                                editRol = jugador.rol
                                editEdad = jugador.edad
                                editNivel = jugador.nivel
                            }) {
                                Text("Editar")
                            }


                        Button(onClick = {
                            jugadorAEliminar = jugador
                        }) {
                            Text(
                                text = "Eliminar"
                            )
                        }}
                    }
                }
            }
        }
    }

    if (jugadorAEliminar != null) {
        AlertDialog(
            onDismissRequest = { jugadorAEliminar = null },
            title = { Text("Eliminar jugador") },
            text = { Text("¿Estás seguro de que deseas eliminar a ${jugadorAEliminar?.nickname}?") },
            confirmButton = {
                TextButton(onClick = {
                    jugadores.remove(jugadorAEliminar)
                    jugadorAEliminar = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { jugadorAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }


    if (jugadorAEditar != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Editando a: ${jugadorAEditar?.nickname}",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = editNombre,
                    onValueChange = { editNombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editNickname,
                    onValueChange = { editNickname = it },
                    label = { Text("Nickname") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editRol,
                    onValueChange = { editRol = it },
                    label = { Text("Rol") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editEdad,
                    onValueChange = { editEdad = it },
                    label = { Text("Edad") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editNivel,
                    onValueChange = { editNivel = it },
                    label = { Text("Nivel") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { jugadorAEditar = null }) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))


                    Button(onClick = {
                        if (editNombre.isNotBlank() && editNickname.isNotBlank() && editRol.isNotBlank()) {
                            jugadores.replaceAll { jugador ->
                                if (jugador.id == jugadorAEditar?.id) {
                                    jugador.copy(
                                        nombre = editNombre,
                                        nickname = editNickname,
                                        rol = editRol
                                    )
                                } else {
                                    jugador
                                }
                            }

                            jugadorAEditar = null
                        }
                    }) {
                        Text("Guardar cambios")
                    }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Spacer(modifier = Modifier.height(4.dp))
    }

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PantallaPrincipal()
    }

package com.example.practica3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay

sealed interface Ruta
data object Listado : Ruta
data object Alta : Ruta

data class Jugador(
    val id: Int,
    val nombre: String,
    val nickname: String,
    val rol: String,
    val edad: String,
    val nivel: String
)

class EquipoViewModel : ViewModel() {
    val nombreEquipo: String = "TEAM TITANS"

    val jugadores = mutableStateListOf(
        Jugador(1, "Alejandro", "AlexPro", "Atacante", "21", "87"),
        Jugador(2, "Carlos", "ShadowX", "Defensor", "24", "91"),
        Jugador(3, "Marta", "MartaGG", "Soporte", "20", "84"),
        Jugador(4, "Martín", "Destroyer", "Atacante", "23", "89"),
        Jugador(5, "Patricia", "PatriYh", "Soporte", "30", "90")
    )

    private var siguienteId by mutableIntStateOf(6)

    fun agregarJugador(
        nombre: String,
        nickname: String,
        rol: String,
        edad: String,
        nivel: String
    ) {
        jugadores.add(
            Jugador(
                id = siguienteId,
                nombre = nombre.trim(),
                nickname = nickname.trim(),
                rol = rol.trim(),
                edad = edad.trim(),
                nivel = nivel.trim()
            )
        )
        siguienteId++
    }

    fun eliminarJugador(jugador: Jugador) {
        jugadores.removeAll { it.id == jugador.id }
    }

    fun editarJugador(
        id: Int,
        nombre: String,
        nickname: String,
        rol: String,
        edad: String,
        nivel: String
    ) {
        val index = jugadores.indexOfFirst { it.id == id }
        if (index != -1) {
            jugadores[index] = jugadores[index].copy(
                nombre = nombre.trim(),
                nickname = nickname.trim(),
                rol = rol.trim(),
                edad = edad.trim(),
                nivel = nivel.trim()
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavegacion()
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavegacion(
    equipoViewModel: EquipoViewModel = viewModel()
) {
    val backStack = remember { mutableStateListOf<Ruta>(Listado) }

    val volverAlListado: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = volverAlListado,
        entryProvider = entryProvider {
            entry<Listado> {
                PantallaListado(
                    nombreEquipo = equipoViewModel.nombreEquipo,
                    jugadores = equipoViewModel.jugadores,
                    onIrAlta = {
                        backStack.add(Alta)
                    },
                    onEliminarJugador = { jugador ->
                        equipoViewModel.eliminarJugador(jugador)
                    },
                    onEditarJugador = { id, nombre, nickname, rol, edad, nivel ->
                        equipoViewModel.editarJugador(id, nombre, nickname, rol, edad, nivel)
                    }
                )
            }
            entry<Alta> {
                PantallaAlta(
                    onGuardarJugador = { nombre, nickname, rol, edad, nivel ->
                        equipoViewModel.agregarJugador(nombre, nickname, rol, edad, nivel)
                        volverAlListado()
                    },
                    onCancelar = volverAlListado
                )
            }
        }
    )
}

@Composable
fun PantallaListado(
    nombreEquipo: String,
    jugadores: List<Jugador>,
    onIrAlta: () -> Unit,
    onEliminarJugador: (Jugador) -> Unit,
    onEditarJugador: (Int, String, String, String, String, String) -> Unit
) {
    var jugadorAEliminar by rememberSaveable { mutableStateOf<Jugador?>(null) }
    var jugadorAEditar by rememberSaveable { mutableStateOf<Jugador?>(null) }

    var editNombre by rememberSaveable { mutableStateOf("") }
    var editNickname by rememberSaveable { mutableStateOf("") }
    var editRol by rememberSaveable { mutableStateOf("") }
    var editEdad by rememberSaveable { mutableStateOf("") }
    var editNivel by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = nombreEquipo,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Cantidad de jugadores: ${jugadores.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onIrAlta,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Añadir jugador")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (jugadores.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay jugadores en la plantilla. Pulsa «Añadir jugador» para crear el primero.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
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
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "#${jugador.id} · ${jugador.nickname}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "Nombre: ${jugador.nombre}")
                                Text(text = "Rol: ${jugador.rol}")
                                Text(text = "Edad: ${jugador.edad} | Nivel: ${jugador.nivel}")
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        jugadorAEditar = jugador
                                        editNombre = jugador.nombre
                                        editNickname = jugador.nickname
                                        editRol = jugador.rol
                                        editEdad = jugador.edad
                                        editNivel = jugador.nivel
                                    }
                                ) {
                                    Text("Editar")
                                }

                                Button(
                                    onClick = {
                                        jugadorAEliminar = jugador
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }

        jugadorAEditar?.let { actual ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Editando a: ${actual.nickname}",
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
                        Button(
                            onClick = {
                                if (
                                    editNombre.isNotBlank() &&
                                    editNickname.isNotBlank() &&
                                    editRol.isNotBlank() &&
                                    editEdad.isNotBlank() &&
                                    editNivel.isNotBlank()
                                ) {
                                    onEditarJugador(
                                        actual.id,
                                        editNombre,
                                        editNickname,
                                        editRol,
                                        editEdad,
                                        editNivel
                                    )
                                    jugadorAEditar = null
                                }
                            }
                        ) {
                            Text("Guardar cambios")
                        }
                    }
                }
            }
        }
    }

    jugadorAEliminar?.let { objetivo ->
        AlertDialog(
            onDismissRequest = { jugadorAEliminar = null },
            title = { Text("Eliminar jugador") },
            text = { Text("¿Estás seguro de que deseas eliminar a ${objetivo.nickname}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarJugador(objetivo)
                        jugadorAEliminar = null
                    }
                ) {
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
}

@Composable
fun PantallaAlta(
    onGuardarJugador: (String, String, String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    var nombreInput by rememberSaveable { mutableStateOf("") }
    var nicknameInput by rememberSaveable { mutableStateOf("") }
    var rolInput by rememberSaveable { mutableStateOf("") }
    var edadInput by rememberSaveable { mutableStateOf("") }
    var nivelInput by rememberSaveable { mutableStateOf("") }
    var mensajeError by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ALTA DE JUGADOR",
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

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
        ) {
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

        if (mensajeError.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mensajeError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                mensajeError = when {
                    nombreInput.isBlank() -> "Escribe el nombre"
                    nicknameInput.isBlank() -> "Escribe el nickname"
                    rolInput.isBlank() -> "Escribe el rol"
                    edadInput.isBlank() -> "Escribe la edad"
                    nivelInput.isBlank() -> "Escribe el nivel"
                    else -> ""
                }

                if (mensajeError.isBlank()) {
                    onGuardarJugador(
                        nombreInput,
                        nicknameInput,
                        rolInput,
                        edadInput,
                        nivelInput
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onCancelar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MaterialTheme {
        AppNavegacion()
    }
}
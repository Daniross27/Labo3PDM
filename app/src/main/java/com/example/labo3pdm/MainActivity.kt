package com.example.labo3pdm

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.labo3pdm.ui.theme.Labo3PDMTheme

val nombresGlobal = mutableStateListOf<String>()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Labo3PDMTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "main_graph",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        navigation(startDestination = "menu", route = "main_graph") {
                            composable("menu") {
                                MenuScreen(
                                    onIrLista = { navController.navigate("lista") },
                                    onIrSensores = { navController.navigate("sensores") }
                                )
                            }
                            composable("lista") {
                                NameListScreen(
                                    onVolver = { navController.popBackStack() },
                                    onVerDetalle = { id -> navController.navigate("detail/$id") }
                                )
                            }
                            composable("sensores") {
                                SensorScreen(onVolver = { navController.popBackStack() })
                            }
                            composable(
                                route = "detail/{itemId}",
                                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
                            ) { entry ->
                                val itemId = entry.arguments?.getInt("itemId") ?: 0
                                DetailScreen(itemId = itemId, onVolver = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuScreen(onIrLista: () -> Unit, onIrSensores: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F0))
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("👋 Hola!", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
        Spacer(modifier = Modifier.height(4.dp))
        Text("¿Qué querés hacer?", fontSize = 16.sp, color = Color(0xFF888888))

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onIrLista,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7043))
        ) {
            Text("📋  Ver lista de nombres", fontSize = 16.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onIrSensores,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
        ) {
            Text("📱  Ver sensores", fontSize = 16.sp, color = Color.White)
        }
    }
}

@Composable
fun NameListScreen(onVolver: () -> Unit, onVerDetalle: (Int) -> Unit) {
    val usuario = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F0))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text("📋 Nombres", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = usuario.value,
            onValueChange = { usuario.value = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Escribe un nombre...") },
            label = { Text("Nombre") },
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (usuario.value.isNotBlank()) {
                    nombresGlobal.add(usuario.value)
                    usuario.value = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7043))
        ) {
            Text("Guardar", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lista (${nombresGlobal.size})", fontWeight = FontWeight.Bold, color = Color(0xFF555555))
            Button(
                onClick = { nombresGlobal.clear() },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) {
                Text("Borrar todo", color = Color.White, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(nombresGlobal) { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}.  $item", fontSize = 15.sp, color = Color(0xFF333333))
                    Button(
                        onClick = { onVerDetalle(index + 1) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
                    ) {
                        Text("Ver", color = Color.White, fontSize = 13.sp)
                    }
                }
                HorizontalDivider(color = Color(0xFFDDDDDD))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
        ) {
            Text("← Volver", color = Color.White)
        }
    }
}

@Composable
fun SensorScreen(onVolver: () -> Unit) {
    val context = LocalContext.current
    val x = remember { mutableFloatStateOf(0f) }
    val y = remember { mutableFloatStateOf(0f) }
    val z = remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                x.floatValue = event.values[0]
                y.floatValue = event.values[1]
                z.floatValue = event.values[2]
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F0))
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📱 Sensores", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
        Text("Acelerómetro", fontSize = 14.sp, color = Color(0xFF888888))

        Spacer(modifier = Modifier.height(32.dp))

        Text("X:  ${"%.2f".format(x.floatValue)}", fontSize = 20.sp, color = Color(0xFF000000))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Y:  ${"%.2f".format(y.floatValue)}", fontSize = 20.sp, color = Color(0xFF000000))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Z:  ${"%.2f".format(z.floatValue)}", fontSize = 20.sp, color = Color(0xFF000000))

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF888888))
        ) {
            Text("← Volver", color = Color.White)
        }
    }
}

@Composable
fun DetailScreen(itemId: Int, onVolver: () -> Unit) {
    val nombre = nombresGlobal.getOrNull(itemId - 1) ?: "Desconocido"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F0))
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Nombre #$itemId", fontSize = 14.sp, color = Color(0xFF888888))
        Spacer(modifier = Modifier.height(4.dp))
        Text(nombre, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7043))
        ) {
            Text("← Volver", color = Color.White)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    Labo3PDMTheme { MenuScreen(onIrLista = {}, onIrSensores = {}) }
}

@Preview(showBackground = true)
@Composable
fun NameListScreenPreview() {
    Labo3PDMTheme { NameListScreen(onVolver = {}, onVerDetalle = {}) }
}

@Preview(showBackground = true)
@Composable
fun SensorScreenPreview() {
    Labo3PDMTheme { SensorScreen(onVolver = {}) }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    Labo3PDMTheme { DetailScreen(itemId = 1, onVolver = {}) }
}
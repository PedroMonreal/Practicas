package com.example.practica4

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

// Definiciones de Rutas
object Routes {
    const val SPLASH = "splash"
    const val CONFERENCE_SELECTOR = "selector"
    const val TEAM_LIST = "teamlist/{conference}"
    const val TEAM_DETAIL = "teamdetail/{teamName}"
}

// Colores de Conferencia para los botones (tomados de DataEquipos)
private val COLOR_AFC = Color(0xFF00143F)
private val COLOR_NFC = Color(0xFFD50A0A)

// --- A. SplashScreen Composable ---
@Composable
fun SplashScreen(navController: NavController) {

    LaunchedEffect(key1 = true) {
        delay(2000L)
        navController.popBackStack()
        navController.navigate(Routes.CONFERENCE_SELECTOR)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COLOR_AFC),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.nfl_logo),
            contentDescription = "Logo de la NFL",
            modifier = Modifier.size(200.dp).padding(bottom = 16.dp)
        )
        Text(
            text = "NFL App",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = COLOR_NFC
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Cargando información de equipos...",
            fontSize = 18.sp,
            color = Color.LightGray
        )
    }
}

// -ConferenceSelectorScreen Composable (2 Columnas)
@Composable
fun ConferenceSelectorScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(id = R.drawable.nfl_logo),
            contentDescription = "Logo de la NFL",
            modifier = Modifier
                .size(250.dp) // Un tamaño moderado
                .padding(bottom = 24.dp)
        )

        Text(
            text = "Selecciona una Conferencia",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 40.dp),
            color = Color.Black
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Botón AFC
            Button(
                onClick = { navController.navigate("teamlist/AFC") },
                colors = ButtonDefaults.buttonColors(containerColor = COLOR_AFC),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .height(150.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.afc_logo),
                        contentDescription = "Logo AFC",
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "AFC", fontSize = 20.sp, textAlign = TextAlign.Center)
                }
            }
            // Botón NFC
            Button(
                onClick = { navController.navigate("teamlist/NFC") },
                colors = ButtonDefaults.buttonColors(containerColor = COLOR_NFC),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
                    .height(150.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.nfc_logo),
                        contentDescription = "Logo NFC",
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "NFC", fontSize = 20.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// TeamListScreen Composable (Colores Dinámicos de Conferencia)
@Composable
fun TeamListScreen(navController: NavController, conference: String?) {

    val equiposFiltrados = DataEquipos.equipos.filter { it.conferencia == conference }
    val conferenceColor = DataEquipos.getConferenceColor(conference)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Equipos de la Conferencia ${conference ?: "..."}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            textAlign = TextAlign.Center,
            color = conferenceColor
        )

        Divider(color = conferenceColor, thickness = 2.dp)

        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            items(equiposFiltrados) { equipo ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            val encodedName = URLEncoder.encode(equipo.nombre, StandardCharsets.UTF_8.toString())
                            navController.navigate("teamdetail/$encodedName")
                        },
                    border = BorderStroke(2.dp, conferenceColor), // Borde Temático
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = equipo.imageId),
                            contentDescription = "Logo de ${equipo.nombre}",
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = equipo.nombre, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun ImageGalleryRow(images: List<Int>, teamColor: Color) {
    if (images.isEmpty()) return // No muestra nada si no hay imágenes

    // LazyRow es ideal para listas horizontales
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), // Espacio entre imágenes
        contentPadding = PaddingValues(horizontal = 16.dp) // Padding en los extremos
    ) {
        items(images) { imageId ->
            Card(
                modifier = Modifier.size(width = 150.dp, height = 100.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(2.dp, teamColor) // Borde temático
            ) {
                Image(
                    painter = painterResource(id = imageId),
                    contentDescription = null, // Descripción de contenido para accesibilidad
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // Recorta la imagen para llenar el espacio
                )
            }
        }
    }
}

// --- D. TeamDetailScreen Composable (Colores Dinámicos de Equipo) ---
@Composable
fun TeamDetailScreen(teamName: String?) {
    val decodedTeamName = teamName?.let { URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) }
    val equipo = DataEquipos.equipos.find { it.nombre == decodedTeamName }

    if (equipo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Equipo no encontrado", fontSize = 24.sp, color = Color.Red)
        }
        return
    }

    val teamColor = equipo.primaryColor // Color principal del equipo
    // 1. Crear un color de fondo muy suave (10% de opacidad)
    val backgroundColor = teamColor.copy(alpha = 0.1f)

    @Composable
    fun DetailItem(label: String, value: String) {
        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = teamColor)) {
                    append("$label: ")
                }
                withStyle(style = SpanStyle(fontSize = 18.sp, color = Color.DarkGray)) {
                    append(value)
                }
            },
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Divider(color = Color.LightGray, thickness = 1.dp)
    }

    // 2. Aplicar el color de fondo a todo el Composable principal
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor) // Fondo temático del equipo
            .padding(16.dp)
    ) {

        Image(
            painter = painterResource(id = equipo.imageId),
            contentDescription = "Logo de ${equipo.nombre}",
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 24.dp)
        )

        Text(
            text = equipo.nombre,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = teamColor,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .align(Alignment.CenterHorizontally)
        )

        ImageGalleryRow(images = equipo.galeria, teamColor = teamColor)

        // Contenedor para la información que permite desplazamiento
        Card(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White), // Fondo Blanco
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp), // Sombreado (Elevación)
            shape = RoundedCornerShape(12.dp) // Esquinas redondeadas suaves
        ) {
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                item {
                    DetailItem("Conferencia", equipo.conferencia)
                    DetailItem("Ciudad / Sede", equipo.ciudad)
                    DetailItem("Estadio", equipo.estadio)
                    DetailItem("Información", equipo.informacion)

                    Text(
                        text = "Datos Curiosos",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                        color = teamColor
                    )
                    Text(
                        text = equipo.informacionAdicional,
                        fontSize = 18.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
package com.example.practica4

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamListScreen(navController: NavController, conference: String?) {
    val equiposFiltrados = DataEquipos.equipos.filter { it.conferencia == conference }
    val conferenceColor = DataEquipos.getConferenceColor(conference)

    Scaffold(
        // Eliminamos el TopAppBar

        // Botón Flotante para regresar al selector de conferencia
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Acción de Navegación Segura: Regresar al selector y borrar pila
                    navController.navigate(Routes.CONFERENCE_SELECTOR) {
                        popUpTo(Routes.CONFERENCE_SELECTOR) { inclusive = true }
                    }
                },
                containerColor = conferenceColor, // Color del FAB según la conferencia
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Regresar a la selección",
                    tint = Color.White
                )
            }
        },
    ) { paddingValues ->

        // Contenido Principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                // Usamos el padding vertical del Scaffold
                .padding(paddingValues)
        ) {
            // Título de la lista (ahora un simple Text, sin TopAppBar)
            Text(
                text = "Equipos de la Conferencia ${conference ?: "..."}",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                textAlign = TextAlign.Center,
                color = conferenceColor
            )
            Divider(color = conferenceColor, thickness = 2.dp)

            // LazyColumn (la lista de equipos)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(equiposFiltrados) { equipo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable {
                                val encodedName = URLEncoder.encode(equipo.nombre, StandardCharsets.UTF_8.toString())
                                navController.navigate("teamdetail/$encodedName")
                            },
                        border = BorderStroke(2.dp, conferenceColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = equipo.imageId),
                                contentDescription = "Logo de ${equipo.nombre}",
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = equipo.nombre,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamDetailScreen(navController: NavController, teamName: String?) {
    val decodedTeamName = teamName?.let { URLDecoder.decode(it, StandardCharsets.UTF_8.toString()) }
    val equipo = DataEquipos.equipos.find { it.nombre == decodedTeamName } ?: return

    val teamColor = equipo.primaryColor
    val backgroundColor = teamColor.copy(alpha = 0.1f)
    val configuration = LocalConfiguration.current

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

    // Función de galería (DEBE ESTAR DEFINIDA EN SCREENS.KT)
    @Composable
    fun ImageGalleryRow(images: List<Int>, teamColor: Color) {
        if (images.isEmpty()) return

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(images) { imageId ->
                Card(
                    modifier = Modifier.size(width = 150.dp, height = 100.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, teamColor)
                ) {
                    Image(
                        painter = painterResource(id = imageId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }


    // 1. Usamos Scaffold para alojar el FAB
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.popBackStack() }, // ACCIÓN DE REGRESO
                containerColor = teamColor,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }
        },
    ) { paddingValues ->
        // Contenido principal de la pantalla
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(horizontal = 16.dp)
                // Aplica el padding del Scaffold (incluyendo espacio para el FAB)
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Logo y Nombre
            Image(
                painter = painterResource(id = equipo.imageId),
                contentDescription = "Logo de ${equipo.nombre}",
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 24.dp)
            )

            Text(
                text = equipo.nombre,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = teamColor,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Galería de Imágenes
            ImageGalleryRow(images = equipo.galeria, teamColor = teamColor)

            // Card Principal de Información
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    // Límite de altura para centrar el contenido y permitir el desplazamiento
                    .heightIn(max = (configuration.screenHeightDp * 0.7f).dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier

                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    item {
                        DetailItem("Conferencia", equipo.conferencia)
                        DetailItem("Ciudad / Sede", equipo.ciudad)
                        DetailItem("Estadio", equipo.estadio)
                        DetailItem("Información", equipo.informacion)

                        Text(
                            text = "Datos Curiosos ",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                            color = teamColor
                        )
                        Text(
                            text = equipo.informacionAdicional,
                            fontSize = 18.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
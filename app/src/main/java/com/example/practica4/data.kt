package com.example.practica4

import androidx.compose.ui.graphics.Color

data class EquipoNFL(
    val nombre: String,
    val conferencia: String,
    val ciudad: String,
    val estadio: String,
    val informacion: String,
    val informacionAdicional: String,
    val imageId: Int,
    val primaryColor: Color, // Color primario del equipo
    val galeria: List<Int>
)

object DataEquipos {
    // Definiciones de colores específicas de equipos (Usando códigos HEX representativos)
    private val COLOR_BILLS = Color(0xFF00338D)      // Azul de Bills
    private val COLOR_DOLPHINS = Color(0xFF008E97)   // Aqua de Dolphins
    private val COLOR_PATRIOTS = Color(0xFF002244)  // Azul marino de Patriots
    private val COLOR_JETS = Color(0xFF125740)      // Verde de Jets

    private val COLOR_COWBOYS = Color(0xFF003594)   // Azul de Cowboys
    private val COLOR_GIANTS = Color(0xFF0B2265)    // Azul de Giants
    private val COLOR_EAGLES = Color(0xFF004C54)    // Verde de Eagles
    private val COLOR_COMMANDERS = Color(0xFF5A1414) // Borgoña de Commanders

    // Colores de Conferencia (para botones/títulos de lista)
    private val COLOR_AFC_THEME = Color(0xFF00143F)
    private val COLOR_NFC_THEME = Color(0xFFD50A0A)

    val equipos: List<EquipoNFL> = listOf(
        // --- AFC EAST ---
        EquipoNFL(
            "Buffalo Bills", "AFC", "Orchard Park, NY (Buffalo)", "Highmark Stadium",
            "4 apariciones en Super Bowl (0 ganados), 2 Campeonatos AFL.",
            "Conocidos por su apasionada afición, 'The Bills Mafia'.",
            R.drawable.bills_logo, COLOR_BILLS,
            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "Miami Dolphins", "AFC", "Miami Gardens, FL (Miami)", "Hard Rock Stadium",
            "2 Títulos de Super Bowl (VII, VIII), la única temporada perfecta (1972).",
            "Tienen el récord de la única temporada invicta de la NFL (17-0 en 1972).",
            R.drawable.dolphins_logo, COLOR_DOLPHINS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "New England Patriots", "AFC", "Foxborough, MA (Boston)", "Gillette Stadium",
            "6 Títulos de Super Bowl (Líderes de la AFC), 11 Campeonatos de Conferencia.",
            "Dominaron la liga de 2001 a 2019 con la dupla Brady-Belichick.",
            R.drawable.patriots_logo, COLOR_PATRIOTS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "New York Jets", "AFC", "East Rutherford, NJ (Nueva York)", "MetLife Stadium",
            "1 Título de Super Bowl (III).",
            "Famosos por su victoria en el Super Bowl III, considerada una de las mayores sorpresas.",
            R.drawable.jets_logo, COLOR_JETS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),

        // --- NFC EAST ---
        EquipoNFL(
            "Dallas Cowboys", "NFC", "Arlington, TX (Dallas)", "AT&T Stadium",
            "5 Títulos de Super Bowl, 'El Equipo de América'.",
            "Una de las franquicias más valiosas y con mayor base de fans en el mundo.",
            R.drawable.cowboys_logo, COLOR_COWBOYS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "New York Giants", "NFC", "East Rutherford, NJ (Nueva York)", "MetLife Stadium",
            "4 Títulos de Super Bowl.",
            "Miembros fundadores de la NFL, con una rica historia de rivalidades.",
            R.drawable.giants_logo, COLOR_GIANTS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "Philadelphia Eagles", "NFC", "Filadelfia, PA", "Lincoln Financial Field",
            "1 Título de Super Bowl (LII).",
            "Conocidos por su afición intensa y su rivalidad histórica con los Cowboys.",
            R.drawable.eagles_logo, COLOR_EAGLES,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        ),
        EquipoNFL(
            "Washington Commanders", "NFC", "Landover, MD (Washington D.C.)", "FedExField",
            "3 Títulos de Super Bowl.",
            "Una de las franquicias históricas de la liga, fundada en 1932.",
            R.drawable.commanders_logo, COLOR_COMMANDERS,

            galeria = listOf(
                R.drawable.uno,
                R.drawable.dos,
                R.drawable.tres
            )
        )
    )

    fun getConferenceColor(conference: String?): Color {
        return when (conference) {
            "AFC" -> COLOR_AFC_THEME
            "NFC" -> COLOR_NFC_THEME
            else -> Color.Black
        }
    }
}
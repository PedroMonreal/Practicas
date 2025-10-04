package com.example.isr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale


val SatBluePrimary = Color(0xFF00569A)    // Azul oscuro principal
val SatBlueAccent = Color(0xFF0096C7)       // Azul de acento (para botones y títulos)
val BackgroundLight = Color(0xFFF9F9F9)    // Fondo claro

@Composable
fun ISRCalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = SatBluePrimary,
            onPrimary = Color.White,
            secondary = SatBlueAccent,
            background = BackgroundLight,
            surface = Color.White
        ),
        content = content
    )
}

// 1. Estructura de la Tarifa Quincenal del ISR
data class IsrBracket(
    val lowerLimit: Double,
    val upperLimit: Double,
    val fixedFee: Double,
    val taxRate: Double,
)

// 2. Tabla de Tarifas Quincenales de ISR (Ejemplo Simplificado e Ilustrativo - No oficial)
// **NOTA: ESTOS VALORES DEBEN SER ACTUALIZADOS CON LA TABLA OFICIAL DEL SAT**
val BIWEEKLY_ISR_TABLE = listOf(
    IsrBracket(0.01, 147.60, 0.00, 0.0192),
    IsrBracket(147.61, 1251.35, 2.83, 0.0640),
    IsrBracket(1251.36, 2194.02, 75.52, 0.1088),
    IsrBracket(2194.03, 2551.99, 178.60, 0.1600),
    IsrBracket(2552.00, 3052.79, 235.84, 0.1792),
    IsrBracket(3052.80, 6149.77, 326.24, 0.2136),
    IsrBracket(6149.78, 9687.56, 987.82, 0.2352),
    IsrBracket(9687.57, 18443.00, 1819.38, 0.3000),
    IsrBracket(18443.01, 24590.66, 4402.10, 0.3200),
    IsrBracket(24590.67, 73771.97, 6373.96, 0.3400),
    IsrBracket(73771.98, Double.MAX_VALUE, 23261.21, 0.3500)
)

// 3. Lógica Principal de Cálculo del ISR
fun calculateISR(grossSalary: Double): Pair<Double, IsrBracket?> {
    // Buscar el rango aplicable
    val bracket = BIWEEKLY_ISR_TABLE.find { grossSalary >= it.lowerLimit && (it.upperLimit == Double.MAX_VALUE || grossSalary <= it.upperLimit) }

    if (bracket == null) {
        return Pair(0.0, null)
    }

    // Cálculo del ISR
    val taxableBase = grossSalary - bracket.lowerLimit
    val marginalTax = taxableBase * bracket.taxRate
    val totalIsr = marginalTax + bracket.fixedFee

    // Redondear el ISR a dos decimales
    return Pair(String.format("%.2f", totalIsr).toDouble(), bracket)
}

// Función de utilidad para formatear a moneda
fun Double.toCurrency(locale: Locale = Locale("es", "MX")): String {
    return NumberFormat.getCurrencyInstance(locale).format(this)
}

// 4. Composable de la Interfaz de Usuario
@Composable
fun IsrCalculatorApp() {
    // Estado para el input del salario (Bruto - necesario para la lógica ISR)
    var salaryInput by remember { mutableStateOf("") }
    // Estado para el resultado del ISR
    var isrResult by remember { mutableStateOf(0.0) }
    var calculationError by remember { mutableStateOf<String?>(null) }

    // Función para manejar el cálculo (se llama solo con el botón)
    val performCalculation = {
        calculationError = null
        val salaryDouble = salaryInput.toDoubleOrNull()
        if (salaryDouble != null && salaryDouble > 0) {
            val (isr, _) = calculateISR(salaryDouble)
            isrResult = isr
        } else if (salaryInput.isNotEmpty()) {
            calculationError = "Ingrese un salario bruto quincenal válido."
            isrResult = 0.0
        } else {
            calculationError = "Debe ingresar el salario bruto quincenal."
            isrResult = 0.0
        }
    }

    // Usamos LazyColumn para asegurar que el contenido sea desplazable
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            // COMPONENTE DE IMAGEN DEL LOGO
            // **PASO 2: Aquí es donde debes cambiar el ID**
            // Si tu imagen se llama 'logo_app_blue.png' en 'res/drawable', usa R.drawable.logo_app_blue
            Image(
                // ¡CAMBIA ESTA LÍNEA!
                painter = painterResource(id = R.drawable.logo_sat),
                contentDescription = "Logo de la Aplicación",
                modifier = Modifier
                    .size(100.dp) // Ajusta el tamaño según sea necesario
                    .padding(top = 16.dp, bottom = 8.dp)
            )

            // Título
            Text(
                text = "Cálculo de ISR Quincenal",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SatBlueAccent, // Azul de acento
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // 1. Text Field para el Salario Bruto
            OutlinedTextField(
                value = salaryInput,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() || it == '.' }
                    salaryInput = filteredValue
                    isrResult = 0.0
                    calculationError = null
                },
                label = { Text("Salario Bruto Quincenal (\$)", color = SatBluePrimary) }, // Azul oscuro
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SatBluePrimary, // Azul oscuro
                    cursorColor = SatBluePrimary
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Mostrar Error si existe
            calculationError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // 2. Botón Calcular
            Button(
                onClick = performCalculation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SatBlueAccent), // Azul de acento
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp)
            ) {
                Text("CALCULAR", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }

            // 3. Text Field para mostrar el ISR
            OutlinedTextField(
                value = if (isrResult > 0) isrResult.toCurrency() else "",
                onValueChange = { /* Solo es para mostrar, no editar */ },
                label = { Text("Cantidad de ISR Retenido (\$)", color = SatBlueAccent) }, // Azul de acento
                readOnly = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SatBlueAccent, // Azul de acent                ),
                ),
                shape = RoundedCornerShape(12.dp)
            )

        }
    }
}

// 5. Activity Principal
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ISRCalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    IsrCalculatorApp()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IsrCalculatorPreview() {
    ISRCalculatorTheme {
        IsrCalculatorApp()
    }
}
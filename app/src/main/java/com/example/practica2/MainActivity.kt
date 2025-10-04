package com.example.practica2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practica2.ui.theme.Practica2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    val context = LocalContext.current
    var ValorA by remember { mutableStateOf("") }
    var ValorB by remember { mutableStateOf("") }
    var Resultado by remember { mutableStateOf("") }
    var Operation by remember { mutableStateOf<String?>(null) }

    fun clearAll() {
        ValorA = ""
        ValorB = ""
        Resultado = ""
        Operation = null
    }

    fun appendValue(value: String) {
        if (Resultado.isNotEmpty()) {
            clearAll()
        }

        if (value == "." && ValorA.contains(".")) return

        ValorA += value
    }

    fun CalculateResult(chaining: Boolean = false) {
        val num1Str = ValorB
        val num2Str = ValorA

        if (num1Str.isEmpty() || num2Str.isEmpty() || Operation == null) return

        try {
            val numA = num1Str.toDouble()
            val numB = num2Str.toDouble()
            val finalResult: Double = when (Operation) {
                "+" -> numA + numB
                "-" -> numA - numB
                else -> return
            }

            val formattedResult = if (finalResult % 1 == 0.0) {
                finalResult.toLong().toString()
            } else {
                finalResult.toString()
            }

            if (chaining) {
                ValorB = formattedResult
                ValorA = ""
                Resultado = ""
            } else {
                Resultado = formattedResult
                ValorA = ""
                ValorB = ""
                Operation = null
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(context, "Error de formato de número", Toast.LENGTH_SHORT).show()
            clearAll()
        }
    }

    fun setOperation(op: String) {
        if (ValorA.isEmpty() && ValorB.isEmpty()) return

        // Si ya hay una operación pendiente y se ingresa otro operador, calcular intermedio
        if (ValorB.isNotEmpty() && Operation != null && ValorA.isNotEmpty()) {
            CalculateResult(chaining = true)
        }

        if (ValorA.isNotEmpty()) {
            ValorB = ValorA
            ValorA = ""
        }
        Operation = op
    }

    val historyDisplayValue = when {
        Resultado.isNotEmpty() -> "$ValorB $Operation $ValorA =" // Muestra la operación completa antes de que se limpie
        ValorB.isNotEmpty() && Operation != null -> "$ValorB $Operation"
        else -> ""
    }

    val mainDisplayValue = when {
        Resultado.isNotEmpty() -> Resultado
        ValorA.isNotEmpty() -> ValorA
        else -> "0"
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // TEXTFIELD SUPERIOR (VALOR ACUMULADO/HISTORIAL)
        OutlinedTextField(
            value = historyDisplayValue,
            label = { Text("") },
            onValueChange = { },
            textStyle = TextStyle(
                textAlign = TextAlign.End,
                fontSize = MaterialTheme.typography.titleMedium.fontSize
            ),
            readOnly = true,
            // ALTURA FIJA para evitar que se colapse y se vea el cambio de tamaño
            modifier = Modifier.fillMaxWidth().height(40.dp).padding(bottom = 1.dp)
        )

        // TEXTFIELD INFERIOR (VALOR ACTUAL)
        OutlinedTextField(
            value = mainDisplayValue,
            label = { Text("") },
            onValueChange = { ValorA = it },
            textStyle = TextStyle(
                textAlign = TextAlign.End,
                fontSize = MaterialTheme.typography.headlineLarge.fontSize
            ),
            readOnly = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // FILA DE BOTONES

        // Fila 1: C, Vacio, Borrar, /
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Todos los botones con weight(1f) y aspectRatio(1f) para ser cuadrados
            CalculatorButton(text = "C", onClick = ::clearAll, modifier = Modifier.weight(1f))
            CalculatorButton(text = "", onClick = { }, modifier = Modifier.weight(1f))
            CalculatorIconButton(
                icon = Icons.Default.ArrowBack,
                contentDescription = "Borrar",
                onClick = { deleteLast({ ValorA = it }, ValorA) },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(text = "/", onClick = { setOperation("/") }, modifier = Modifier.weight(1f))
        }

        // Fila 2: 7, 8, 9, X
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            CalculatorButton(text = "7", onClick = { appendValue("7") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "8", onClick = { appendValue("8") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "9", onClick = { appendValue("9") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "X", onClick = { setOperation("X") }, modifier = Modifier.weight(1f))
        }

        // Fila 3: 4, 5, 6, -
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            CalculatorButton(text = "4", onClick = { appendValue("4") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "5", onClick = { appendValue("5") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "6", onClick = { appendValue("6") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "-", onClick = { setOperation("-") }, modifier = Modifier.weight(1f))
        }

        // Fila 4: 1, 2, 3, +
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            CalculatorButton(text = "1", onClick = { appendValue("1") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "2", onClick = { appendValue("2") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "3", onClick = { appendValue("3") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "+", onClick = { setOperation("+") }, modifier = Modifier.weight(1f))
        }

        // Fila 5: ., 0, =
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            // Los botones del 0 y el punto son cuadrados (weight 1f)
            CalculatorButton(text = ".", onClick = { appendValue(".") }, modifier = Modifier.weight(1f))
            CalculatorButton(text = "0", onClick = { appendValue("0") }, modifier = Modifier.weight(1f))
            // El botón igual tiene weight(2f) para ocupar dos espacios
            OutlinedButton(
                onClick = { CalculateResult(chaining = false) },
                modifier = Modifier
                    .weight(2f) // Ocupa el doble de espacio
                    .height(60.dp) // Altura fija para alinearse con los otros botones (ajusta si es necesario)
                    .padding(4.dp)
                    .clip(CircleShape)
            ) {
                Text(text = "=", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

// Mantenemos los componentes Composable de botones auxiliares.

@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .padding(4.dp)
            .aspectRatio(1f) // Esto fuerza a que el ancho y el alto sean iguales (cuadrado)
            .clip(CircleShape)
    ) {
        Text(text = text, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun CalculatorIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedIconButton(
        onClick = onClick,
        modifier = modifier
            .padding(4.dp)
            .aspectRatio(1f) // Esto fuerza a que el ancho y el alto sean iguales (cuadrado)
            .clip(CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

fun deleteLast(onChange: (String) -> Unit, actual: String) {
    if (actual.isNotEmpty()) {
        onChange(actual.dropLast(1))
    }
}

@Composable
fun GreetingPreview() {
    Practica2Theme {
        CalculatorScreen()
    }
}
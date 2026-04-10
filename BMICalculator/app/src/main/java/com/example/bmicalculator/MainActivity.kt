package com.example.bmicalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BMICalculatorScreen()
                }
            }
        }
    }
}

fun filterNumericInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val dotIndex = filtered.indexOf('.')
    return if (dotIndex != -1) {
        filtered.substring(0, dotIndex + 1) + filtered.substring(dotIndex + 1).filter { it.isDigit() }
    } else {
        filtered
    }
}

@Composable
fun BMICalculatorScreen() {
    var heightInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var heightInFeet by remember { mutableStateOf("") }
    var heightInInches by remember { mutableStateOf("") }
    var bmiResult by remember { mutableStateOf("") }
    var bmiCategory by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var heightUnit by remember { mutableStateOf("cm") }
    var weightUnit by remember { mutableStateOf("kg") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BMI Calculator",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text("Height", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = heightUnit == "cm",
                onClick = { heightUnit = "cm"; heightInput = ""; heightInFeet = ""; heightInInches = "" },
                label = { Text("cm") }
            )
            FilterChip(
                selected = heightUnit == "ft",
                onClick = { heightUnit = "ft"; heightInput = ""; heightInFeet = ""; heightInInches = "" },
                label = { Text("ft / in") }
            )
        }

        if (heightUnit == "cm") {
            OutlinedTextField(
                value = heightInput,
                onValueChange = { heightInput = filterNumericInput(it) }, // ✅ Req 4 & 5
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = heightInFeet,
                    onValueChange = { heightInFeet = filterNumericInput(it) }, // ✅ Req 4 & 5
                    label = { Text("Feet") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = heightInInches,
                    onValueChange = { heightInInches = filterNumericInput(it) }, // ✅ Req 4 & 5
                    label = { Text("Inches") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        OutlinedButton(
            onClick = {
                heightInput = ""
                heightInFeet = ""
                heightInInches = ""
                bmiResult = ""
                bmiCategory = ""
                errorMessage = ""
            },
            modifier = Modifier.align(Alignment.End)
        ) { Text("Clear Height") }

        HorizontalDivider()

        Text("Weight", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = weightUnit == "kg",
                onClick = { weightUnit = "kg"; weightInput = "" },
                label = { Text("kg") }
            )
            FilterChip(
                selected = weightUnit == "lb",
                onClick = { weightUnit = "lb"; weightInput = "" },
                label = { Text("lb") }
            )
        }

        OutlinedTextField(
            value = weightInput,
            onValueChange = { weightInput = filterNumericInput(it) }, // ✅ Req 4 & 5
            label = { Text("Weight (${weightUnit})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedButton(
            onClick = {
                weightInput = ""
                bmiResult = ""
                bmiCategory = ""
                errorMessage = ""
            },
            modifier = Modifier.align(Alignment.End)
        ) { Text("Clear Weight") }

        HorizontalDivider()

        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                errorMessage = ""
                bmiResult = ""
                bmiCategory = ""

                val heightCm: Double? = if (heightUnit == "cm") {
                    heightInput.toDoubleOrNull()
                } else {
                    val feet = heightInFeet.toDoubleOrNull()
                    val inches = heightInInches.toDoubleOrNull() ?: 0.0
                    if (feet != null) (feet * 30.48) + (inches * 2.54) else null
                }

                val weightKg: Double? = if (weightUnit == "kg") {
                    weightInput.toDoubleOrNull()
                } else {
                    weightInput.toDoubleOrNull()?.let { it * 0.453592 }
                }

                val heightEmpty = if (heightUnit == "cm") heightInput.isEmpty() else heightInFeet.isEmpty()
                val weightEmpty = weightInput.isEmpty()

                when {
                    heightEmpty || weightEmpty -> {
                        errorMessage = "Please enter both height and weight"
                    }
                    heightCm == null || weightKg == null -> {
                        errorMessage = "Please enter valid numbers only"
                    }
                    heightCm <= 0 || weightKg <= 0 -> {
                        errorMessage = "Height and weight must be positive"
                    }
                    else -> {
                        val heightMeters = heightCm / 100.0
                        val bmi = weightKg / heightMeters.pow(2)
                        bmiResult = "BMI: ${"%.2f".format(bmi)}"
                        bmiCategory = when {
                            bmi < 18.5 -> "Category: Underweight"
                            bmi < 25.0 -> "Category: Normal weight"
                            bmi < 30.0 -> "Category: Overweight"
                            else       -> "Category: Obese"
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate BMI", fontSize = 16.sp)
        }

        OutlinedButton(
            onClick = {
                heightInput = ""
                heightInFeet = ""
                heightInInches = ""
                weightInput = ""
                bmiResult = ""
                bmiCategory = ""
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Clear All") }

        // ── RESULT ───────────────────────────────────────
        if (bmiResult.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(text = bmiResult, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = bmiCategory, fontSize = 18.sp)
        }
    }
}
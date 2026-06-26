package com.example.convert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.convert.ui.theme.ConvertTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ConvertTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CurrencyConverterScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen() {
    val currencies = listOf("RUB", "USD", "EUR")

    var amount by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("RUB") }
    var usdRate by remember { mutableStateOf("90.0") }
    var eurRate by remember { mutableStateOf("100.0") }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Конвертер валют",
            style = MaterialTheme.typography.headlineMedium
        )

        HorizontalDivider()

        Text(text = "Курсы валют к рублю (можно изменить):")

        OutlinedTextField(
            value = usdRate,
            onValueChange = { usdRate = it },
            label = { Text("1 USD = ? RUB") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = eurRate,
            onValueChange = { eurRate = it },
            label = { Text("1 EUR = ? RUB") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Введите сумму") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Из какой валюты:")
        CurrencyDropdown(
            selected = fromCurrency,
            currencies = currencies,
            onSelect = { fromCurrency = it }
        )

        Text(text = "В какую валюту:")
        CurrencyDropdown(
            selected = toCurrency,
            currencies = currencies,
            onSelect = { toCurrency = it }
        )

        Button(
            onClick = {
                error = ""
                result = ""

                if (amount.isBlank()) {
                    error = "Введите сумму"
                    return@Button
                }

                val amountValue = amount.replace(",", ".").toDoubleOrNull()
                if (amountValue == null) {
                    error = "Введите корректное число"
                    return@Button
                }
                if (amountValue < 0) {
                    error = "Сумма не может быть отрицательной"
                    return@Button
                }

                val usdRateValue = usdRate.replace(",", ".").toDoubleOrNull()
                if (usdRateValue == null || usdRateValue <= 0) {
                    error = "Некорректный курс USD"
                    return@Button
                }

                val eurRateValue = eurRate.replace(",", ".").toDoubleOrNull()
                if (eurRateValue == null || eurRateValue <= 0) {
                    error = "Некорректный курс EUR"
                    return@Button
                }

                if (fromCurrency == toCurrency) {
                    result = String.format("%.2f %s", amountValue, toCurrency)
                    return@Button
                }

                // Переводим в рубли
                val inRub = when (fromCurrency) {
                    "USD" -> amountValue * usdRateValue
                    "EUR" -> amountValue * eurRateValue
                    else -> amountValue
                }

                // Из рублей в нужную валюту
                val converted = when (toCurrency) {
                    "USD" -> inRub / usdRateValue
                    "EUR" -> inRub / eurRateValue
                    else -> inRub
                }

                result = String.format("%.2f %s", converted, toCurrency)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Конвертировать")
        }

        if (error.isNotEmpty()) {
            Text(
                text = "Ошибка: $error",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (result.isNotEmpty()) {
            Text(
                text = "Результат: $result",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(
    selected: String,
    currencies: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currency) },
                    onClick = {
                        onSelect(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}

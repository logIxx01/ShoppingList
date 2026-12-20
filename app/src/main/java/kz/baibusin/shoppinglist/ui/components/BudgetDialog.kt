package kz.baibusin.shoppinglist.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.ui.util.formatMoney

/**
 * Диалог бюджета списка. Пользователь вводит сумму; если бюджет уже задан,
 * его можно убрать. Плитка списка краснеет, когда стоимость превышает бюджет.
 */
@Composable
fun BudgetDialog(
    listName: String,
    currentBudget: Double?,
    currentTotal: Double,
    currency: AppCurrency,
    onSave: (Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable {
        mutableStateOf(currentBudget?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    val value = text.replace(',', '.').toDoubleOrNull()
    val isValid = value != null && value > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Savings, contentDescription = null) },
        title = { Text("Бюджет списка") },
        text = {
            Column {
                Text(
                    "«$listName» сейчас стоит ${formatMoney(currentTotal, currency)}. " +
                        "Если стоимость превысит бюджет, плитка списка станет красной.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { input -> text = input.filter { it.isDigit() || it == '.' || it == ',' }.take(12) },
                    label = { Text("Сумма") },
                    suffix = { Text(currency.symbol) },
                    singleLine = true,
                    isError = text.isNotEmpty() && !isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }, enabled = isValid) { Text("Сохранить") }
        },
        dismissButton = {
            Row {
                if (currentBudget != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Убрать", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        }
    )
}

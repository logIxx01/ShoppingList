package kz.baibusin.shoppinglist.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.ui.util.formatMoney
import kz.baibusin.shoppinglist.ui.util.formatPlainNumber

/**
 * Диалог добавления/редактирования товара.
 * Используется на экране списка (ручное добавление, изменение)
 * и на экране поиска (добавление найденного продукта).
 */
@Composable
fun ItemEditDialog(
    title: String,
    currency: AppCurrency,
    confirmText: String,
    onConfirm: (name: String, category: Category, quantity: Int, price: Double) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    initialCategory: Category = Category.OTHER,
    initialQuantity: Int = 1,
    initialPrice: Double = 0.0,
    /** Если задан — в диалоге появляется кнопка «Удалить» (режим редактирования). */
    onDelete: (() -> Unit)? = null
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    // Ошибку показываем только после того, как пользователь начал вводить название
    var nameTouched by rememberSaveable { mutableStateOf(initialName.isNotEmpty()) }
    var category by rememberSaveable { mutableStateOf(initialCategory) }
    var quantity by rememberSaveable { mutableIntStateOf(initialQuantity) }
    var priceText by rememberSaveable {
        mutableStateOf(if (initialPrice > 0) formatPlainNumber(initialPrice) else "")
    }

    val price = priceText.replace(',', '.').toDoubleOrNull()
    val isNameBlank = name.isBlank()
    val showNameError = nameTouched && isNameBlank
    val isPriceError = priceText.isNotBlank() && (price == null || price < 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                if (onDelete == null) Icons.Rounded.AddShoppingCart else Icons.Rounded.EditNote,
                contentDescription = null
            )
        },
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(80)
                        nameTouched = true
                    },
                    label = { Text("Название") },
                    isError = showNameError,
                    supportingText = if (showNameError) {
                        { Text("Введите название товара") }
                    } else null,
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                CategorySelector(selected = category, onSelect = { category = it })

                // Количество: Android View (NumberPicker) внутри Compose, в тональной подложке
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                            Text("Количество", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Прокрутите барабан",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        QuantityPicker(
                            value = quantity,
                            onValueChange = { quantity = it },
                            modifier = Modifier.height(120.dp)
                        )
                        Text(
                            "шт.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        priceText = input.filter { it.isDigit() || it == '.' || it == ',' }.take(10)
                    },
                    label = { Text("Цена за шт.") },
                    suffix = { Text(currency.symbol) },
                    isError = isPriceError,
                    supportingText = {
                        if (isPriceError) {
                            Text("Некорректная цена")
                        } else {
                            Text("Сумма: ${formatMoney(quantity * (price ?: 0.0), currency)}")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim(), category, quantity, price ?: 0.0) },
                enabled = !isNameBlank && !isPriceError
            ) { Text(confirmText) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        }
    )
}


/** Выбор категории — стандартное выпадающее меню M3 (ExposedDropdownMenuBox). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    selected: Category,
    onSelect: (Category) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = "${selected.emoji}  ${selected.title}",
            onValueChange = {},
            readOnly = true,
            label = { Text("Категория") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Category.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text("${category.emoji}  ${category.title}") },
                    onClick = {
                        onSelect(category)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

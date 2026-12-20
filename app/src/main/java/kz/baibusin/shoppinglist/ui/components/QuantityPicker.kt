package kz.baibusin.shoppinglist.ui.components

import android.os.Build
import android.widget.NumberPicker
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView

/**
 * ПРИМЕР СОВМЕСТИМОСТИ ANDROID VIEWS + COMPOSE.
 *
 * В Jetpack Compose нет готового «барабана» для выбора числа, а в классических
 * Android Views он есть — android.widget.NumberPicker. С помощью AndroidView
 * встраиваем этот View прямо в Compose-диалог добавления товара.
 *
 *  - factory — создаёт View один раз;
 *  - update  — вызывается при каждой рекомпозиции и синхронизирует View с Compose-состоянием;
 *  - слушатель View передаёт новое значение обратно в Compose (onValueChange).
 */
@Composable
fun QuantityPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 1..99
) {
    // Берём актуальный обработчик, даже если лямбда изменилась после создания View
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()

    AndroidView(
        modifier = modifier,
        factory = { context ->
            NumberPicker(context).apply {
                minValue = range.first
                maxValue = range.last
                wrapSelectorWheel = false
                // Запрещаем ручной ввод с клавиатуры — только прокрутка
                descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
                setOnValueChangedListener { _, _, newValue -> currentOnValueChange(newValue) }
            }
        },
        update = { picker ->
            if (picker.value != value) picker.value = value
            // Цвет текста под светлую/тёмную тему Compose (API 29+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) picker.textColor = textColor
        }
    )
}

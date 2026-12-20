package kz.baibusin.shoppinglist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kz.baibusin.shoppinglist.data.model.Category

/**
 * Цвета «плитки» (вариант дизайна C): фон плитки, цвет иконки и цвет текста на плитке.
 * Используются для плиток списков на главном экране и для картинок товаров по категориям.
 */
data class TileColors(
    val container: Color,
    val accent: Color,
    val content: Color
)

private val LightTiles = listOf(
    TileColors(Color(0xFFCDEFD6), Color(0xFF1E7A3A), Color(0xFF14161C)), // зелёный
    TileColors(Color(0xFFFFD8C9), Color(0xFFC2410C), Color(0xFF14161C)), // коралловый
    TileColors(Color(0xFFD9E4FF), Color(0xFF2F5BEA), Color(0xFF14161C)), // синий
    TileColors(Color(0xFFFFF0B8), Color(0xFFA16207), Color(0xFF14161C)), // жёлтый
    TileColors(Color(0xFFEADCFF), Color(0xFF6D3FC0), Color(0xFF14161C))  // сиреневый
)

private val DarkTiles = listOf(
    TileColors(Color(0xFF1F4D2C), Color(0xFF8ED9A5), Color(0xFFF1F2F6)),
    TileColors(Color(0xFF5A2414), Color(0xFFFFB59E), Color(0xFFF1F2F6)),
    TileColors(Color(0xFF22356F), Color(0xFFAFC4FF), Color(0xFFF1F2F6)),
    TileColors(Color(0xFF4D3B06), Color(0xFFFFD96B), Color(0xFFF1F2F6)),
    TileColors(Color(0xFF3E2A5C), Color(0xFFD4BBFF), Color(0xFFF1F2F6))
)

/**
 * Палитра плиток для текущей темы. В режиме высокого контраста все плитки одного
 * нейтрального цвета с максимально контрастным текстом — пастель там снижает читаемость.
 */
@Composable
@ReadOnlyComposable
fun tilePalette(): List<TileColors> {
    val scheme = MaterialTheme.colorScheme
    return when {
        LocalHighContrast.current -> listOf(
            TileColors(scheme.surfaceContainerHigh, scheme.onSurface, scheme.onSurface)
        )
        scheme.background.luminance() < 0.5f -> DarkTiles
        else -> LightTiles
    }
}

/** Цвет плитки по порядковому номеру (для списков покупок). */
@Composable
@ReadOnlyComposable
fun tileColors(index: Int): TileColors {
    val palette = tilePalette()
    return palette[Math.floorMod(index, palette.size)]
}

/** Цвет плитки для категории товара: овощи — зелёные, молочное — синее и т. д. */
@Composable
@ReadOnlyComposable
fun Category.tileColors(): TileColors = tileColors(
    when (this) {
        Category.FRUITS_VEGETABLES, Category.HOUSEHOLD -> 0
        Category.MEAT_FISH, Category.SWEETS -> 1
        Category.DAIRY, Category.FROZEN -> 2
        Category.BAKERY, Category.GROCERY -> 3
        Category.DRINKS, Category.OTHER -> 4
    }
)

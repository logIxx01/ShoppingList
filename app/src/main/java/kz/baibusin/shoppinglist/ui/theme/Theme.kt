package kz.baibusin.shoppinglist.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kz.baibusin.shoppinglist.data.model.FontSize

/*
 * Цветовая схема «Яркие плитки» (вариант C): белый фон, коралловый акцент #D63E1E
 * и пастельные контейнеры (зелёный, синий, жёлтый) для плиток списков и категорий.
 * Заданы ВСЕ роли Material 3 (фон, поверхности, контейнеры, обводки), иначе
 * подставились бы цвета стандартной фиолетовой палитры.
 * Белый текст на коралловом — контраст 4,6:1 (WCAG AA).
 */

private val LightColors = lightColorScheme(
    primary = Color(0xFFD63E1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8C9),
    onPrimaryContainer = Color(0xFF4A1206),
    inversePrimary = Color(0xFFFF8A6B),
    secondary = Color(0xFF1E7A3A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDEFD6),
    onSecondaryContainer = Color(0xFF0A3818),
    tertiary = Color(0xFF2F5BEA),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD9E4FF),
    onTertiaryContainer = Color(0xFF0B2A80),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF14161C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14161C),
    surfaceVariant = Color(0xFFEDEFF4),
    onSurfaceVariant = Color(0xFF5B6070),
    surfaceTint = Color(0xFFD63E1E),
    inverseSurface = Color(0xFF14161C),
    inverseOnSurface = Color(0xFFF1F2F6),
    outline = Color(0xFF8A8F9C),
    outlineVariant = Color(0xFFD5D8E0),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDCDFE6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F8FB),
    surfaceContainer = Color(0xFFF4F6FA),
    surfaceContainerHigh = Color(0xFFEDEFF4),
    surfaceContainerHighest = Color(0xFFE5E8EF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A6B),
    onPrimary = Color(0xFF3A0B00),
    primaryContainer = Color(0xFF7A2410),
    onPrimaryContainer = Color(0xFFFFD8C9),
    inversePrimary = Color(0xFFD63E1E),
    secondary = Color(0xFF8ED9A5),
    onSecondary = Color(0xFF00391A),
    secondaryContainer = Color(0xFF1F4D2C),
    onSecondaryContainer = Color(0xFFCDEFD6),
    tertiary = Color(0xFFAFC4FF),
    onTertiary = Color(0xFF0B2A80),
    tertiaryContainer = Color(0xFF25408F),
    onTertiaryContainer = Color(0xFFD9E4FF),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE8E9EE),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE8E9EE),
    surfaceVariant = Color(0xFF30333D),
    onSurfaceVariant = Color(0xFFB4B8C4),
    surfaceTint = Color(0xFFFF8A6B),
    inverseSurface = Color(0xFFE8E9EE),
    inverseOnSurface = Color(0xFF26282E),
    outline = Color(0xFF8A8F9C),
    outlineVariant = Color(0xFF3A3E48),
    surfaceBright = Color(0xFF373A44),
    surfaceDim = Color(0xFF111318),
    surfaceContainerLowest = Color(0xFF0C0E12),
    surfaceContainerLow = Color(0xFF191B21),
    surfaceContainer = Color(0xFF1D2027),
    surfaceContainerHigh = Color(0xFF262932),
    surfaceContainerHighest = Color(0xFF30333D)
)

/*
 * Высококонтрастные схемы для слабовидящих: чистый белый/чёрный фон,
 * максимально тёмный (или светлый) текст, тёмно-коралловые акценты и чёткие обводки.
 * Соотношение контраста основного текста — выше 15:1 (требование WCAG AAA — 7:1).
 */

private val HighContrastLightColors = lightColorScheme(
    primary = Color(0xFF8A1F06),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF8A1F06),
    onPrimaryContainer = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFFFFB59E),
    secondary = Color(0xFF1A1C22),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF1A1C22),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF0B2A80),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF0B2A80),
    onTertiaryContainer = Color(0xFFFFFFFF),
    error = Color(0xFF8C0009),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE6E6E6),
    onSurfaceVariant = Color(0xFF000000),
    surfaceTint = Color(0xFF8A1F06),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF000000),
    outlineVariant = Color(0xFF3A3A3A),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE0E0E0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDEDED),
    surfaceContainer = Color(0xFFE6E6E6),
    surfaceContainerHigh = Color(0xFFDEDEDE),
    surfaceContainerHighest = Color(0xFFD6D6D6)
)

private val HighContrastDarkColors = darkColorScheme(
    primary = Color(0xFFFFB59E),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFFFFB59E),
    onPrimaryContainer = Color(0xFF000000),
    inversePrimary = Color(0xFF8A1F06),
    secondary = Color(0xFFE8E9EE),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFE8E9EE),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFFD9E4FF),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFFD9E4FF),
    onTertiaryContainer = Color(0xFF000000),
    error = Color(0xFFFFBAB1),
    onError = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1F1F1F),
    onSurfaceVariant = Color(0xFFFFFFFF),
    surfaceTint = Color(0xFFFFB59E),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF000000),
    outline = Color(0xFFFFFFFF),
    outlineVariant = Color(0xFFC6C6C6),
    surfaceBright = Color(0xFF2A2A2A),
    surfaceDim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF1A1A1A),
    surfaceContainer = Color(0xFF222222),
    surfaceContainerHigh = Color(0xFF2C2C2C),
    surfaceContainerHighest = Color(0xFF363636)
)

@Composable
fun ShoppingListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    /** Высококонтрастная схема для слабовидящих (настройка из DataStore). */
    highContrast: Boolean = false,
    /** Размер шрифта в приложении (настройка из DataStore). */
    fontSize: FontSize = FontSize.NORMAL,
    // Динамические цвета Android 12+ (Material You). Выключено, чтобы сохранить фирменный цвет.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when {
        highContrast -> if (darkTheme) HighContrastDarkColors else HighContrastLightColors
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    // Размер шрифта: умножаем системный fontScale на коэффициент из настроек.
    // Все размеры текста в sp пересчитываются автоматически, системная настройка тоже учитывается.
    // В режиме для слабовидящих текст дополнительно увеличивается на 10 %.
    val density = LocalDensity.current
    val contrastBoost = if (highContrast) HIGH_CONTRAST_TEXT_BOOST else 1f
    val scaledDensity = Density(
        density = density.density,
        fontScale = density.fontScale * fontSize.scale * contrastBoost
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalHighContrast provides highContrast
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            // Режим для слабовидящих: более жирный текст и увеличенный межбуквенный интервал
            typography = if (highContrast) HighContrastTypography else AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

/** Во сколько раз крупнее текст в режиме высокого контраста. */
private const val HIGH_CONTRAST_TEXT_BOOST = 1.1f

/**
 * Включён ли режим высокого контраста. Экраны используют это, чтобы не делать
 * текст полупрозрачным (например, у купленных товаров) — прозрачность снижает контраст.
 */
val LocalHighContrast = staticCompositionLocalOf { false }

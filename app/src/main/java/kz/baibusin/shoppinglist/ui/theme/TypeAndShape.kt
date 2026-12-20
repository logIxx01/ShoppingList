package kz.baibusin.shoppinglist.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Формы Material Design 3. Скругления чуть больше стандартных:
 * карточки — 20 dp, диалоги и нижние панели — 28 dp, как в шкале форм M3.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Шкала типографики M3 (размеры стандартные), заголовкам добавлена насыщенность,
 * чтобы иерархия на экране читалась сразу.
 */
private val base = Typography()

val AppTypography = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.SemiBold),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

/**
 * Типографика режима для слабовидящих (высокий контраст):
 *  - заголовки и подписи кнопок — жирные (Bold), основной текст — средней насыщенности (Medium);
 *  - межбуквенный интервал чуть больше — буквы не «слипаются».
 * Вместе с увеличением шрифта на 10 % (см. ShoppingListTheme) текст читается заметно легче.
 */
private fun TextStyle.accessible(weight: FontWeight): TextStyle =
    copy(fontWeight = weight, letterSpacing = (letterSpacing.value + 0.3f).sp)

val HighContrastTypography = Typography(
    displayLarge = base.displayLarge.accessible(FontWeight.Bold),
    displayMedium = base.displayMedium.accessible(FontWeight.Bold),
    displaySmall = base.displaySmall.accessible(FontWeight.Bold),
    headlineLarge = base.headlineLarge.accessible(FontWeight.Bold),
    headlineMedium = base.headlineMedium.accessible(FontWeight.Bold),
    headlineSmall = base.headlineSmall.accessible(FontWeight.Bold),
    titleLarge = base.titleLarge.accessible(FontWeight.Bold),
    titleMedium = base.titleMedium.accessible(FontWeight.Bold),
    titleSmall = base.titleSmall.accessible(FontWeight.Bold),
    bodyLarge = base.bodyLarge.accessible(FontWeight.Medium),
    bodyMedium = base.bodyMedium.accessible(FontWeight.Medium),
    bodySmall = base.bodySmall.accessible(FontWeight.Medium),
    labelLarge = base.labelLarge.accessible(FontWeight.Bold),
    labelMedium = base.labelMedium.accessible(FontWeight.Bold),
    labelSmall = base.labelSmall.accessible(FontWeight.Bold)
)

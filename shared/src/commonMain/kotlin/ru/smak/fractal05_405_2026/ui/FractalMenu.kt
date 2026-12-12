package ru.smak.fractal05_405_2026.ui


import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType

// Кнопка "⋮" со списком действий. Сама ничего не делает: состояние приходит параметрами,
// а о нажатиях меню сообщает наружу через лямбды.
@Composable
fun FractalMenu(
    dynamicIterations: Boolean,
    onDynamicIterationsChange: (Boolean) -> Unit,
    formulaType: FractalType,
    onFormulaChange: (FractalType) -> Unit,
    colorType: ColorSchemeType,
    onColorChange: (ColorSchemeType) -> Unit,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onSaveImage: () -> Unit,
    onFractalAnimation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // состояние самого меню: какой список сейчас открыт
    var menu by remember { mutableStateOf(false) }
    var formulaMenu by remember { mutableStateOf(false) }
    var colorMenu by remember { mutableStateOf(false) }

    Box(modifier) {
        TextButton(onClick = { menu = true }) {
            Text("⋮", style = MaterialTheme.typography.headlineSmall)
        }

        // главный список
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
        ) {
            DropdownMenuItem(
                text = { Text("Открыть…") },
                onClick = { menu = false; onOpen() },
            )
            DropdownMenuItem(
                text = { Text("Сохранить…") },
                onClick = { menu = false; onSave() },
            )
            DropdownMenuItem(
                text = { Text("Сохранить как изображение…") },
                onClick = { menu = false; onSaveImage() },
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Динамическое число итераций") },
                leadingIcon = { Checkbox(checked = dynamicIterations, onCheckedChange = null) },
                // список не закрываем, чтобы было видно, как переключилась галочка
                onClick = { onDynamicIterationsChange(!dynamicIterations) },
            )
            DropdownMenuItem(
                text = { Text("Формула") },
                onClick = { menu = false; formulaMenu = true },
            )
            DropdownMenuItem(
                text = { Text("Цветовая схема") },
                onClick = { menu = false; colorMenu = true },
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Экскурсия по фракталу") },
                onClick = { menu = false; onFractalAnimation() },
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Отменить действие") },
                enabled = canUndo,
                onClick = { menu = false; onUndo() },
            )
        }

        // выбор формулы
        DropdownMenu(
            expanded = formulaMenu,
            onDismissRequest = { formulaMenu = false },
        ) {
            FractalType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    leadingIcon = { Checkbox(checked = formulaType == type, onCheckedChange = null) },
                    onClick = { formulaMenu = false; onFormulaChange(type) },
                )
            }
        }

        // выбор цветовой схемы
        DropdownMenu(
            expanded = colorMenu,
            onDismissRequest = { colorMenu = false },
        ) {
            ColorSchemeType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    leadingIcon = { Checkbox(checked = colorType == type, onCheckedChange = null) },
                    onClick = { colorMenu = false; onColorChange(type) },
                )
            }
        }
    }
}
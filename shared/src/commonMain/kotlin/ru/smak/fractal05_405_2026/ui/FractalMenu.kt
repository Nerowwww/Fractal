package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType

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
    var menu by remember { mutableStateOf(false) }
    var formulaMenu by remember { mutableStateOf(false) }
    var colorMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {


        TextButton(onClick = { menu = true },contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp),) {
            Text("☰", style = MaterialTheme.typography.headlineSmall)
        }
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            modifier = Modifier.width(220.dp)
        ) {
            DropdownMenuItem(
                text = { Text("Открыть…") },
                onClick = { menu = false; onOpen() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )
            DropdownMenuItem(
                text = { Text("Сохранить фрактал…") },
                onClick = { menu = false; onSave() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )
            DropdownMenuItem(
                text = { Text("Сохранить как изображение…") },
                onClick = { menu = false; onSaveImage() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Динамическое число итераций") },
                leadingIcon = { Checkbox(checked = dynamicIterations, onCheckedChange = null) },
                onClick = { onDynamicIterationsChange(!dynamicIterations) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )
            DropdownMenuItem(
                text = { Text("Формула") },
                onClick = { menu = false; formulaMenu = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )
            DropdownMenuItem(
                text = { Text("Цветовая схема") },
                onClick = { menu = false; colorMenu = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Экскурсия по фракталу") },
                onClick = { menu = false; onFractalAnimation() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )

            HorizontalDivider()

            DropdownMenuItem(
                text = { Text("Отменить действие") },
                enabled = canUndo,
                onClick = { menu = false; onUndo() },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            )
        }

        DropdownMenu(
            expanded = formulaMenu,
            onDismissRequest = { formulaMenu = false },
        ) {
            FractalType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    leadingIcon = { Checkbox(checked = formulaType == type, onCheckedChange = null,
                        modifier = Modifier.size(20.dp)) },
                    onClick = { formulaMenu = false; onFormulaChange(type) },
                )
            }
        }

        DropdownMenu(
            expanded = colorMenu,
            onDismissRequest = { colorMenu = false },
        ) {
            ColorSchemeType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.displayName) },
                    leadingIcon = { Checkbox(checked = colorType == type, onCheckedChange = null,modifier = Modifier.size(20.dp)) },
                    onClick = { colorMenu = false; onColorChange(type) },
                )
            }
        }
    }
}
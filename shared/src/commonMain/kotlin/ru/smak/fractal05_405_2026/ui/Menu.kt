package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.window.MenuBar

@Composable
fun FractMenu(
    dynamicIterations: Boolean, //показывает есть ли галочка
    onDynamicIterationsChange: (Boolean) -> Unit,
    onSaveImage: (format: String) -> Unit,
    onSaveJson: () -> Unit,
    onUndo: () -> Unit,
    onFractalAnimation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    var formatMenu by remember { mutableStateOf(false) }
    var dinamIterationMenu by remember { mutableStateOf(false) } //открыто ли меню с итерациями

    Box(modifier) {
        TextButton(onClick = { menu = true }) {
            Text("⋮", style = MaterialTheme.typography.headlineSmall)
        }

        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
        ) {
            DropdownMenuItem(
                text = { Text("Сохранить как изображение") },
                onClick = {
                    menu = false
                    formatMenu = true
                },
            )
            DropdownMenuItem(
                text = { Text("Сохранить как JSON") },
                onClick = {
                    menu = false
                    onSaveJson()
                },
            )
            DropdownMenuItem(
                text = { Text("Отменить") },
                onClick = {
                    menu = false
                    onUndo()
                },
            )
            DropdownMenuItem(
                text = { Text("Динамические итерации") },
                onClick = {
                    menu = false
                    dinamIterationMenu = true
                },
            )

            DropdownMenuItem(
                text = { Text("Экскурсия по фракталу") },
                onClick = {
                    menu = false
                    onFractalAnimation()
                },
            )
        }

        DropdownMenu(
            expanded = formatMenu,
            onDismissRequest = { formatMenu = false },
        ) {
            listOf("png", "jpg", "bmp").forEach { format ->
                DropdownMenuItem(
                    text = { Text(format.uppercase()) },
                    onClick = {
                        formatMenu = false
                        onSaveImage(format)
                    },
                )
            }
        }

        DropdownMenu(
            expanded = dinamIterationMenu,
            onDismissRequest = { dinamIterationMenu = false },
        ) {
            DropdownMenuItem(
                text = { Text("ВКЛ") },
                leadingIcon = {
                    Checkbox(
                        checked = dynamicIterations,   // значение приходит снаружи
                        onCheckedChange = null,
                    )
                },
                onClick = { onDynamicIterationsChange(!dynamicIterations) },
            )
        }
    }
}
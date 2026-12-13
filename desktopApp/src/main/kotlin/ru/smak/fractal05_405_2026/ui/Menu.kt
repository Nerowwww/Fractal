package ru.smak.fractal05_405_2026.ui

//import androidx.compose.runtime.Composable
import androidx.compose.ui.window.MenuBar



import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.FrameWindowScope
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

// Меню окна (Файл / Фрактал / Правка).
// Вызывать внутри Window { ... }: MenuBar можно создавать только там.
@Composable
fun FrameWindowScope.FractalMenuBar(
    viewModel: MainViewModel,
    fileViewModel: FractalFileViewModel,
    renderer: FractalRenderer,
) {
    MenuBar {
        Menu("Файл") {
            Item("Открыть…", onClick = fileViewModel::openFractal)
            Item("Сохранить фрактал…", onClick = fileViewModel::saveFractal)
            Separator()
            SaveFractalItem(
                parent = window,
                getPlane = { viewModel.plane },
                renderer = renderer,
                getNMax = { viewModel.currentNMax },
            )
        }

        Menu("Фрактал") {
            CheckboxItem(
                text = "Динамическое число итераций",
                checked = viewModel.isDynamicIterationsEnabled,
                onCheckedChange = { viewModel.setDynamicIterations(it) },
            )
            Menu("Формула") {
                FractalType.entries.forEach { type ->
                    CheckboxItem(
                        text = type.displayName,
                        checked = viewModel.currentFormulaType == type,
                        onCheckedChange = { viewModel.currentFormulaType = type },
                    )
                }
            }
            Menu("Цветовая схема") {
                ColorSchemeType.entries.forEach { type ->
                    CheckboxItem(
                        text = type.displayName,
                        checked = viewModel.currentColorType == type,
                        onCheckedChange = { viewModel.currentColorType = type },
                    )
                }
            }
            Separator()
            Item(
                text = "Экскурсия по фракталу",
                onClick = viewModel::openFractalAnimation,
            )
        }

        Menu("Правка") {
            Item(
                text = "Отменить действие",
                onClick = viewModel::undo,
                shortcut = KeyShortcut(Key.Z, ctrl = true),
                enabled = viewModel.canUndo,
            )
        }
    }
}
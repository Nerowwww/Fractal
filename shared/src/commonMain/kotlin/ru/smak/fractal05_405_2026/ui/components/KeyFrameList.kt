package ru.smak.fractal05_405_2026.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.domain.model.KeyFrame

@Composable
fun KeyframeList(
    items: List<KeyFrame>,
    onRemove: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onSelect: (Int) -> Unit,
    selected: Int
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp)
    ) {

        itemsIndexed(
            items,
            key = { _, item -> item.id }
        ) { index, item ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                TextButton(
                    onClick = {
                        onSelect(index)
                    }
                ) {

                    Text(
                        if (selected == index) {
                            "▶ ${item.title}"
                        } else {
                            item.title
                        }
                    )
                }

                TextButton(
                    onClick = {
                        onMoveUp(index)
                    },
                    enabled = index > 0
                ) {
                    Text("↑")
                }

                TextButton(
                    onClick = {
                        onMoveDown(index)
                    },
                    enabled = index < items.lastIndex
                ) {
                    Text("↓")
                }

                TextButton(
                    onClick = {
                        onRemove(index)
                    }
                ) {
                    Text("Удалить")
                }
            }
        }
    }
}
package com.mophsic.composesample.ui.widgets

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlin.math.min

@Composable
fun DearStairColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = Modifier.then(modifier)
    ) { measurable, contraints ->

        val placeables = measurable.map {
            it.measure(contraints)
        }

        val itemTotalWidth = placeables.sumOf { it.width }

        val totalWidth: Int = min(contraints.maxWidth, itemTotalWidth)
        val totalHeight: Int = placeables.sumOf { it.height }

        layout(totalWidth, totalHeight) {
            var x = 0
            var y = 0

            placeables.forEach { placeable ->

                val itemHorizontalEnd = x + placeable.width
                if (itemHorizontalEnd > contraints.maxWidth) {
                    x = 0
                }

                placeable.place(x = x, y = y)

                x += placeable.width
                y += placeable.height
            }
        }
    }
}

@Composable
fun NetworkImage(imageUrl: String) {
    AsyncImage(
        model = imageUrl,
        contentDescription = "loading image",
        modifier = Modifier.size(200.dp)
    )
}
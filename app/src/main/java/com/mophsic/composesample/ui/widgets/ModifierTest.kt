package com.mophsic.composesample.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.LoremIpsum
import androidx.compose.ui.unit.dp
import com.mophsic.composesample.R


@Composable
fun ArtistCard() {

    var firstBaseline by remember { mutableFloatStateOf(0f) }
    var lastBaseline by remember { mutableFloatStateOf(0f) }


    Row(
        modifier = Modifier.size(width = 400.dp, height = 100.dp).background(Color.Green)
    ) {
        // requiredSize 会覆盖 parent constraint 行为，在 requiredSize 范围内
        // wrap content 元素
        Image(
            /*...*/
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "Artist's image",
            modifier = Modifier.requiredSize(width =300.dp, height = 300.dp).background(Color.Blue).fillMaxSize(),
        )
        Column() {
            // 沿着文本 baseline 的方向绘制一条线

            Text(text = "标题 abfg", modifier = Modifier.paddingFromBaseline(20.dp).drawBehind{
                // firstBaseline
                drawLine(Color.Red, start = Offset(0f, firstBaseline), end = Offset(size.width, firstBaseline), strokeWidth = 1f)

                // lastbaseline
                drawLine(Color.White, start = Offset(0f, lastBaseline), end = Offset(size.width, lastBaseline), strokeWidth = 1f)

                drawRect(Color.Black, Offset(0f, 0f), size = size, style = Stroke())
            }, onTextLayout = { layoutResult ->
                firstBaseline = layoutResult.firstBaseline
                lastBaseline = layoutResult.lastBaseline

                layoutResult.placeholderRects
            })

            Canvas(Modifier.size(100.dp)) {

            }
            HorizontalDivider()
        }
    }
}

@Preview
@Composable
@PreviewParameter(LoremIpsum::class)
private fun ArtistCardPrev() {
    ArtistCard()
}
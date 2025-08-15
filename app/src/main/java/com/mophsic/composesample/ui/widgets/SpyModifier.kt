package com.mophsic.composesample.ui.widgets

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mophsic.composesample.R


fun Modifier.spy(tag: String): Modifier = this
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)

        Log.d("ComposeSpy", "${tag} measure->spy: ${placeable.width}, ${placeable.height}")
        layout(placeable.width, placeable.height) {
            placeable.placeRelative(0, 0)
            Log.d("ComposeSpy", "${tag} place->spy: ${placeable.width}, ${placeable.height}")
        }
    }
    .drawBehind {
        Log.d("ComposeSpy", "${tag} draw->spy: ${this.size}")
    }

@Composable
fun TestModifierOrder(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {

        var count by remember { mutableIntStateOf(0) }

        val info1 = "测试次数$count,background->padding"
        val info2 = "测试次数$count,padding->background"
        Text(
            modifier = Modifier
                .background(Color.Green)
                .padding(20.dp)
                .spy("#1"),
            text = info1
        )
        Text(
            modifier = Modifier
                .padding(20.dp)
                .background(Color.Green)
                .spy("#2"),
            text = info2
        )

        // 加一个用于重组的 button
        Button(onClick = {
            count ++
        }) {
            Text("刷新")
        }
    }
}
package com.mophsic.composesample.ui.widgets

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset

@Composable
fun MultiText(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        repeat(10) {
            CountText(it)
        }
    }
}

@Composable
fun CountText(id : Int = 0) {
    var count by remember { mutableIntStateOf(0) }

    Button(
        onClick = {
            count ++
        }
    ) {
        Text("点击次数$count")
    }

    SideEffect {
        Log.d("MultiText", "$id 重组次数${count}")
    }
}

@Composable
fun ListState(modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()

    // version 1, read state 会引起 recompose
    Modifier.offset(
        with(LocalDensity.current) {
            listState.firstVisibleItemScrollOffset.toDp()
        }
    )

    // version 2 layout phase 阶段 read state 不会引起 recompose
    Modifier.offset {
        IntOffset(x = 0, y = listState.firstVisibleItemScrollOffset)
    }

    val derivedStateOf by remember {  derivedStateOf { listState.firstVisibleItemScrollOffset / 2 } }
    derivedStateOf
}
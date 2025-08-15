package com.mophsic.composesample.ui.widgets

import android.R
import android.graphics.BlurMaskFilter
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.withSave
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class PieChartData(
    val label: String,
    val value: Int,
    val color: Color,
)

data class ConvexStyle(
    val blur: Dp = 5.dp,
    val offset: Dp = 4.dp,
    val glareColor: Color = Color.White.copy(0.48f),
    val shadowColor: Color = Color.Black.copy(0.48f)
)

@Composable
fun ConvexPieChart(
    modifier: Modifier = Modifier,
    data: List<PieChartData>,
    startAngle: Float = -90f,
    rotationsCount: Int = 4,
    pieSliceStyle: ConvexStyle = ConvexStyle(),
    animationSpec: AnimationSpec<Float> = tween(1_000, easing = LinearOutSlowInEasing)
) {
    val totalValuesSum = remember(data) { data.sumOf{ it.value } }
    val pieChartScale = remember { Animatable(0f) }
    val pieChartRotation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { pieChartScale.animateTo(1f, animationSpec) }
        launch { pieChartRotation.animateTo(360f * rotationsCount, animationSpec) }
    }

    // graphicsLayer{} ?
    Canvas(modifier = modifier
        .aspectRatio(1f)
        .graphicsLayer(
            rotationZ = pieChartRotation.value,
            scaleX = pieChartScale.value,
            scaleY = pieChartScale.value
        )
//        .scale(pieChartScale.value)
//        .rotate(pieChartRotation.value)
    ) {
        var lastValue = startAngle
        data.forEach { chartData ->
            val pieSweepAngle = 360f * (chartData.value.toFloat() / totalValuesSum)
            drawConvexArc(
                color = chartData.color,
                startAngle = lastValue,
                sweepAngle = pieSweepAngle,
                style = pieSliceStyle,
                useCenter = true
            )
            lastValue += pieSweepAngle
        }
    }
}

fun DrawScope.drawConvexArc(
    color: Color,
    startAngle: Float,
    sweepAngle: Float,
    useCenter: Boolean,
    style: ConvexStyle
) = drawIntoCanvas { canvas ->
    val toRect = this.size.toRect()
    val paint = Paint().apply { this.color = color }

    canvas.drawArc(toRect, startAngle, sweepAngle, useCenter, paint)

    fun drawShadowArc(offsetX: Float, offsetY: Float, shadowColor: Color) {
        val shadowPaint = Paint().apply { this.color = shadowColor }

        canvas.withSaveLayer(toRect, shadowPaint) {
            canvas.drawArc(toRect, startAngle, sweepAngle, useCenter, shadowPaint)
            shadowPaint.asFrameworkPaint().apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                maskFilter = BlurMaskFilter(style.blur.toPx(), BlurMaskFilter.Blur.NORMAL)
            }

            shadowPaint.color = Color.Black
            canvas.translate(offsetX, offsetY)
            canvas.drawArc(toRect, startAngle, sweepAngle, useCenter, shadowPaint)
        }
    }

    val offsetPx = style.offset.toPx()
    drawShadowArc(-offsetPx, -offsetPx, style.shadowColor)
    drawShadowArc(offsetPx, offsetPx, style.glareColor)
}

@Composable
fun PieChartPanel(
    modifier: Modifier,
    platesColor: Color = Color(0xFFD5F3FF),
    platesGap: Dp = 32.dp,
    style: ConvexStyle = ConvexStyle(
        blur = 12.dp,
        offset = 8.dp,
        glareColor = Color.White.copy(alpha = 0.32f),
        shadowColor = Color.Black.copy(alpha = 0.32f)
    ),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .innerShadow(CircleShape, style.glareColor, style.blur, -style.offset, -style.offset)
            .innerShadow(CircleShape, style.shadowColor, style.blur, style.offset, style.offset)
            .dropShadow(CircleShape, style.glareColor, style.blur, -style.offset, -style.offset)
            .dropShadow(CircleShape, style.shadowColor, style.blur, style.offset, style.offset)
            .background(platesColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(platesGap)
                .dropShadow(CircleShape, style.glareColor, style.blur, -style.offset, -style.offset)
                .dropShadow(CircleShape, style.shadowColor, style.blur, style.offset, style.offset)
                .background(platesColor, CircleShape),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun TotalView(
    total: Int,
    modifier: Modifier = Modifier,
    animationSpec: AnimationSpec<Int> =
        tween(1000, easing = FastOutSlowInEasing)
) {
    val totalToDisplay = remember { Animatable(0, Int.VectorConverter) }

    LaunchedEffect(total) {
        totalToDisplay.animateTo(total, animationSpec)
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Total value", fontSize = 14.sp, color = Color(0xFF464646))
        Text("${totalToDisplay.value}$",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF010203))
    }
}

@Composable
fun PieChartSample(modifier: Modifier) {
    val pieChartData = remember {
        listOf(
            PieChartData("Item-1", 30, Color(0xFFE45C5C)),
            PieChartData("Item-2", 45, Color(0xFF8FE25C)),
            PieChartData("Item-3", 25, Color(0xFF4471E4)),
            PieChartData("Item-4", 20, Color(0xFFEECE55)),
            PieChartData("Item-5", 40, Color(0xFFBD68CB)),
        )
    }

    var rePlay by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Box(contentAlignment = Alignment.Center) {
            if (rePlay) {
                ConvexPieChart(
                    data = pieChartData,
                    modifier = Modifier.size(300.dp)
                )
                PieChartPanel(Modifier.size(180.dp)) {
                    TotalView(total = 23548)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                rePlay = !rePlay
            }
        ) {
            Text("刷新")
        }
    }

}
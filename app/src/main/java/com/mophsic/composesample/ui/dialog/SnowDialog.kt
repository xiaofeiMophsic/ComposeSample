package com.mophsic.composesample.ui.dialog

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.mophsic.composesample.R
import com.mophsic.composesample.ui.theme.AppTheme
import kotlinx.coroutines.delay
import org.intellij.lang.annotations.Language

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun SnowDialogScreen(modifier: Modifier = Modifier) {

    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.beautiful_christmas_tree_by_lake),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (!showDialog) {
            Button(onClick = { showDialog = true }) {
                Text("Ho-ho-ho!")
            }
        } else {
            SnowedDialog { showDialog = false }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnowedDialog(onDismiss: () -> Unit) {
    val snowCapShader = remember { RuntimeShader(snowCapShaderStr) }
    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            time += 0.01f
            delay(10)
        }
    }

    BasicAlertDialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .background(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface
                )
                .onSizeChanged { size ->
                    snowCapShader.setFloatUniform(
                        "resolution",
                        size.width.toFloat(),
                        size.height.toFloat()
                    )
                }
                .graphicsLayer {
                    snowCapShader.setFloatUniform("time", time)
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(snowCapShader, "inputImage")
                        .asComposeRenderEffect()
                }
                .padding(16.dp)
        ) {
            Text("Merry Christmas!", style = MaterialTheme.typography.titleLarge.copy( color = MaterialTheme.colorScheme.onSurface))
            Spacer(modifier = Modifier.height(10.dp))
            Text("Happy New Year!", style = MaterialTheme.typography.bodyMedium.copy( color = MaterialTheme.colorScheme.onSecondaryContainer))
            Spacer(modifier = Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    modifier = Modifier
                        .clickable { onDismiss() }
                        .padding(5.dp),
                    text = "Close",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Language("agsl")
private val snowCapShaderStr = """
    uniform shader inputImage;
    uniform vec2 resolution;
    
    uniform float time;
    
    // 绘制坐标系网格的函数
    float drawGrid(float2 uv, float ratio) {
        vec3 gridColor = vec3(0.0, 1.0, 0.0); // 绿色
        float gridAlpha = 0.0;
        
        // 绘制网格线 - 每隔0.1绘制一条线
        float gridSpacing = 0.1;
        float lineWidth = 0.002; // 更细的线条宽度
        
        // 垂直网格线
        float gridX = mod(uv.x + 10.0, gridSpacing); // +10.0确保正值
        if (gridX < lineWidth || gridX > gridSpacing - lineWidth) {
            gridAlpha = 0.6;
        }
        
        // 水平网格线
        float gridY = mod(uv.y + 10.0, gridSpacing);
        if (gridY < lineWidth || gridY > gridSpacing - lineWidth) {
            gridAlpha = 0.6;
        }
        
        // 绘制坐标轴 - 稍粗一点的线
        float axisWidth = 0.004;
        
        // X轴 (y = 0)
        if (abs(uv.y) < axisWidth) {
            gridAlpha = 0.9;
        }
        
        // Y轴 (x = 0)
        if (abs(uv.x) < axisWidth) {
            gridAlpha = 0.9;
        }
        
        // 绘制箭头 - 放在坐标轴末端
        float arrowSize = 0.03;
        float arrowWidth = 0.006;
        
        // 计算坐标轴的可见范围（基于屏幕边界）
        float xAxisEnd = 0.5 * ratio - 0.05; // X轴末端，留一点边距
        float yAxisEnd = 0.45; // Y轴末端，留一点边距
        
        // X轴正方向箭头 (右箭头) - 放在X轴末端
        float xArrowTipX = xAxisEnd;
        float xArrowTipY = 0.0;
        
        // 箭头上半部分
        if (uv.x > xArrowTipX - arrowSize && uv.x < xArrowTipX &&
            abs(uv.y - (xArrowTipY + (xArrowTipX - uv.x) * 0.8)) < arrowWidth) {
            gridAlpha = 1.0;
        }
        
        // 箭头下半部分
        if (uv.x > xArrowTipX - arrowSize && uv.x < xArrowTipX &&
            abs(uv.y - (xArrowTipY - (xArrowTipX - uv.x) * 0.8)) < arrowWidth) {
            gridAlpha = 1.0;
        }
        
        // Y轴正方向箭头 (上箭头) - 放在Y轴末端
        float yArrowTipX = 0.0;
        float yArrowTipY = yAxisEnd;
        
        // 箭头左半部分
        if (uv.y > yArrowTipY - arrowSize && uv.y < yArrowTipY &&
            abs(uv.x - (yArrowTipX + (yArrowTipY - uv.y) * 0.8)) < arrowWidth) {
            gridAlpha = 1.0;
        }
        
        // 箭头右半部分
        if (uv.y > yArrowTipY - arrowSize && uv.y < yArrowTipY &&
            abs(uv.x - (yArrowTipX - (yArrowTipY - uv.y) * 0.8)) < arrowWidth) {
            gridAlpha = 1.0;
        }
        
        return gridAlpha;
    }
    
    vec4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution - 0.5;
        
        float ratio = resolution.x / resolution.y;
        uv.x *= ratio;
        
        // 绘制坐标系网格
        float gridAlpha = drawGrid(uv, ratio);
        vec3 gridColor = vec3(0.0, 1.0, 0.0); // 绿色
        
        // 原始雪花效果代码
        float adjustedTime = clamp(time * 0.3, 0.0, 1.0);
        float snowEdge = (sin(10.*uv.x)*0.5+0.5)*0.2 * length(uv.x) * adjustedTime;
        snowEdge = step(uv.y-0.5, snowEdge);
        
        float topBound = (sin(ratio*uv.x*0.8+2.)*0.5+0.5)*.2+0.3;
        float leftBound = -.5*ratio+(sin(10.*uv.y)*0.5+0.5)*0.5*length(uv.y-topBound);
        float rightBound = .5*ratio-(sin(10.*uv.y)*0.5+0.5)*0.4*length(uv.y-topBound);
        
        float snowMask = 0.;
        
        if (uv.x > leftBound && uv.x < rightBound && uv.y > topBound) {
            snowMask = 1.0;
        }
        snowMask *= snowEdge;

        vec4 imageColor = inputImage.eval(fragCoord);
        vec3 snowColor = vec3(1.0);
        
        vec3 finalColor = mix(imageColor.rgb, snowColor, snowMask);
        
        // 混合网格和最终颜色
//        finalColor = mix(finalColor, gridColor, gridAlpha);
        
        return vec4(finalColor, imageColor.a);
    }
""".trimIndent()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Preview
@Composable
private fun PrevSnowDialog() {
    AppTheme(darkTheme = true) {
        SnowDialogScreen()
    }
}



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
import androidx.compose.ui.graphics.Color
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
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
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

    val flakesShaderForeground = remember { RuntimeShader(snowFlakeShader) }
    val flakesShaderBackground = remember { RuntimeShader(snowFlakeShader) }

    var time by remember { mutableStateOf(0f) }

    flakesShaderForeground.setIntUniform("uLayers", 5)
    flakesShaderForeground.setFloatUniform("uDepth", 0.15f)
    flakesShaderForeground.setFloatUniform("uSpeed", 1.0f)

    flakesShaderBackground.setIntUniform("uLayers", 15)
    flakesShaderBackground.setFloatUniform("uDepth", 1.5f)
    flakesShaderBackground.setFloatUniform("uSpeed", 0.8f)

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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    flakesShaderForeground.setFloatUniform(
                        "resolution", size.width.toFloat(), size.height.toFloat()
                    )
                }
                .graphicsLayer {
                    flakesShaderForeground.setFloatUniform("time", time)
                    this.renderEffect =
                        RenderEffect.createRuntimeShaderEffect(flakesShaderForeground, "image")
                            .asComposeRenderEffect()
                },
            contentAlignment = Alignment.Center
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        flakesShaderBackground.setFloatUniform(
                            "resolution", size.width.toFloat(), size.height.toFloat()
                        )
                    }
                    .graphicsLayer {
                        flakesShaderBackground.setFloatUniform("time", time)
                        this.renderEffect =
                            RenderEffect.createRuntimeShaderEffect(flakesShaderBackground, "image")
                                .asComposeRenderEffect()
                    }) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = Color.Black.copy(0.1f))
                )
            }

            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .background(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface
                    )
                    .onSizeChanged { size ->
                        snowCapShader.setFloatUniform(
                            "resolution", size.width.toFloat(), size.height.toFloat()
                        )
                    }
                    .graphicsLayer {
                        snowCapShader.setFloatUniform("time", time)
                        renderEffect =
                            RenderEffect.createRuntimeShaderEffect(snowCapShader, "inputImage")
                                .asComposeRenderEffect()
                    }
                    .padding(16.dp)
            ) {
                Text(
                    "Merry Christmas!",
                    style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Happy New Year!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
                )
                Spacer(modifier = Modifier.height(26.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        modifier = Modifier
                            .clickable { onDismiss() }
                            .padding(5.dp),
                        text = "Close",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary))
                }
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

@Language("agsl")
private val snowFlakeShader = """
   uniform shader image;
   uniform vec2 resolution;
   uniform float time;
   
   uniform int uLayers;
   uniform float uDepth;
   uniform float uSpeed;
   
   const int MAX_LAYERS = 50;
   const float WIDTH = 0.4;
   
    vec2 NormalizeCoordinates(vec2 o, vec2 r) {
        float2 uv = o / r - 0.5;
        if (r.x > r.y) {
            uv.x *= r.x / r.y;
        } else {
            uv.y *= r.y / r.x;
        } 
        return uv;
    }
    
      vec4 GetImageTexture(vec2 p, vec2 pivot, vec2 r) {
        if (r.x > r.y) {
            p.x /= r.x / r.y;
        } else {
            p.y /= r.y / r.x;
        }
        p += pivot;
        p *= r;
        return image.eval(p);
    }   

   vec4 main(float2 fragCoord) {
       float2 uv = NormalizeCoordinates(fragCoord, resolution);  
       vec4 image = GetImageTexture(uv, vec2(0.5, 0.5), resolution);
       const mat3 p = mat3(13.323122, 23.5112, 21.71123, 21.1212, 28.7312, 11.9312, 21.8112, 14.7212, 61.3934);
       
       float ratio = resolution.y / resolution.x;

       vec3 acc = vec3(0.0);
       float alpha = 0.0; // Initialize alpha
       float dof = 5.0 * sin(time * 0.1);

       for (int i = 0; i < MAX_LAYERS; i++) {
           if (i >= uLayers) break; // Break out of the loop if i exceeds uLayers
         
           float fi = float(i);
           vec2 q = uv * (1.0 + fi * uDepth);
           
           // Adjust flake position with modulation and time
           q -= vec2(q.y * (WIDTH * mod(fi * 7.238917, 1.0) - WIDTH * 0.5), uSpeed * time / (1.0 + fi * uDepth * 0.03));
           
           vec3 n = vec3(floor(q), 31.189 + fi);
           vec3 m = floor(n) * 0.00001 + fract(n);
           vec3 mp = (31415.9 + m) / fract(p * m);
           vec3 r = fract(mp);
           
           // Rounded snowflake shape using a circular mask
           float2 center = mod(q, 1.0) - 0.5 + 0.5 * r.xy;
           float distanceToCenter = length(center); // Circular distance
           float flakeRadius = 0.015 + 0.01 * r.z; // Vary radius slightly per flake

           // Smoother edges with extended smoothstep
           float intensity = smoothstep(flakeRadius + 0.015, flakeRadius, distanceToCenter) * 
                               smoothstep(flakeRadius, flakeRadius - 0.015, distanceToCenter);

           // Ensure flakes are white or transparent (prevent black color)
           vec3 flakeColor = vec3(1.0); // White color for flakes
           acc += flakeColor * intensity;

           // Accumulate alpha with smooth transition
           alpha += intensity;
       }

       // Normalize alpha to ensure it doesn’t exceed 1.0
       alpha = clamp(alpha, 0.0, 1.0);

       vec3 finalColor = mix(image.rgb, acc, alpha);
       
       if(uv.y < -0.5*ratio || uv.y > .5*ratio) {
           finalColor = vec3(0.0);
           alpha = 0.0;
       }
       return vec4(finalColor, alpha+image.a);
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



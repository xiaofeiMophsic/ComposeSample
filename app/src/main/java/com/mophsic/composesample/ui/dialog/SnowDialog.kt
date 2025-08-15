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
    
    vec4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution - 0.5;
        
        float ratio = resolution.x / resolution.y;
        uv.x *= ratio;
        
        float snowEdge = (sin(10.*uv.x)*0.5+0.5)*0.2;
        snowEdge = step(uv.y-0.4, snowEdge);
        
        float topBound = 0.3;
        float leftBound = -.5*ratio;
        float rightBound = .5*ratio;
        
        float snowMask = 0.;
        
        if (uv.x > leftBound && uv.x < rightBound && uv.y > topBound) {
            snowMask = 1.0;
        }
        snowMask *= snowEdge;

        vec4 imageColor = inputImage.eval(fragCoord);
        vec3 snowColor = vec3(1.0);
        
        vec3 finalColor = mix(imageColor.rgb, snowColor, snowMask);
        
        return vec4(finalColor, snowMask + imageColor.a);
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



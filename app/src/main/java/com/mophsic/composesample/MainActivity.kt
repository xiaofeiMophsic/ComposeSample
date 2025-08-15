package com.mophsic.composesample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mophsic.composesample.ui.dialog.AnimatedDialog
import com.mophsic.composesample.ui.theme.AppTheme
import com.mophsic.composesample.ui.widgets.PieChartSample
import com.mophsic.composesample.ui.widgets.TestModifierOrder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )

//                    MultiText(modifier = Modifier.padding(innerPadding))

//                    PieChartSample(modifier = Modifier.padding(innerPadding).fillMaxSize())

                    TestModifierOrder(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }
    Column {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            showDialog = true
        }) {
            Text(text = "Click Me")
        }
    }

//    key(Unit) {
//
//    }

    if (showDialog) {
        AnimatedDialog(onDismiss = { showDialog = false }) { triggerDismiss ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(text = "弹窗内容", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = { triggerDismiss() }) {
                    Text(text = "关闭")
                }
            }

        }
    }

}

@Preview(showBackground = true, widthDp = 360, heightDp = 470)
@Composable
fun GreetingPreview() {
    AppTheme {
        Greeting("Android")
    }
}

@Preview
@Composable
private fun ChartPreview() {
    AppTheme {
        PieChartSample(modifier = Modifier.fillMaxSize())
    }
}
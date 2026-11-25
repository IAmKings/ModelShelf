package com.modelshelf.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modelshelf.sdk.ModelLibrarySdk

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PlaceholderScreen()
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen() {
    Column(modifier = Modifier.padding(24.dp)) {
        Text(text = "ModelShelf 模型库", style = MaterialTheme.typography.headlineSmall)
        Text(text = "SDK ${ModelLibrarySdk.version}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "存储位置配置与模型列表将在后续任务中接入。")
    }
}

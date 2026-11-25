package com.modelshelf.fixture.beta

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
        Text(text = "夹具 B（beta）", style = MaterialTheme.typography.headlineSmall)
        Text(text = "SDK ${ModelLibrarySdk.version}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "命中已发布包与推理场景将在后续任务中接入。")
    }
}

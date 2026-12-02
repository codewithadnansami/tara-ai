package com.tara.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.tara.ai.ui.navigation.TaraNavHost
import com.tara.ai.ui.theme.TaraAITheme
import com.tara.ai.viewmodel.TaraViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TaraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaraAITheme {
                TaraNavHost(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

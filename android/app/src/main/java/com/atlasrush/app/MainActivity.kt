package com.atlasrush.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.core.ui.theme.AtlasRushTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtlasRushTheme {
                LoadingView()
            }
        }
    }
}

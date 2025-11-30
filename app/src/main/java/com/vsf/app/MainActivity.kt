package com.vsf.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.vsf.app.ui.VsfApp
import com.vsf.app.ui.theme.VsfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VsfTheme {
                Surface(modifier = Modifier) {
                    VsfApp()
                }
            }
        }
    }
}

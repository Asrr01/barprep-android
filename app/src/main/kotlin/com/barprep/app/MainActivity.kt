package com.barprep.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.barprep.app.ui.main.BarPrepOfflineApp
import com.barprep.app.ui.theme.BarPrepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            BarPrepTheme {
                BarPrepOfflineApp()
            }
        }
    }
}

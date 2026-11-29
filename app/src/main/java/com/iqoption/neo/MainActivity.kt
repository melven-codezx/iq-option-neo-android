package com.iqoption.neo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.iqoption.neo.ui.navigation.NeoAppHost
import com.iqoption.neo.ui.theme.IQOptionNeoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IQOptionNeoTheme {
                NeoAppHost()
            }
        }
    }
}

package com.stoicpulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.stoicpulse.app.ui.screens.StoicPulseRoot
import com.stoicpulse.app.ui.theme.StoicPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as StoicPulseApp).container
        setContent {
            StoicPulseTheme {
                StoicPulseRoot(container = container)
            }
        }
    }
}

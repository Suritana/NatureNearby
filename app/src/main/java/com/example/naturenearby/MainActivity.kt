package com.example.naturenearby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import com.example.naturenearby.ui.NatureApp
import com.example.naturenearby.ui.theme.NatureNearbyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NatureNearbyTheme {
                Surface {
                    NatureApp()
                }
            }
        }
    }
}

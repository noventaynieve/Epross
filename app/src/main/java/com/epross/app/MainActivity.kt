package com.epross.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.epross.app.navigation.EprossNavHost
import com.epross.app.ui.theme.EprossTheme
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "Aplicación Epross iniciada correctamente.")
        setContent {
            EprossTheme {
                val navController = rememberNavController()
                EprossNavHost(navController = navController)
            }
        }
    }
}

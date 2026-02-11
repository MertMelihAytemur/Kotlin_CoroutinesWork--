package com.mermela.kotlincouroutines

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.mermela.kotlincouroutines.app.navigation.AppNavigation
import com.mermela.kotlincouroutines.ui.theme.KotlinCouroutinesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinCouroutinesTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
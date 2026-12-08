package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.utils.TokenManager
import com.example.ternakku.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi Dependency
        val tokenManager = TokenManager(this)
        val factory = ViewModelFactory(tokenManager)

        setContent {
            TernakKUTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // Panggil NavGraph yang terpisah
                    AppNavGraph(
                        navController = rememberNavController(),
                        tokenManager = tokenManager,
                        factory = factory,
                        modifier = Modifier.padding(innerPadding)
                    )

                }
            }
        }
    }
}